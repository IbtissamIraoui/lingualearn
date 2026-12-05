package com.example.lingualearn.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.lingualearn.data.local.QuizScoreEntity;
import com.example.lingualearn.quiz.QuizParser;
import com.example.lingualearn.quiz.QuizQuestion;
import com.example.lingualearn.repository.OllamaRepository;
import com.example.lingualearn.repository.QuizRepository;

import java.util.List;

public class QuizViewModel extends AndroidViewModel {

    public static final int QUIZ_SIZE = 5;
    private static final int MIN_VALID_QUESTIONS = 3;

    private final QuizRepository repository;
    private final OllamaRepository ollamaRepository = new OllamaRepository();
    private final LiveData<List<QuizScoreEntity>> allScores;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    /** Événement ponctuel : quiz prêt (à consommer avec {@link #consumeQuiz()}). */
    private final MutableLiveData<List<QuizQuestion>> generatedQuiz = new MutableLiveData<>();
    /** Événement ponctuel : la génération a échoué (à consommer avec {@link #consumeError()}). */
    private final MutableLiveData<Boolean> generationFailed = new MutableLiveData<>();

    public QuizViewModel(@NonNull Application application) {
        super(application);
        repository = new QuizRepository(application);
        allScores = repository.getAllScores();
    }

    public LiveData<List<QuizScoreEntity>> getAllScores() { return allScores; }
    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<List<QuizQuestion>> getGeneratedQuiz() { return generatedQuiz; }
    public LiveData<Boolean> getGenerationFailed() { return generationFailed; }

    public void consumeQuiz() { generatedQuiz.setValue(null); }
    public void consumeError() { generationFailed.setValue(null); }

    public void generateQuiz(String language) {
        if (Boolean.TRUE.equals(loading.getValue())) return;
        loading.setValue(true);

        String prompt = "Génère un quiz de " + QUIZ_SIZE + " questions pour tester le niveau en " + language
                + ". Réponds uniquement avec un JSON pur sous ce format : "
                + "[{\"text\":\"Question?\", \"options\":[\"A\",\"B\",\"C\",\"D\"], \"correctAnswerIndex\":0}]";

        ollamaRepository.generate(prompt, new OllamaRepository.Listener() {
            @Override
            public void onSuccess(String text) {
                List<QuizQuestion> questions = QuizParser.parse(text);
                loading.setValue(false);
                if (questions.size() >= MIN_VALID_QUESTIONS) {
                    generatedQuiz.setValue(questions);
                } else {
                    generationFailed.setValue(true);
                }
            }

            @Override
            public void onError(String message) {
                loading.setValue(false);
                generationFailed.setValue(true);
            }
        });
    }

    public void insertScore(String language, int score, int totalQuestions, String level) {
        QuizScoreEntity entity = new QuizScoreEntity(language, score, totalQuestions, level, System.currentTimeMillis());
        repository.insertScore(entity);
    }
}
