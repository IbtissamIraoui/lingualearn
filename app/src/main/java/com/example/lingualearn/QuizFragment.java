package com.example.lingualearn;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lingualearn.databinding.FragmentQuizBinding;
import com.google.android.material.card.MaterialCardView;
import androidx.lifecycle.ViewModelProvider;
import com.example.lingualearn.quiz.QuizLevel;
import com.example.lingualearn.quiz.QuizQuestion;
import com.example.lingualearn.viewmodel.QuizViewModel;
import com.airbnb.lottie.LottieAnimationView;
import android.os.Vibrator;
import android.os.Build;
import android.os.VibrationEffect;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizFragment extends Fragment {

    private FragmentQuizBinding binding;
    private List<QuizQuestion> questions;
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
        observeQuizGeneration();
    }

    private void observeQuizGeneration() {
        quizViewModel.isLoading().observe(getViewLifecycleOwner(), isLoading ->
                binding.layoutLoading.setVisibility(Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE));

        quizViewModel.getGeneratedQuiz().observe(getViewLifecycleOwner(), generated -> {
            if (generated == null) return;
            quizViewModel.consumeQuiz();
            questions = generated;
            binding.layoutSelection.setVisibility(View.GONE);
            startQuiz();
        });

        quizViewModel.getGenerationFailed().observe(getViewLifecycleOwner(), failed -> {
            if (failed == null) return;
            quizViewModel.consumeError();
            binding.layoutSelection.setVisibility(View.VISIBLE);
            Toast.makeText(requireContext(), R.string.quiz_generation_error, Toast.LENGTH_LONG).show();
        });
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
        quizViewModel.generateQuiz(language);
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

        QuizQuestion q = questions.get(currentQuestionIndex);
        binding.tvQuizTitle.setText(getString(R.string.quiz_question_counter, currentQuestionIndex + 1, questions.size()));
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
                binding.tvTimer.setText(getString(R.string.quiz_time_left, millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                handleNextQuestion();
            }
        }.start();
    }

    private void handleNextQuestion() {
        // Évite le double passage (clic « suivant » + fin du timer quasi simultanés).
        if (timer != null) timer.cancel();
        if (questions == null || currentQuestionIndex >= questions.size()) return;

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

        int total = questions.size();
        QuizLevel quizLevel = QuizLevel.fromScore(score, total);
        String level = getString(quizLevel == QuizLevel.EXPERT ? R.string.quiz_level_expert
                : quizLevel == QuizLevel.INTERMEDIATE ? R.string.quiz_level_intermediate
                : R.string.quiz_level_beginner);
        binding.tvFinalScore.setText(getString(R.string.quiz_score_format, score, total));
        binding.tvDeterminedLevel.setText(level);
        binding.layoutResult.setVisibility(View.VISIBLE);
        
        // Animation Lottie si le score est bon
        LottieAnimationView lottieSuccess = binding.getRoot().findViewById(R.id.lottie_success);
        if (lottieSuccess != null) {
            if (quizLevel != QuizLevel.BEGINNER) {
                lottieSuccess.setVisibility(View.VISIBLE);
                lottieSuccess.playAnimation();
            } else {
                lottieSuccess.setVisibility(View.GONE);
            }
        }

        saveResultsToBackend(level);
    }

    private void saveResultsToBackend(String level) {
        // Room est la source de vérité (le Dashboard lit les scores depuis la base).
        quizViewModel.insertScore(selectedLanguage, score, questions.size(), level);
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
        binding = null;
    }
}
