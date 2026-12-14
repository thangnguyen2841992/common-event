package com.nihongo.events;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * Versioned JSON contract for study emails (topic {@code study.events.v1}), produced by nihongo-user and mailed by
 * nihongo-notification.
 * <ul>
 *   <li>{@code WEEKLY_REPORT}: the learner's week ({@code weekStart} is its Monday).</li>
 *   <li>{@code STREAK_RISK}: the learner studied yesterday but not yet today, and the streak would end at midnight.</li>
 * </ul>
 */
public record StudyReportEvent(int version, String eventId, String type, String userId, String email, String weekStart,
                               long weekXp, long previousWeekXp, int activeDays, int questDays, int bossesDefeated,
                               int streak, int longestStreak, int freezes, int level, long totalXp, String league,
                               String occurredAt) {
    public static final String WEEKLY_REPORT = "WEEKLY_REPORT";
    public static final String STREAK_RISK = "STREAK_RISK";

    public StudyReportEvent {
        if (version != 1 || type == null || !Set.of(WEEKLY_REPORT, STREAK_RISK).contains(type))
            throw new IllegalArgumentException("Unsupported study report event");
        if (eventId == null || occurredAt == null) throw new IllegalArgumentException("Missing study report identity or timestamp");
        UUID.fromString(eventId);
        Instant.parse(occurredAt);
        if (userId == null || userId.isBlank()) throw new IllegalArgumentException("Missing learner");
        if (email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Invalid recipient");
        if (weekStart != null) LocalDate.parse(weekStart);
        if (weekXp < 0 || previousWeekXp < 0 || activeDays < 0 || activeDays > 7 || streak < 0 || level < 1 || totalXp < 0)
            throw new IllegalArgumentException("Invalid study report numbers");
    }
}
