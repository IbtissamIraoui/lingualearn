package com.example.lingualearn;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lingualearn.data.local.ChatEntity;
import com.example.lingualearn.viewmodel.AITeacherViewModel;

import com.example.lingualearn.databinding.FragmentAiTeacherBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AITeacherFragment extends Fragment {

    private FragmentAiTeacherBinding binding;
    private ChatAdapter adapter;
    private List<ChatAdapter.ChatMessage> messages;
    private OllamaApi ollamaApi;
    private TextToSpeech tts;
    private SpeechRecognizer speechRecognizer;
    private AITeacherViewModel aiTeacherViewModel;
    private String currentPersonaPrompt = "";

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startListening();
                } else {
                    Toast.makeText(getContext(), "Permission micro requise", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAiTeacherBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        aiTeacherViewModel = new ViewModelProvider(this).get(AITeacherViewModel.class);

        messages = new ArrayList<>();
        // Modification de l'adapter pour supporter le clic TTS
        adapter = new ChatAdapter(messages, message -> {
            if (!message.isUser && tts != null) {
                tts.speak(message.text, TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });
        
        binding.rvChat.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvChat.setAdapter(adapter);

        ollamaApi = RetrofitClient.getClient().create(OllamaApi.class);

        // Initialisation TTS
        tts = new TextToSpeech(getContext(), status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.FRENCH);
            }
        });

        binding.btnSend.setOnClickListener(v -> {
            String text = binding.etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                sendMessage(text);
            }
        });

        setupSpeechRecognizer();
        setupPersonaSpinner();

        binding.btnMic.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startListening();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });

        // Observer l'historique
        aiTeacherViewModel.getChatHistory().observe(getViewLifecycleOwner(), chatEntities -> {
            messages.clear();
            for (ChatEntity entity : chatEntities) {
                messages.add(new ChatAdapter.ChatMessage(entity.getText(), entity.isUser()));
            }
            if (messages.isEmpty()) {
                addMessage("Bonjour ! Je suis votre professeur de langues IA. Cliquez sur mes messages pour m'écouter.", false);
            } else {
                adapter.notifyDataSetChanged();
                binding.rvChat.scrollToPosition(messages.size() - 1);
            }
        });
    }

    private void setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext());
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { binding.etMessage.setHint("Écoute en cours..."); }
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) {}
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() { binding.etMessage.setHint("Posez une question..."); }
                @Override public void onError(int error) { 
                    binding.etMessage.setHint("Posez une question...");
                    Toast.makeText(getContext(), "Erreur de reconnaissance vocale", Toast.LENGTH_SHORT).show();
                }
                @Override public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        sendMessage(matches.get(0));
                    }
                }
                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }
    }

    private void setupPersonaSpinner() {
        String[] personas = {
            "Professeur Bienveillant",
            "Examinateur Strict",
            "Ami d'Échange Linguistique",
            "Guide Touristique"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, personas);
        binding.spinnerPersona.setAdapter(adapter);
        
        binding.spinnerPersona.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                switch(position) {
                    case 0:
                        currentPersonaPrompt = "Tu es un professeur de langues très bienveillant et patient. Explique simplement et encourage toujours l'élève. Réponds en français.";
                        break;
                    case 1:
                        currentPersonaPrompt = "Tu es un examinateur de langues strict. Corrige chaque petite erreur grammaticale. Sois direct et professionnel. Réponds en français.";
                        break;
                    case 2:
                        currentPersonaPrompt = "Tu es un correspondant et ami. Utilise un langage familier, pose des questions sur mes hobbies. Réponds en français.";
                        break;
                    case 3:
                        currentPersonaPrompt = "Tu es un guide touristique. Enseigne-moi le vocabulaire de survie et de voyage. Donne des anecdotes culturelles. Réponds en français.";
                        break;
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void startListening() {
        if (speechRecognizer != null) {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            speechRecognizer.startListening(intent);
        } else {
            Toast.makeText(getContext(), "Reconnaissance vocale non disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendMessage(String text) {
        addMessage(text, true);
        binding.etMessage.setText("");

        // AMÉLIORATION DU PROMPT : Context & Intelligence & Persona
        String systemPrompt = currentPersonaPrompt + "\n" +
                "Si l'utilisateur pose une question sur un mot étranger, traduis-le. " +
                "Sois pédagogique et donne un exemple court.";
        
        OllamaRequest request = new OllamaRequest("llama3.2:1b", systemPrompt + "\nUtilisateur: " + text, false);

        ollamaApi.generate(request).enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    addMessage(response.body().getResponse(), false);
                } else {
                    addMessage("Erreur: Impossible de contacter le serveur Ollama.", false);
                }
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                addMessage("Erreur réseau: " + t.getMessage(), false);
            }
        });
    }

    private void addMessage(String text, boolean isUser) {
        // L'ajout dans la DB déclenchera l'observer, mais on peut aussi l'ajouter localement pour la réactivité
        aiTeacherViewModel.insertMessage(text, isUser);
        
        // La mise à jour UI sera gérée soit par l'observer, soit ici. 
        // Pour éviter les doublons si on l'ajoute ici, on laisse l'observer s'en charger s'il est bien synchronisé,
        // mais Room LiveData peut avoir un délai. Faisons l'ajout local direct pour la réactivité:
        messages.add(new ChatAdapter.ChatMessage(text, isUser));
        adapter.notifyItemInserted(messages.size() - 1);
        binding.rvChat.smoothScrollToPosition(messages.size() - 1);
    }

    @Override
    public void onDestroyView() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        super.onDestroyView();
        binding = null;
    }
}
