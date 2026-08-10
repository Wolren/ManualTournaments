package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

public class Reload implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.reload")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        TournamentManager.getInstance().reloadAll();
        sender.sendMessage("§aTournament data reloaded from disk.");
        return true;
    }
}
