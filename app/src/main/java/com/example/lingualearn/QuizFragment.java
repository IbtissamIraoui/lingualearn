package com.example.lingualearn;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lingualearn.databinding.FragmentQuizBinding;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import androidx.lifecycle.ViewModelProvider;
import com.example.lingualearn.viewmodel.QuizViewModel;
import com.airbnb.lottie.LottieAnimationView;
import android.os.Vibrator;
import android.os.Build;
import android.os.VibrationEffect;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizFragment extends Fragment {

    private FragmentQuizBinding binding;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int selectedOptionIndex = -1;
    private String selectedLanguage;
    private LanguageAdapter adapter;
    private CountDownTimer timer;
    private static final long TIMER_DURATION = 30000;
    private QuizViewModel quizViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        quizViewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        
        setupLanguageSelection();
        setupOptionClickListeners();
        binding.btnNext.setOnClickListener(v -> handleNextQuestion());
        binding.btnBackToList.setOnClickListener(v -> resetToSelection());
    }

    private void setupLanguageSelection() {
        List<Language> languages = new ArrayList<>(Arrays.asList(
                new Language("🇬🇧", "Anglais"),
                new Language("🇫🇷", "Français"),
                new Language("🇪🇸", "Espagnol"),
                new Language("🇸🇦", "Arabe"),
                new Language("🇯🇵", "Japonais"),
                new Language("🇩🇪", "Allemand")
        ));

        adapter = new LanguageAdapter(languages, language -> generateQuizWithAI(language.name));
        binding.rvLanguages.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvLanguages.setAdapter(adapter);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupOptionClickListeners() {
        binding.cardOption1.setOnClickListener(v -> selectOption(0));
        binding.cardOption2.setOnClickListener(v -> selectOption(1));
        binding.cardOption3.setOnClickListener(v -> selectOption(2));
        binding.cardOption4.setOnClickListener(v -> selectOption(3));
    }

    private int resolveThemeColor(int attrResId) {
        TypedValue typedValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(attrResId, typedValue, true);
        return typedValue.data;
    }

    private void selectOption(int index) {
        selectedOptionIndex = index;
        binding.btnNext.setVisibility(View.VISIBLE);
        
        MaterialCardView[] cards = {binding.cardOption1, binding.cardOption2, binding.cardOption3, binding.cardOption4};
        for (int i = 0; i < cards.length; i++) {
            if (i == index) {
                cards[i].setStrokeColor(ContextCompat.getColor(requireContext(), R.color.option_selected_stroke));
                cards[i].setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.option_selected_bg));
                cards[i].setStrokeWidth(6);
            } else {
                cards[i].setStrokeColor(resolveThemeColor(com.google.android.material.R.attr.colorSurfaceVariant));
                cards[i].setCardBackgroundColor(resolveThemeColor(com.google.android.material.R.attr.colorSurface));
                cards[i].setStrokeWidth((int)(1.5f * getResources().getDisplayMetrics().density));
            }
        }
    }

    private void generateQuizWithAI(String language) {
        this.selectedLanguage = language;
        binding.layoutSelection.setVisibility(View.GONE);
        binding.layoutLoading.setVisibility(View.VISIBLE);

        String prompt = "Génère un quiz de 5 questions pour tester le niveau en " + language + 
                ". Réponds uniquement avec un JSON pur sous ce format : " +
                "[{\"text\":\"Question?\", \"options\":[\"A\",\"B\",\"C\",\"D\"], \"correctAnswerIndex\":0}]";

        OllamaApi ollamaApi = RetrofitClient.getClient().create(OllamaApi.class);
        OllamaRequest request = new OllamaRequest("llama3.2:1b", prompt, false);

        ollamaApi.generate(request).enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String jsonResponse = response.body().getResponse();
                        if (jsonResponse.contains("[")) {
                            jsonResponse = jsonResponse.substring(jsonResponse.indexOf("["), jsonResponse.lastIndexOf("]") + 1);
                        }
                        
                        Gson gson = new Gson();
                        Type listType = new TypeToken<ArrayList<Question>>(){}.getType();
                        questions = gson.fromJson(jsonResponse, listType);
                        
                        if (questions != null && !questions.isEmpty()) {
                            startQuiz();
                        } else {
                            throw new Exception("Liste vide");
                        }
                    } catch (Exception e) {
                        setupDefaultQuestions(language);
                        startQuiz();
                    }
                }
                binding.layoutLoading.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                binding.layoutLoading.setVisibility(View.GONE);
                setupDefaultQuestions(language);
                startQuiz();
            }
        });
    }

    private void setupDefaultQuestions(String language) {
        questions = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            questions.add(new Question("Question " + i + " : Comment dit-on 'Bonjour' en " + language + " ?", 
                    new String[]{"Option A", "Option B", "Option C", "Option D"}, 0));
        }
    }

    private void startQuiz() {
        this.currentQuestionIndex = 0;
        this.score = 0;
        binding.layoutQuiz.setVisibility(View.VISIBLE);
        displayQuestion();
    }

    private void displayQuestion() {
        if (timer != null) timer.cancel();
        selectedOptionIndex = -1;
        binding.btnNext.setVisibility(View.GONE);
        
        // Reset Card UI
        MaterialCardView[] cards = {binding.cardOption1, binding.cardOption2, binding.cardOption3, binding.cardOption4};
        for (MaterialCardView card : cards) {
            card.setStrokeWidth((int)(1.5f * getResources().getDisplayMetrics().density));
            card.setStrokeColor(resolveThemeColor(com.google.android.material.R.attr.colorSurfaceVariant));
            card.setCardBackgroundColor(resolveThemeColor(com.google.android.material.R.attr.colorSurface));
        }

        Question q = questions.get(currentQuestionIndex);
        binding.tvQuestion.setText(q.text);
        binding.tvOption1.setText(q.options[0]);
        binding.tvOption2.setText(q.options[1]);
        binding.tvOption3.setText(q.options[2]);
        binding.tvOption4.setText(q.options[3]);
        
        binding.progressBar.setProgress((currentQuestionIndex * 100) / questions.size());
        startTimer();
    }

    private void startTimer() {
        timer = new CountDownTimer(TIMER_DURATION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.tvTimer.setText("Temps restant : " + (millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                handleNextQuestion();
            }
        }.start();
    }

    private void handleNextQuestion() {
        boolean isCorrect = selectedOptionIndex == questions.get(currentQuestionIndex).correctAnswerIndex;
        
        // Retours Haptiques (Vibrations)
        Vibrator vibrator = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (isCorrect) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(50);
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 50, 50, 50}, -1));
                } else {
                    vibrator.vibrate(new long[]{0, 50, 50, 50}, -1);
                }
            }
        }

        if (isCorrect) {
            score++;
        }

        currentQuestionIndex++;
        if (currentQuestionIndex < questions.size()) {
            displayQuestion();
        } else {
            if (timer != null) timer.cancel();
            showFinalResults();
        }
    }

    private void showFinalResults() {
        binding.tvQuestion.setVisibility(View.GONE);
        binding.cardQuestion.setVisibility(View.GONE);
        binding.quizHeaderBg.setVisibility(View.GONE);
        binding.tvQuizTitle.setVisibility(View.GONE);
        binding.llOptionsContainer.setVisibility(View.GONE);
        binding.btnNext.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.GONE);
        binding.tvTimer.setVisibility(View.GONE);

        String level = (score >= 4) ? "🏆 Expert" : (score >= 2) ? "📚 Intermédiaire" : "🌱 Débutant";
        binding.tvFinalScore.setText(score + "/5");
        binding.tvDeterminedLevel.setText(level);
        binding.layoutResult.setVisibility(View.VISIBLE);
        
        // Animation Lottie si le score est bon
        LottieAnimationView lottieSuccess = binding.getRoot().findViewById(R.id.lottie_success);
        if (lottieSuccess != null) {
            if (score >= 3) {
                lottieSuccess.setVisibility(View.VISIBLE);
                lottieSuccess.playAnimation();
            } else {
                lottieSuccess.setVisibility(View.GONE);
            }
        }

        saveResultsToBackend(level);
    }

    private void saveResultsToBackend(String level) {
        // Sauvegarde dans SharedPreferences pour le Dashboard (temporaire jusqu'à refonte complète du Dashboard)
        SharedPreferences prefs = requireActivity().getSharedPreferences("stats", Context.MODE_PRIVATE);
        prefs.edit().putString(selectedLanguage, score + "/5 - " + level).apply();
        
        // Sauvegarde dans Room via ViewModel
        quizViewModel.insertScore(selectedLanguage, score, 5, level);
    }

    private void resetToSelection() {
        binding.layoutQuiz.setVisibility(View.GONE);
        binding.layoutSelection.setVisibility(View.VISIBLE);
        binding.llOptionsContainer.setVisibility(View.VISIBLE);
        binding.tvQuestion.setVisibility(View.VISIBLE);
        binding.cardQuestion.setVisibility(View.VISIBLE);
        binding.quizHeaderBg.setVisibility(View.VISIBLE);
        binding.tvQuizTitle.setVisibility(View.VISIBLE);
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvTimer.setVisibility(View.VISIBLE);
        binding.layoutResult.setVisibility(View.GONE);
        binding.etSearch.setText("");
        if (timer != null) timer.cancel();
    }

    private static class Question {
        String text;
        String[] options;
        int correctAnswerIndex;

        Question(String text, String[] options, int correctAnswerIndex) {
            this.text = text;
            this.options = options;
            this.correctAnswerIndex = correctAnswerIndex;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
        binding = null;
    }
}
