package net.flex.ManualTournaments.utils.tournament;

import java.time.ZonedDateTime;

/**
 * Pure schedule-pattern matcher, extracted from TournamentScheduler so the
 * cron-like semantics are unit-testable without a Bukkit runtime.
 *
 * Supported patterns:
 *   "HH:mm"                  - run once per day at that time
 *   "minute hour * * dow"    - cron-like; dow 0-6 with 0 = Sunday,
 *                              day-of-month and month must be "*"
 */
public final class ScheduleMatcher {

    private ScheduleMatcher() {}

    /**
     * Returns true when the schedule pattern matches the given instant.
     */
    public static boolean matches(String scheduleStr, ZonedDateTime now) {
        try {
            if (scheduleStr.contains(":")) {
                // Simple time format "HH:mm" - runs once per day at that time
                String[] parts = scheduleStr.split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = Integer.parseInt(parts[1]);
                return now.getHour() == hour && now.getMinute() == minute;
            }

            // Cron-like format: "minute hour * * dayOfWeek" (day-of-week 0-6, 0 = Sunday)
            String[] parts = scheduleStr.trim().split("\\s+");
            if (parts.length == 5) {
                int minute = now.getMinute();
                int hour = now.getHour();
                int dow = now.getDayOfWeek().getValue() % 7; // Monday=0 .. Sunday=6

                boolean minuteMatch = parts[0].equals("*") || Integer.parseInt(parts[0]) == minute;
                boolean hourMatch = parts[1].equals("*") || Integer.parseInt(parts[1]) == hour;
                // parts[2] = day-of-month, parts[3] = month - only "*" supported here
                boolean domMatch = parts[2].equals("*");
                boolean monthMatch = parts[3].equals("*");
                boolean dowMatch = parts[4].equals("*") || Integer.parseInt(parts[4]) == dow;

                return minuteMatch && hourMatch && domMatch && monthMatch && dowMatch;
            }
        } catch (NumberFormatException ignored) {}

        return false;
    }
}
