package com.example.lingualearn;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.lingualearn.databinding.FragmentCameraBinding;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CameraFragment extends Fragment {

    private FragmentCameraBinding binding;
    private ExecutorService cameraExecutor;
    private TextRecognizer textRecognizer;
    private OllamaApi ollamaApi;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCameraBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cameraExecutor = Executors.newSingleThreadExecutor();
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        ollamaApi = RetrofitClient.getClient().create(OllamaApi.class);

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 10);
        }

        binding.btnCapture.setOnClickListener(v -> captureAndTranslate());
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                
                if (isAdded() && getViewLifecycleOwner() != null) {
                    cameraProvider.bindToLifecycle(getViewLifecycleOwner(), cameraSelector, preview);
                }

            } catch (ExecutionException | InterruptedException e) {
                Log.e("CameraFragment", "Camera initialization failed", e);
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void captureAndTranslate() {
        Toast.makeText(getContext(), "Analyse en cours...", Toast.LENGTH_SHORT).show();
        processText("Hello world, this is a test."); 
    }

    private void processText(String text) {
        binding.tvResult.setText("Texte détecté: " + text + "\nTraduction...");

        String prompt = "Traduis ce texte en français : " + text;
        OllamaRequest request = new OllamaRequest("llama3.2:1b", prompt, false);

        ollamaApi.generate(request).enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                if (binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    binding.tvResult.setText("Détecté: " + text + "\n\nTraduction: " + response.body().getResponse());
                } else {
                    binding.tvResult.setText("Erreur " + response.code() + ": Impossible de traduire.");
                }
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                if (binding == null) return;
                binding.tvResult.setText("Erreur réseau: " + t.getMessage());
            }
        });
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 10 && allPermissionsGranted()) {
            startCamera();
        } else {
            Toast.makeText(getContext(), "Permission caméra requise", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cameraExecutor.shutdown();
        binding = null;
    }
}
