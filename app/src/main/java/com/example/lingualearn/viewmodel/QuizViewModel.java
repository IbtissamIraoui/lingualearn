package com.example.lingualearn.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.lingualearn.data.local.QuizScoreEntity;
import com.example.lingualearn.repository.QuizRepository;

import java.util.List;

public class QuizViewModel extends AndroidViewModel {

    private QuizRepository repository;
    private LiveData<List<QuizScoreEntity>> allScores;

    public QuizViewModel(@NonNull Application application) {
        super(application);
        repository = new QuizRepository(application);
        allScores = repository.getAllScores();
    }

    public LiveData<List<QuizScoreEntity>> getAllScores() {
        return allScores;
    }

    public void insertScore(String language, int score, int totalQuestions, String level) {
        QuizScoreEntity entity = new QuizScoreEntity(language, score, totalQuestions, level, System.currentTimeMillis());
        repository.insertScore(entity);
    }
}
