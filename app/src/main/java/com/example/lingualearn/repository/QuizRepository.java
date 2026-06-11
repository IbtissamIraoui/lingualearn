package com.example.lingualearn.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.lingualearn.data.local.AppDatabase;
import com.example.lingualearn.data.local.QuizDao;
import com.example.lingualearn.data.local.QuizScoreEntity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizRepository {
    private QuizDao quizDao;
    private LiveData<List<QuizScoreEntity>> allScores;
    private static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public QuizRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        quizDao = db.quizDao();
        allScores = quizDao.getAllScores();
    }

    public LiveData<List<QuizScoreEntity>> getAllScores() {
        return allScores;
    }

    public void insertScore(QuizScoreEntity score) {
        databaseWriteExecutor.execute(() -> {
            quizDao.insertScore(score);
            syncScoreToFirestore(score);
        });
    }

    private void syncScoreToFirestore(QuizScoreEntity score) {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            
            Map<String, Object> scoreData = new HashMap<>();
            scoreData.put("language", score.getLanguage());
            scoreData.put("score", score.getScore());
            scoreData.put("totalQuestions", score.getTotalQuestions());
            scoreData.put("level", score.getLevel());
            scoreData.put("timestamp", score.getTimestamp());

            db.collection("users").document(uid)
              .collection("quiz_scores").add(scoreData);
        }
    }
}
