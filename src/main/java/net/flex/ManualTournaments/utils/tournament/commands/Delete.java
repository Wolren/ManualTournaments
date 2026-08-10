package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Delete implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = TournamentSubCommand.checkPlayer(sender);
        if (player == null) return true;
        if (!player.hasPermission("mt.tournament.delete")) {
            player.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament delete <name>");
            return true;
        }
        TournamentManager.getInstance().requireConfirm(player,
                "Delete tournament '§e" + args[1] + "§6' permanently?",
                () -> {
                    TournamentManager.getInstance().deleteTournament(args[1]);
                    player.sendMessage("§aTournament '§e" + args[1] + "§a' deleted.");
                });
        return true;
    }
}
