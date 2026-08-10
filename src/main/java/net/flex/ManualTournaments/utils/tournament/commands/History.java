package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class History implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Collection<Tournament> all = TournamentManager.getInstance().getTournaments().values();
        List<Tournament> finished = all.stream()
                .filter(t -> t.getPhase() == Tournament.Phase.FINISHED)
                .sorted((a, b) -> Long.compare(b.getCreatedTime(), a.getCreatedTime()))
                .collect(Collectors.toList());
        if (finished.isEmpty()) {
            sender.sendMessage("§7No finished tournaments yet.");
            return true;
        }
        sender.sendMessage("§6=== Tournament History ===");
        int shown = 0;
        for (Tournament t : finished) {
            if (shown >= 15) break;
            String name = t.getName();
            String winner = t.getWinner() != null
                    ? Bukkit.getOfflinePlayer(t.getWinner()).getName()
                    : "?";
            if (winner == null) winner = t.getWinner().toString().substring(0, 8);
            sender.sendMessage(" §7- §e" + name + " §7-> Winner: §6" + winner
                    + " §7(" + t.getPlayerCount() + " players)");
            shown++;
        }
        if (finished.size() > 15) {
            sender.sendMessage(" §7... and " + (finished.size() - 15) + " more.");
        }
        return true;
    }
}
