package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

public class Pause implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.pause")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("§7Usage: §e/tournament pause <name>");
            return true;
        }
        boolean paused = TournamentManager.getInstance().pauseTournament(args[1]);
        if (!paused) {
            sender.sendMessage("§6Could not pause. Check tournament exists and is in progress.");
        }
        return true;
    }
}
