package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

public class Start implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§7Usage: §e/tournament start <name>");
            return true;
        }
        boolean started = TournamentManager.getInstance().startTournament(args[1]);
        if (started) {
            Tournament t = TournamentManager.getInstance().getTournament(args[1]);
            String msg = "§6[Tournament] §e" + args[1] + " §7has started! "
                    + t.getPlayers().size() + " players, " + t.getTotalRounds() + " rounds.";
            Bukkit.broadcastMessage(msg);
            Bukkit.getLogger().info("[ManualTournaments] Tournament '" + args[1] + "' started.");
        } else {
            sender.sendMessage("§6Could not start tournament '§e" + args[1]
                    + "§6'. Check it exists, has 2+ players, and is in registration phase.");
        }
        return true;
    }
}
