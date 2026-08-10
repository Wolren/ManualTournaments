package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.UUID;

public class Info implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§7Usage: §e/tournament info <name>");
            return true;
        }
        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t == null) {
            sender.sendMessage("§6Tournament '§e" + args[1] + "§6' doesn't exist.");
            return true;
        }

        sender.sendMessage("§6=== §e" + t.getName() + " §6===");
        sender.sendMessage("§7Phase: §e" + t.getPhase().name());
        sender.sendMessage("§7Players: §e" + t.getPlayerCount() + "/" + t.getMaxPlayers());
        if (t.isTeamTournament()) {
            sender.sendMessage("§7Teams: §e" + t.getTeamCount() + "  §7Team size: §e" + t.getTeamSize());
        }
        sender.sendMessage("§7Arena: §e" + (t.getArenaName() != null ? t.getArenaName() : "§7not set"));
        sender.sendMessage("§7Kit: §e" + (t.getKitName() != null ? t.getKitName() : "§7not set"));

        if (t.getPhase() == Tournament.Phase.IN_PROGRESS) {
            int round = t.getActiveRound() + 1;
            int total = t.getTotalRounds();
            sender.sendMessage("§7Round: §e" + round + "/" + total);

            StringBuilder players = new StringBuilder("§7Participants: ");
            for (UUID uid : t.getPlayers()) {
                String name = Bukkit.getOfflinePlayer(uid).getName();
                if (name != null) {
                    boolean alive = t.getBracket().stream()
                            .flatMap(List::stream)
                            .filter(m -> m.containsPlayer(uid))
                            .noneMatch(m -> {
                                UUID w = m.getWinner();
                                return w != null && !w.equals(uid);
                            });
                    players.append(alive ? "§a" : "§7").append(name).append("§r, ");
                }
            }
            sender.sendMessage(players.toString().replaceAll(", $", ""));
        } else if (t.getPhase() == Tournament.Phase.FINISHED) {
            if (t.getWinner() != null) {
                String name = Bukkit.getOfflinePlayer(t.getWinner()).getName();
                sender.sendMessage("§7Winner: §6§l" + (name != null ? name : t.getWinner().toString()));
            }
        } else if (t.getPhase() == Tournament.Phase.REGISTRATION) {
            StringBuilder list = new StringBuilder("§7Registered: ");
            for (UUID uid : t.getPlayers()) {
                String name = Bukkit.getOfflinePlayer(uid).getName();
                list.append("§e").append(name != null ? name : "unknown").append("§7, ");
            }
            sender.sendMessage(list.toString().replaceAll(", $", ""));
        }
        return true;
    }
}
