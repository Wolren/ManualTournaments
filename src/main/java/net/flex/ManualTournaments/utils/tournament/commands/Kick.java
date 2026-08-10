package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Kick implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.kick")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage("§7Usage: §e/tournament kick <name> <player>");
            return true;
        }
        Player target = Bukkit.getPlayer(args[2]);
        if (target == null) {
            sender.sendMessage("§6Player '§e" + args[2] + "§6' not found.");
            return true;
        }
        boolean kicked = TournamentManager.getInstance().kickPlayer(args[1], target.getUniqueId());
        if (kicked) {
            sender.sendMessage("§aKicked §e" + target.getName() + " §afrom tournament '§e" + args[1] + "§a'.");
            target.sendMessage("§6You were kicked from tournament '§e" + args[1] + "§6'.");
        } else {
            sender.sendMessage("§6Could not kick. Check the tournament exists and is in registration phase.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
