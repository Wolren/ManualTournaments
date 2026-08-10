package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

public class ForceStart implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.forcestart")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("§7Usage: §e/tournament forcestart <name>");
            return true;
        }
        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t == null) {
            sender.sendMessage("§6Tournament '§e" + args[1] + "§6' doesn't exist.");
            return true;
        }
        t.setStartedByForce(true);
        boolean started = TournamentManager.getInstance().startTournament(args[1]);
        if (started) {
            Bukkit.broadcastMessage("§6[Tournament] §e" + args[1] + " §7force-started by admin!");
        } else {
            sender.sendMessage("§6Could not force-start. Check tournament status and player count.");
        }
        return true;
    }
}
