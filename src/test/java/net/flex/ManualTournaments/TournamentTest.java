package net.flex.ManualTournaments;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentMatch;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Tournament bracket logic.
 * Tournament has no Bukkit dependencies — pure Java tested directly.
 */
class TournamentTest {

    private static UUID uuid(int seed) {
        return new UUID(seed, seed);
    }

    private Tournament makeTournament(int playerCount) {
        Tournament t = new Tournament("test", 64, "arena", "kit");
        for (int i = 0; i < playerCount; i++) {
            t.addPlayer(uuid(i));
        }
        return t;
    }

    private Tournament makeTeamTournament(int playerCount, int teamSize) {
        Tournament t = new Tournament("team-test", playerCount, "arena", "kit");
        t.setTeamSize(teamSize);
        for (int i = 0; i < playerCount; i++) {
            t.addPlayer(uuid(i));
        }
        return t;
    }

    // === Player management ===

    @Test
    void testAddPlayer() {
        Tournament t = makeTournament(8);
        assertEquals(8, t.getPlayerCount());
        assertTrue(t.getPlayers().contains(uuid(0)));
        assertTrue(t.getPlayers().contains(uuid(7)));
    }

    @Test
    void testAddPlayerDuringBracketRejected() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        assertFalse(t.addPlayer(uuid(99)));
    }

    @Test
    void testRemovePlayer() {
        Tournament t = makeTournament(4);
        assertTrue(t.removePlayer(uuid(0)));
        assertEquals(3, t.getPlayerCount());
    }

    @Test
    void testRemovePlayerAfterStartRejected() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        assertFalse(t.removePlayer(uuid(0)));
    }

    @Test
    void testMaxPlayersEnforced() {
        Tournament t = new Tournament("test", 4, "arena", "kit");
        t.addPlayer(uuid(0));
        t.addPlayer(uuid(1));
        t.addPlayer(uuid(2));
        t.addPlayer(uuid(3));
        assertFalse(t.addPlayer(uuid(4)));
    }

    @Test
    void testDuplicatePlayerRejected() {
        Tournament t = makeTournament(4);
        assertFalse(t.addPlayer(uuid(0)));
    }

    @Test
    void testCanStartMin2() {
        Tournament t = makeTournament(2);
        assertTrue(t.canStart());
    }

    @Test
    void testCanStartMin1Rejected() {
        Tournament t = makeTournament(1);
        assertFalse(t.canStart());
    }

    // === Bracket generation — basic ===

    @Test
    void testBracketGenerated() {
        Tournament t = makeTournament(8);
        t.generateBracket();
        assertEquals(Tournament.Phase.IN_PROGRESS, t.getPhase());
        assertEquals(3, t.getTotalRounds()); // 8 -> 3 rounds
        assertEquals(4, t.getBracket().get(0).size()); // 4 matches in round 0
        assertEquals(2, t.getBracket().get(1).size()); // 2 in round 1
        assertEquals(1, t.getBracket().get(2).size()); // 1 in round 2
    }

    @Test
    void testBracket2Players() {
        Tournament t = makeTournament(2);
        t.generateBracket();
        assertEquals(1, t.getTotalRounds());
        assertEquals(1, t.getBracket().get(0).size());
    }

    @Test
    void testBracket64Players() {
        Tournament t = makeTournament(64);
        t.generateBracket();
        assertEquals(6, t.getTotalRounds()); // 2^6 = 64
        assertEquals(32, t.getBracket().get(0).size());
    }

    @Test
    void testBracketNonPowerOf2() {
        Tournament t = makeTournament(5);
        t.generateBracket();
        assertEquals(3, t.getTotalRounds()); // next power of 2 = 8 -> 3 rounds
        // 5 players -> 8 slots with 3 byes; no match may contain two nulls
        long byeCount = t.getBracket().get(0).stream().filter(TournamentMatch::isBye).count();
        assertEquals(3, byeCount);
        for (TournamentMatch match : t.getBracket().get(0)) {
            boolean hasPlayer1 = match.getPlayer1() != null;
            boolean hasPlayer2 = match.getPlayer2() != null;
            assertTrue(hasPlayer1 || hasPlayer2, "match with both slots null at r0m"
                    + match.getMatchIndex());
        }
    }

    @Test
    void testBracketSinglePlayerFinished() {
        Tournament t = makeTournament(1);
        t.generateBracket();
        assertEquals(Tournament.Phase.FINISHED, t.getPhase());
    }

    // === Bracket progression ===

    @Test
    void testAdvanceWinnerThroughFullBracket() {
        Tournament t = makeTournament(8);
        t.generateBracket();

        // Simulate all matches in round 0
        for (TournamentMatch match : t.getBracket().get(0)) {
            if (match.isBye()) continue;
            assertFalse(match.isPlayed());
            UUID winner = match.getPlayer1(); // p1 always wins
            List<int[]> next = t.advanceWinner(0, match.getMatchIndex(), winner);
            assertTrue(match.isPlayed());
            assertEquals(winner, match.getWinner());
            // After 4 matches in round 0, round 1 should start getting populated
            if (match.getMatchIndex() % 2 == 0) {
                // First match of a pair places winner in next round's player1 slot
                TournamentMatch nextMatch = t.getMatch(1, match.getMatchIndex() / 2);
                assertNotNull(nextMatch);
            }
        }

        // All round 0 matches should be played
        assertTrue(t.allMatchesInRoundFinished(0));

        // Round 1 should have 2 matches (4 winners)
        assertEquals(2, t.getBracket().get(1).size());
        assertTrue(t.getBracket().get(1).stream().allMatch(m -> m.getPlayer1() != null));

        // Advance round 1
        for (TournamentMatch match : t.getBracket().get(1)) {
            UUID winner = match.getPlayer1();
            t.advanceWinner(1, match.getMatchIndex(), winner);
        }

        // Final round should have 1 match
        assertEquals(1, t.getBracket().get(2).size());
        TournamentMatch finals = t.getBracket().get(2).get(0);
        assertNotNull(finals.getPlayer1());
        assertNotNull(finals.getPlayer2());

        // Advance finals
        t.advanceWinner(2, 0, finals.getPlayer1());

        // Tournament should be finished
        assertEquals(Tournament.Phase.FINISHED, t.getPhase());
        assertNotNull(t.getWinner());
    }

    @Test
    void testAdvanceWinnerReturnsNextMatches() {
        Tournament t = makeTournament(4);
        t.generateBracket();

        // Advance first match of round 0 — should not start next round yet
        TournamentMatch m0 = t.getBracket().get(0).get(0);
        List<int[]> next = t.advanceWinner(0, 0, m0.getPlayer1());
        assertTrue(next.isEmpty()); // round not complete

        // Advance second match — round complete, should trigger next
        TournamentMatch m1 = t.getBracket().get(0).get(1);
        next = t.advanceWinner(0, 1, m1.getPlayer1());
        assertFalse(next.isEmpty());
        assertEquals(1, next.get(0)[0]); // round 1
        assertEquals(0, next.get(0)[1]); // match 0
    }

    // === Bye handling ===

    @Test
    void testByesUnplayedAtGeneration() {
        Tournament t = makeTournament(3);
        t.generateBracket();
        // 3 players -> 4 slots -> 1 bye
        long byeCount = t.getBracket().get(0).stream().filter(TournamentMatch::isBye).count();
        assertEquals(1, byeCount);
        // Bye matches are NOT pre-played — scheduleNextMatches advances them
        long played = t.getBracket().get(0).stream().filter(TournamentMatch::isPlayed).count();
        assertEquals(0, played);
        // The single player in the bye match is a real player, not null
        TournamentMatch bye = t.getBracket().get(0).stream().filter(TournamentMatch::isBye)
                .findFirst().orElseThrow();
        assertNotNull(bye.getPlayer1());
        assertNull(bye.getPlayer2());
    }

    @Test
    void testByeWinnerNotNull() {
        Tournament t = makeTournament(3);
        t.generateBracket();
        // Advancing the bye match (as scheduleNextMatches does) yields a non-null winner
        TournamentMatch bye = t.getBracket().get(0).stream().filter(TournamentMatch::isBye)
                .findFirst().orElseThrow();
        UUID winner = bye.getPlayer1() != null ? bye.getPlayer1() : bye.getPlayer2();
        assertNotNull(winner);
        t.advanceWinner(bye.getRound(), bye.getMatchIndex(), winner);
        assertTrue(bye.isPlayed());
        assertEquals(winner, bye.getWinner());
    }

    @Test
    void testNonPowerOf2BracketCompletes() {
        // Regression: 5, 6, 7 player brackets used to stall forever because
        // byes were pre-played and their winners never advanced.
        for (int n : new int[]{3, 5, 6, 7, 9, 12, 15}) {
            Tournament t = makeTournament(n);
            t.generateBracket();
            // Simulate scheduleNextMatches: advance byes, then play full matches (p1 wins)
            for (int guard = 0; guard < 100; guard++) {
                boolean progressed = false;
                for (int r = 0; r < t.getBracket().size(); r++) {
                    for (TournamentMatch m : t.getBracket().get(r)) {
                        if (m.isPlayed()) continue;
                        if (m.isBye()) {
                            UUID winner = m.getPlayer1() != null ? m.getPlayer1() : m.getPlayer2();
                            t.advanceWinner(r, m.getMatchIndex(), winner);
                            progressed = true;
                        } else if (m.getPlayer1() != null && m.getPlayer2() != null) {
                            t.advanceWinner(r, m.getMatchIndex(), m.getPlayer1());
                            progressed = true;
                        }
                    }
                }
                if (!progressed) break;
            }
            assertEquals(Tournament.Phase.FINISHED, t.getPhase(),
                    "tournament with " + n + " players stalled");
            assertNotNull(t.getWinner(),
                    "tournament with " + n + " players has no winner");
            // Every played match must have a real winner
            for (List<TournamentMatch> round : t.getBracket()) {
                for (TournamentMatch m : round) {
                    if (m.isPlayed()) {
                        assertNotNull(m.getWinner(), "null winner at n=" + n + " r" + m.getRound()
                                + "m" + m.getMatchIndex());
                    }
                }
            }
        }
    }

    // === Team tournaments ===

    @Test
    void testTeamTournamentBracket() {
        Tournament t = makeTeamTournament(12, 3); // 12 players, teams of 3 -> 4 teams
        t.generateBracket();
        // 4 teams -> 2 rounds
        assertEquals(2, t.getTotalRounds());
        assertEquals(2, t.getBracket().get(0).size()); // 2 first-round matches
        assertEquals(4, t.getTeamCount());
    }

    @Test
    void testTeamMembersPopulated() {
        Tournament t = makeTeamTournament(8, 2); // 8 players, teams of 2 -> 4 teams
        t.generateBracket();
        // Each team should have 2 members
        for (List<TournamentMatch> round : t.getBracket()) {
            for (TournamentMatch match : round) {
                if (match.getPlayer1() != null) {
                    assertEquals(2, t.getTeamMembers(match.getPlayer1()).size());
                }
                if (match.getPlayer2() != null) {
                    assertEquals(2, t.getTeamMembers(match.getPlayer2()).size());
                }
            }
        }
    }

    @Test
    void testTeamTournamentIncompleteTeams() {
        // 5 players with teamSize 3 -> only 1 full team, need 2 teams to play
        Tournament t = makeTeamTournament(5, 3);
        assertFalse(t.canStart(), "Need at least 6 players for 2 full teams of 3");
    }

    @Test
    void testTeamTournamentAdvance() {
        Tournament t = makeTeamTournament(8, 2); // 4 teams of 2
        t.generateBracket();

        // Advance first match
        TournamentMatch m0 = t.getBracket().get(0).get(0);
        t.advanceWinner(0, 0, m0.getPlayer1());
        t.advanceWinner(0, 1, m0.getPlayer2()); // actually get the other match

        // Actually let me do it properly
        for (TournamentMatch match : t.getBracket().get(0)) {
            if (!match.isPlayed()) {
                t.advanceWinner(0, match.getMatchIndex(), match.getPlayer1());
            }
        }

        // Finals should have both participants
        assertTrue(t.allMatchesInRoundFinished(0));
        TournamentMatch finals = t.getBracket().get(1).get(0);
        assertNotNull(finals.getPlayer1());
        assertNotNull(finals.getPlayer2());
    }

    // === Serialization ===

    @Test
    void testSerializeDeserialize() {
        Tournament t = makeTournament(4);
        t.setTeamSize(2);
        t.addPrizeCommand("give {player} diamond 1");
        t.setMatchTimeout(300);
        t.setScheduledStartTime(1000L);

        java.util.Map<String, Object> data = t.serialize();
        Tournament restored = Tournament.deserialize(data);

        assertEquals(t.getName(), restored.getName());
        assertEquals(t.getMaxPlayers(), restored.getMaxPlayers());
        assertEquals(t.getTeamSize(), restored.getTeamSize());
        assertEquals(t.getArenaName(), restored.getArenaName());
        assertEquals(t.getKitName(), restored.getKitName());
        assertEquals(t.getPlayerCount(), restored.getPlayerCount());
        assertEquals(1, restored.getPrizeCommands().size());
        assertEquals("give {player} diamond 1", restored.getPrizeCommands().get(0));
        assertEquals(300, restored.getMatchTimeout());
    }

    @Test
    void testSerializePhase() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        java.util.Map<String, Object> data = t.serialize();
        Tournament restored = Tournament.deserialize(data);
        // Phase should be preserved from the generated state
        assertEquals(Tournament.Phase.IN_PROGRESS, restored.getPhase());
    }

    @Test
    void testSerializeBracketRoundTrip() {
        Tournament t = makeTournament(6);
        t.generateBracket();
        // Play round 0: advance both real matches and one bye
        for (TournamentMatch m : t.getBracket().get(0)) {
            if (m.isPlayed()) continue;
            UUID winner = m.getPlayer1() != null ? m.getPlayer1() : m.getPlayer2();
            if (winner == null) continue;
            t.advanceWinner(0, m.getMatchIndex(), winner);
        }
        java.util.Map<String, Object> data = t.serialize();
        Tournament restored = Tournament.deserialize(data);

        assertEquals(Tournament.Phase.IN_PROGRESS, restored.getPhase());
        assertEquals(t.getTotalRounds(), restored.getTotalRounds());
        assertEquals(t.getCurrentRound(), restored.getCurrentRound());
        assertEquals(t.getBracket().size(), restored.getBracket().size());
        for (int r = 0; r < t.getBracket().size(); r++) {
            assertEquals(t.getBracket().get(r).size(), restored.getBracket().get(r).size());
            for (int m = 0; m < t.getBracket().get(r).size(); m++) {
                TournamentMatch a = t.getBracket().get(r).get(m);
                TournamentMatch b = restored.getBracket().get(r).get(m);
                assertEquals(a.getPlayer1(), b.getPlayer1());
                assertEquals(a.getPlayer2(), b.getPlayer2());
                assertEquals(a.getWinner(), b.getWinner());
                assertEquals(a.isPlayed(), b.isPlayed());
            }
        }
    }

    @Test
    void testSerializerCompactCodec() {
        Tournament t = makeTournament(6);
        t.generateBracket();
        for (TournamentMatch m : t.getBracket().get(0)) {
            if (m.isPlayed()) continue;
            UUID winner = m.getPlayer1() != null ? m.getPlayer1() : m.getPlayer2();
            if (winner == null) continue;
            t.advanceWinner(0, m.getMatchIndex(), winner);
        }
        String wire = net.flex.ManualTournaments.utils.tournament.TournamentSerializer.encode(t.getBracket());
        Tournament restored = new Tournament("wire", 64, "a", "k");
        restored.loadBracketMatches(net.flex.ManualTournaments.utils.tournament.TournamentSerializer.decode(wire));
        assertEquals(t.getBracket().size(), restored.getBracket().size());
        for (int r = 0; r < t.getBracket().size(); r++) {
            assertEquals(t.getBracket().get(r).size(), restored.getBracket().get(r).size());
            for (int m = 0; m < t.getBracket().get(r).size(); m++) {
                TournamentMatch a = t.getBracket().get(r).get(m);
                TournamentMatch b = restored.getBracket().get(r).get(m);
                assertEquals(a.getPlayer1(), b.getPlayer1());
                assertEquals(a.getPlayer2(), b.getPlayer2());
                assertEquals(a.getWinner(), b.getWinner());
                assertEquals(a.isPlayed(), b.isPlayed());
            }
        }
    }

    // === Edge cases ===

    @Test
    void testAdvanceWinnerInvalidRound() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        List<int[]> next = t.advanceWinner(99, 0, uuid(0));
        assertTrue(next.isEmpty());
    }

    @Test
    void testAdvanceWinnerInvalidMatch() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        List<int[]> next = t.advanceWinner(0, 99, uuid(0));
        assertTrue(next.isEmpty());
    }

    @Test
    void testNextPowerOf2() {
        assertEquals(1, Tournament.nextPowerOf2(0));
        assertEquals(1, Tournament.nextPowerOf2(1));
        assertEquals(2, Tournament.nextPowerOf2(2));
        assertEquals(4, Tournament.nextPowerOf2(3));
        assertEquals(8, Tournament.nextPowerOf2(5));
        assertEquals(64, Tournament.nextPowerOf2(33));
    }

    @Test
    void testCancel() {
        Tournament t = makeTournament(4);
        t.cancel();
        assertEquals(Tournament.Phase.CANCELLED, t.getPhase());
    }

    @Test
    void testGetNextMatch() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        TournamentMatch m = t.getNextMatch();
        assertNotNull(m);
        assertEquals(0, m.getRound());
    }

    @Test
    void testAllMatchesInRoundFinished() {
        Tournament t = makeTournament(4);
        t.generateBracket();
        assertFalse(t.allMatchesInRoundFinished(0));
    }
}
