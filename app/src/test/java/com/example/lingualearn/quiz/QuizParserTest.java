package com.example.lingualearn.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class QuizParserTest {

    private static final String Q1 = "{\"text\":\"Hello?\",\"options\":[\"a\",\"b\",\"c\",\"d\"],\"correctAnswerIndex\":2}";

    @Test
    public void parsesPureJson() {
        List<QuizQuestion> result = QuizParser.parse("[" + Q1 + "]");
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).correctAnswerIndex);
    }

    @Test
    public void ignoresTextAroundJson() {
        List<QuizQuestion> result = QuizParser.parse("Voici le quiz :\n```json\n[" + Q1 + "]\n```\nBonne chance !");
        assertEquals(1, result.size());
    }

    @Test
    public void dropsInvalidQuestions() {
        String badIndex = "{\"text\":\"X?\",\"options\":[\"a\",\"b\",\"c\",\"d\"],\"correctAnswerIndex\":7}";
        String threeOptions = "{\"text\":\"Y?\",\"options\":[\"a\",\"b\",\"c\"],\"correctAnswerIndex\":0}";
        String noText = "{\"options\":[\"a\",\"b\",\"c\",\"d\"],\"correctAnswerIndex\":0}";
        List<QuizQuestion> result = QuizParser.parse("[" + badIndex + "," + threeOptions + "," + noText + "," + Q1 + "]");
        assertEquals(1, result.size());
        assertEquals("Hello?", result.get(0).text);
    }

    @Test
    public void returnsEmptyOnGarbage() {
        assertTrue(QuizParser.parse(null).isEmpty());
        assertTrue(QuizParser.parse("pas de json").isEmpty());
        assertTrue(QuizParser.parse("[ {oops ]").isEmpty());
        assertTrue(QuizParser.parse("] [").isEmpty());
    }
}
