package com.example.lingualearn.quiz;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/** Extrait et valide les questions d'une réponse brute du modèle (qui ajoute souvent du texte autour du JSON). */
public final class QuizParser {

    private static final Type LIST_TYPE = new TypeToken<ArrayList<QuizQuestion>>() {}.getType();

    private QuizParser() {}

    /**
     * @return les questions valides, dans l'ordre ; liste vide si la réponse est inexploitable.
     */
    public static List<QuizQuestion> parse(String rawResponse) {
        List<QuizQuestion> valid = new ArrayList<>();
        if (rawResponse == null) return valid;

        int start = rawResponse.indexOf('[');
        int end = rawResponse.lastIndexOf(']');
        if (start < 0 || end <= start) return valid;

        List<QuizQuestion> parsed;
        try {
            parsed = new Gson().fromJson(rawResponse.substring(start, end + 1), LIST_TYPE);
        } catch (JsonSyntaxException e) {
            return valid;
        }
        if (parsed == null) return valid;

        for (QuizQuestion q : parsed) {
            if (q != null && q.isValid()) valid.add(q);
        }
        return valid;
    }
}
