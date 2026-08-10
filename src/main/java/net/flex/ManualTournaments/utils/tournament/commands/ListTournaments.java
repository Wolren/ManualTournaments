package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

import java.util.Collection;

public class ListTournaments implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Collection<Tournament> all = TournamentManager.getInstance().getTournaments().values();
        if (all.isEmpty()) {
            sender.sendMessage("§7No tournaments exist. Create one with §e/tournament create");
            return true;
        }
        sender.sendMessage("§6=== Tournaments ===");
        for (Tournament t : all) {
            String phaseColor;
            switch (t.getPhase()) {
                case REGISTRATION: phaseColor = "§a"; break;
                case IN_PROGRESS:  phaseColor = "§e"; break;
                case FINISHED:     phaseColor = "§7"; break;
                case CANCELLED:    phaseColor = "§c"; break;
                default:           phaseColor = "§7";
            }
            sender.sendMessage(" §e" + t.getName() + " " + phaseColor + t.getPhase().name()
                    + " §7(" + t.getPlayerCount() + "/" + t.getMaxPlayers() + ")");
        }
        return true;
    }
}
