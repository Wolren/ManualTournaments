package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Cancel implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = TournamentSubCommand.checkPlayer(sender);
        if (player == null) return true;
        if (!player.hasPermission("mt.tournament.cancel")) {
            player.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament cancel <name>");
            return true;
        }
        TournamentManager.getInstance().requireConfirm(player,
                "Cancel tournament '§e" + args[1] + "§6'?",
                () -> {
                    TournamentManager.getInstance().cancelTournament(args[1]);
                    player.sendMessage("§aTournament '§e" + args[1] + "§a' cancelled.");
                });
        return true;
    }
}
