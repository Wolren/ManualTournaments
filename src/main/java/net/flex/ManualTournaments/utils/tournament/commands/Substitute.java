package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Substitute implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.substitute")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 4) {
            sender.sendMessage("§7Usage: §e/tournament substitute <name> <oldPlayer> <newPlayer>");
            return true;
        }
        Player oldPlayer = Bukkit.getPlayer(args[2]);
        Player newPlayer = Bukkit.getPlayer(args[3]);
        if (oldPlayer == null) {
            sender.sendMessage("§6Player '§e" + args[2] + "§6' not found.");
            return true;
        }
        if (newPlayer == null) {
            sender.sendMessage("§6Player '§e" + args[3] + "§6' not found.");
            return true;
        }
        boolean substituted = TournamentManager.getInstance().substitutePlayer(
                args[1], oldPlayer.getUniqueId(), newPlayer.getUniqueId()
        );
        if (substituted) {
            sender.sendMessage("§aSubstituted §e" + oldPlayer.getName() + " §a-> §e" + newPlayer.getName()
                    + " §ain tournament '§e" + args[1] + "§a'.");
            oldPlayer.sendMessage("§6You have been replaced by §e" + newPlayer.getName() + " §6in tournament '§e" + args[1] + "§6'.");
            newPlayer.sendMessage("§aYou have been added to tournament '§e" + args[1] + "§a' as a substitute for §e" + oldPlayer.getName() + "§a.");
        } else {
            sender.sendMessage("§6Could not substitute. Check the tournament exists, is in registration phase, and the old player is registered.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1 || args.length == 2) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
