package com.example.lingualearn.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_scores")
public class QuizScoreEntity {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String language;
    private int score;
    private int totalQuestions;
    private String level;
    private long timestamp;

    public QuizScoreEntity(String language, int score, int totalQuestions, String level, long timestamp) {
        this.language = language;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.level = level;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
