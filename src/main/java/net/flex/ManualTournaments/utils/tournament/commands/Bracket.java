package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentGUI;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.flex.ManualTournaments.utils.SharedComponents.optional;

public class Bracket implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = optional(sender);
        if (player == null) return true;
        if (args.length < 2 && TournamentManager.getInstance().getTournaments().size() == 1) {
            // Single tournament - open its bracket directly
            String name = TournamentManager.getInstance().getTournamentNames().get(0);
            TournamentGUI.openBracket(player, TournamentManager.getInstance().getTournament(name));
            return true;
        }
        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament bracket <name>");
            return true;
        }
        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t == null) {
            player.sendMessage("§6Tournament '§e" + args[1] + "§6' doesn't exist.");
            return true;
        }
        TournamentGUI.openBracket(player, t);
        return true;
    }
}
