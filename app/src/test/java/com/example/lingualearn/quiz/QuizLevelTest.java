package com.example.lingualearn.quiz;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class QuizLevelTest {

    @Test
    public void mapsRatioToLevel() {
        assertEquals(QuizLevel.EXPERT, QuizLevel.fromScore(5, 5));
        assertEquals(QuizLevel.EXPERT, QuizLevel.fromScore(4, 5));
        assertEquals(QuizLevel.INTERMEDIATE, QuizLevel.fromScore(3, 5));
        assertEquals(QuizLevel.INTERMEDIATE, QuizLevel.fromScore(2, 5));
        assertEquals(QuizLevel.BEGINNER, QuizLevel.fromScore(1, 5));
        assertEquals(QuizLevel.BEGINNER, QuizLevel.fromScore(0, 5));
    }

    @Test
    public void worksWithOtherQuizSizes() {
        assertEquals(QuizLevel.EXPERT, QuizLevel.fromScore(3, 3));
        assertEquals(QuizLevel.BEGINNER, QuizLevel.fromScore(0, 0));
    }
}
