package com.example.lingualearn.quiz;

/** Niveau déterminé à partir du ratio de bonnes réponses (indépendant du nombre de questions). */
public enum QuizLevel {
    BEGINNER, INTERMEDIATE, EXPERT;

    public static QuizLevel fromScore(int score, int total) {
        if (total <= 0) return BEGINNER;
        double ratio = (double) score / total;
        if (ratio >= 0.8) return EXPERT;
        if (ratio >= 0.4) return INTERMEDIATE;
        return BEGINNER;
    }
}
