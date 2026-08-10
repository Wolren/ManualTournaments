package net.flex.ManualTournaments.utils.tournament;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Compact, dependency-free codec for bracket persistence in MySQL.
 *
 * Wire format (rounds joined by '|', matches joined by ';', fields comma-joined):
 *   player1,player2,winner,played|player1,player2,winner,played;...
 *
 * UUIDs contain neither '|', ';' nor ',' so the format is unambiguous.
 * Empty fields encode null UUIDs. played is 1/0.
 */
public final class TournamentSerializer {

    private TournamentSerializer() {}

    /**
     * Encode a bracket (nested match list) to the compact wire format.
     */
    public static String encode(List<List<TournamentMatch>> bracket) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < bracket.size(); r++) {
            if (r > 0) sb.append('|');
            List<TournamentMatch> round = bracket.get(r);
            for (int m = 0; m < round.size(); m++) {
                if (m > 0) sb.append(';');
                TournamentMatch match = round.get(m);
                sb.append(uuid(match.getPlayer1())).append(',')
                        .append(uuid(match.getPlayer2())).append(',')
                        .append(uuid(match.getWinner())).append(',')
                        .append(match.isPlayed() ? '1' : '0');
            }
        }
        return sb.toString();
    }

    /**
     * Decode the compact wire format back into a bracket.
     */
    public static List<List<TournamentMatch>> decode(String data) {
        List<List<TournamentMatch>> bracket = new ArrayList<>();
        if (data == null || data.isEmpty()) return bracket;
        for (String roundStr : data.split("\\|")) {
            if (roundStr.isEmpty()) continue;
            List<TournamentMatch> round = new ArrayList<>();
            int mi = 0;
            for (String matchStr : roundStr.split(";")) {
                if (matchStr.isEmpty()) continue;
                String[] f = matchStr.split(",", -1);
                if (f.length < 4) continue;
                round.add(new TournamentMatch(uuid(f[0]), uuid(f[1]), round.size(), mi));
                TournamentMatch m = round.get(round.size() - 1);
                UUID winner = uuid(f[2]);
                boolean played = "1".equals(f[3]);
                if (played) m.setWinner(winner);
                mi++;
            }
            bracket.add(round);
        }
        return bracket;
    }

    /**
     * Map-based encode used by YAML persistence (round -> match maps).
     */
    public static List<List<Map<String, Object>>> encodeMaps(List<List<TournamentMatch>> bracket) {
        List<List<Map<String, Object>>> out = new ArrayList<>();
        for (List<TournamentMatch> round : bracket) {
            List<Map<String, Object>> roundOut = new ArrayList<>();
            for (TournamentMatch m : round) {
                Map<String, Object> mm = new HashMap<>();
                mm.put("player1", uuid(m.getPlayer1()));
                mm.put("player2", uuid(m.getPlayer2()));
                mm.put("winner", uuid(m.getWinner()));
                mm.put("played", m.isPlayed());
                roundOut.add(mm);
            }
            out.add(roundOut);
        }
        return out;
    }

    private static String uuid(UUID u) {
        return u != null ? u.toString() : "";
    }

    private static UUID uuid(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            return UUID.fromString(s);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
