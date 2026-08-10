package net.flex.ManualTournaments.utils.tournament.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * A single /tournament subcommand. Implementations are stateless: the
 * dispatcher owns the subcommand registry and tab-completion routing.
 */
public interface TournamentSubCommand {

    /**
     * Run the subcommand. Returns true when the command was handled.
     */
    boolean execute(CommandSender sender, String[] args);

    /**
     * Tab completion for this subcommand's own arguments (args[1..]).
     * Returns an empty list when this subcommand has no specific completions.
     */
    default List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    static Player checkPlayer(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§4Only players can use this command.");
            return null;
        }
        return (Player) sender;
    }
}
