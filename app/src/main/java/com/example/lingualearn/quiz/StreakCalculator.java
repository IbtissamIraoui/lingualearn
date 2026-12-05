package com.example.lingualearn.quiz;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

/** Calcule la série de jours consécutifs avec au moins un quiz terminé. */
public final class StreakCalculator {

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private StreakCalculator() {}

    /**
     * La série compte les jours consécutifs jusqu'à aujourd'hui. Si rien n'a été fait aujourd'hui,
     * elle reste valable jusqu'à la fin de la journée tant que hier est couvert.
     */
    public static int currentStreak(List<Long> timestamps, long nowMillis, TimeZone tz) {
        Set<Long> days = new HashSet<>();
        for (Long ts : timestamps) days.add(dayIndex(ts, tz));

        long day = dayIndex(nowMillis, tz);
        if (!days.contains(day)) day--;

        int streak = 0;
        while (days.contains(day)) {
            streak++;
            day--;
        }
        return streak;
    }

    private static long dayIndex(long millis, TimeZone tz) {
        return Math.floorDiv(millis + tz.getOffset(millis), DAY_MS);
    }
}
