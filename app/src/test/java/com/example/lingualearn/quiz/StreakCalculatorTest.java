package com.example.lingualearn.quiz;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.TimeZone;

public class StreakCalculatorTest {

    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final long NOW = 100 * DAY + 10 * 60 * 60 * 1000; // jour 100, 10 h

    @Test
    public void noQuizMeansNoStreak() {
        assertEquals(0, StreakCalculator.currentStreak(Collections.emptyList(), NOW, UTC));
    }

    @Test
    public void countsConsecutiveDaysEndingToday() {
        assertEquals(3, StreakCalculator.currentStreak(
                Arrays.asList(NOW, NOW - DAY, NOW - 2 * DAY), NOW, UTC));
    }

    @Test
    public void streakSurvivesUntilEndOfDayIfYesterdayDone() {
        assertEquals(2, StreakCalculator.currentStreak(
                Arrays.asList(NOW - DAY, NOW - 2 * DAY), NOW, UTC));
    }

    @Test
    public void gapBreaksTheStreak() {
        assertEquals(1, StreakCalculator.currentStreak(
                Arrays.asList(NOW, NOW - 3 * DAY, NOW - 4 * DAY), NOW, UTC));
        assertEquals(0, StreakCalculator.currentStreak(
                Collections.singletonList(NOW - 2 * DAY), NOW, UTC));
    }

    @Test
    public void severalQuizzesTheSameDayCountOnce() {
        assertEquals(1, StreakCalculator.currentStreak(Arrays.asList(NOW, NOW - 1000, NOW - 5000), NOW, UTC));
    }
}
