package net.flex.ManualTournaments.utils.tournament;

import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleMatcherTest {

    private ZonedDateTime at(int year, int month, int day, int hour, int minute) {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0,
                java.time.ZoneId.of("UTC"));
    }

    // === HH:mm format ===

    @Test
    void testSimpleTimeMatches() {
        assertTrue(ScheduleMatcher.matches("18:30", at(2026, 8, 10, 18, 30)));
    }

    @Test
    void testSimpleTimeMismatchMinute() {
        assertFalse(ScheduleMatcher.matches("18:30", at(2026, 8, 10, 18, 31)));
    }

    @Test
    void testSimpleTimeMismatchHour() {
        assertFalse(ScheduleMatcher.matches("18:30", at(2026, 8, 10, 19, 30)));
    }

    @Test
    void testSimpleTimeIgnoresDate() {
        // Daily schedule — same time on any day matches
        assertTrue(ScheduleMatcher.matches("18:30", at(2026, 1, 1, 18, 30)));
        assertTrue(ScheduleMatcher.matches("18:30", at(2026, 12, 31, 18, 30)));
    }

    // === Cron-like format ===

    @Test
    void testCronExactMinuteHour() {
        assertTrue(ScheduleMatcher.matches("0 18 * * 6", at(2026, 8, 8, 18, 0))); // Saturday
        assertFalse(ScheduleMatcher.matches("0 18 * * 6", at(2026, 8, 9, 18, 0))); // Sunday
    }

    @Test
    void testCronWildcardMinute() {
        // Any minute in hour 18 on the given weekday
        assertTrue(ScheduleMatcher.matches("* 18 * * 6", at(2026, 8, 8, 18, 42)));
        assertFalse(ScheduleMatcher.matches("* 18 * * 6", at(2026, 8, 8, 17, 42)));
    }

    @Test
    void testCronWildcardHour() {
        assertTrue(ScheduleMatcher.matches("30 * * * 6", at(2026, 8, 8, 7, 30)));
        assertTrue(ScheduleMatcher.matches("30 * * * 6", at(2026, 8, 8, 23, 30)));
        assertFalse(ScheduleMatcher.matches("30 * * * 6", at(2026, 8, 8, 7, 31)));
    }

    @Test
    void testCronDayOfWeekSundayIsZero() {
        assertTrue(ScheduleMatcher.matches("0 18 * * 0", at(2026, 8, 9, 18, 0))); // Sunday
        assertFalse(ScheduleMatcher.matches("0 18 * * 0", at(2026, 8, 8, 18, 0))); // Saturday
    }

    @Test
    void testCronAllWildcards() {
        assertTrue(ScheduleMatcher.matches("* * * * *", at(2026, 8, 10, 12, 34)));
    }

    @Test
    void testCronDomMonthMustBeWildcard() {
        // Non-wildcard dom/month are not supported — must not fire
        assertFalse(ScheduleMatcher.matches("0 18 15 * 6", at(2026, 8, 15, 18, 0)));
        assertFalse(ScheduleMatcher.matches("0 18 * 8 6", at(2026, 8, 8, 18, 0)));
    }

    // === Malformed input ===

    @Test
    void testMalformedReturnsFalse() {
        assertFalse(ScheduleMatcher.matches("", at(2026, 8, 10, 18, 0)));
        assertFalse(ScheduleMatcher.matches("not-a-schedule", at(2026, 8, 10, 18, 0)));
        assertFalse(ScheduleMatcher.matches("25:99", at(2026, 8, 10, 18, 0)));
        assertFalse(ScheduleMatcher.matches("0 18 * *", at(2026, 8, 8, 18, 0))); // 4 fields
        assertFalse(ScheduleMatcher.matches("x 18 * * 6", at(2026, 8, 8, 18, 0)));
    }
}
