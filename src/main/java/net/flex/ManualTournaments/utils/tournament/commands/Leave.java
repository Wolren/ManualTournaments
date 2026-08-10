package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.flex.ManualTournaments.utils.SharedComponents.optional;

public class Leave implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = optional(sender);
        if (player == null) return true;
        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament leave <name>");
            return true;
        }

        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t != null && t.getPhase() == Tournament.Phase.IN_PROGRESS) {
            TournamentManager.getInstance().requireConfirm(player,
                    "Forfeit from tournament '§e" + args[1] + "§6'? This counts as a loss.",
                    () -> {
                        TournamentManager.getInstance().leaveTournament(args[1], player.getUniqueId());
                        player.sendMessage("§aYou forfeited from '§e" + args[1] + "§a'.");
                    });
            return true;
        }

        boolean left = TournamentManager.getInstance().leaveTournament(args[1], player.getUniqueId());
        if (left) {
            player.sendMessage("§aLeft tournament '§e" + args[1] + "§a'.");
        } else {
            player.sendMessage("§6Could not leave tournament '§e" + args[1] + "§6'.");
        }
        return true;
    }
}
