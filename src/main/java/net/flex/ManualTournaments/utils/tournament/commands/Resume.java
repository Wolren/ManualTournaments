package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

public class Resume implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.pause")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("§7Usage: §e/tournament resume <name>");
            return true;
        }
        boolean resumed = TournamentManager.getInstance().resumeTournament(args[1]);
        if (!resumed) {
            sender.sendMessage("§6Could not resume. Check tournament exists and is paused.");
        }
        return true;
    }
}
