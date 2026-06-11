package com.example.lingualearn.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QuizDao {
    @Insert
    void insertScore(QuizScoreEntity score);

    @Query("SELECT * FROM quiz_scores ORDER BY timestamp DESC")
    LiveData<List<QuizScoreEntity>> getAllScores();

    @Query("SELECT * FROM quiz_scores WHERE language = :language ORDER BY timestamp DESC")
    LiveData<List<QuizScoreEntity>> getScoresByLanguage(String language);
}
