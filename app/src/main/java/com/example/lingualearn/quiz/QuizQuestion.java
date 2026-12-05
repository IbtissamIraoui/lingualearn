package com.example.lingualearn.quiz;

/** Une question à choix multiples (4 options), désérialisée depuis le JSON de l'IA. */
public class QuizQuestion {
    public static final int OPTION_COUNT = 4;

    public String text;
    public String[] options;
    public int correctAnswerIndex;

    public QuizQuestion(String text, String[] options, int correctAnswerIndex) {
        this.text = text;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
    }

    /** Vrai si la question est exploitable par l'UI (texte, 4 options non vides, index dans les bornes). */
    public boolean isValid() {
        if (text == null || text.trim().isEmpty()) return false;
        if (options == null || options.length != OPTION_COUNT) return false;
        for (String option : options) {
            if (option == null || option.trim().isEmpty()) return false;
        }
        return correctAnswerIndex >= 0 && correctAnswerIndex < OPTION_COUNT;
    }
}
