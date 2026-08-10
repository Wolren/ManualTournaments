package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.stats.TournamentStats;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class Stats implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.stats")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        UUID targetId;
        String targetName;
        if (args.length >= 2) {
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§6Player '§e" + args[1] + "§6' not found.");
                return true;
            }
            targetId = target.getUniqueId();
            targetName = target.getName();
        } else {
            Player player = TournamentSubCommand.checkPlayer(sender);
            if (player == null) return true;
            targetId = player.getUniqueId();
            targetName = player.getName();
        }

        TournamentStats stats = TournamentStats.getInstance();
        if (!stats.hasData(targetId)) {
            sender.sendMessage("§7No tournament stats for §e" + targetName + "§7.");
            return true;
        }
        sender.sendMessage("§6=== Stats: §e" + targetName + " §6===");
        sender.sendMessage("§7Tournaments: §e" + stats.getTournamentsPlayed(targetId));
        sender.sendMessage("§7Wins: §e" + stats.getWins(targetId));
        sender.sendMessage("§7Losses: §e" + stats.getLosses(targetId));
        sender.sendMessage("§7Win rate: §e" + stats.getWinRate(targetId) + "%");
        return true;
    }
}
