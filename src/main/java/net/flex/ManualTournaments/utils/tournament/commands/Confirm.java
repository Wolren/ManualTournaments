package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Confirm implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = TournamentSubCommand.checkPlayer(sender);
        if (player == null) return true;
        TournamentManager.getInstance().confirmAction(player);
        return true;
    }
}
