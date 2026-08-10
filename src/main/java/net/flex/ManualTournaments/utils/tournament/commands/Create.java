package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.flex.ManualTournaments.utils.SharedComponents.config;

public class Create implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = TournamentSubCommand.checkPlayer(sender);
        if (player == null) return true;
        if (!player.hasPermission("mt.tournament.create")) {
            player.sendMessage("§6You don't have permission to create tournaments.");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament create <name> [maxPlayers] [arena] [kit]");
            return true;
        }

        String name = args[1];

        // Validate name: alphanumeric, underscores, hyphens only
        if (!name.matches("^[a-zA-Z0-9_-]{2,32}$")) {
            player.sendMessage("§6Tournament name must be 2-32 characters, alphanumeric with underscores and hyphens only.");
            return true;
        }

        int maxPlayers = args.length > 2 ? TournamentSubCommand.parseInt(args[2], 16) : 16;
        String arena = args.length > 3 ? args[3] : config.getString("current-arena", "");
        String kit = args.length > 4 ? args[4] : config.getString("current-kit", "");
        int teamSize = args.length > 5 ? TournamentSubCommand.parseInt(args[5], 1) : 1;

        if (!DataStore.getInstance().hasArena(arena)) {
            player.sendMessage("§6Arena '§e" + arena + "§6' doesn't exist. Create it with §e/arena create");
            return true;
        }
        if (!DataStore.getInstance().hasKit(kit)) {
            player.sendMessage("§6Kit '§e" + kit + "§6' doesn't exist. Create it with §e/kit create");
            return true;
        }
        if (teamSize < 1 || teamSize > 16) {
            player.sendMessage("§6Team size must be 1-16.");
            return true;
        }
        // Ensure at least 2 players can play
        if (maxPlayers < 2) {
            player.sendMessage("§6Max players must be at least 2.");
            return true;
        }

        boolean created = TournamentManager.getInstance().createTournament(name, maxPlayers, arena, kit);
        if (created) {
            Tournament t = TournamentManager.getInstance().getTournament(name);
            if (t != null && teamSize > 1) t.setTeamSize(teamSize);
            TournamentManager.getInstance().saveAll();
            player.sendMessage("§aTournament '§e" + name + "§a' created.");
            player.sendMessage("§7  Max players: §e" + maxPlayers + "  §7Team size: §e" + teamSize);
            player.sendMessage("§7  Arena: §e" + arena + "  §7Kit: §e" + kit);
            if (teamSize > 1) {
                player.sendMessage("§7  This is a team tournament - players are grouped into teams of §e" + teamSize);
            }
            player.sendMessage("§7Players can join with: §e/tournament join " + name);
        } else {
            player.sendMessage("§6A tournament named '§e" + name + "§6' already exists.");
        }
        return true;
    }
}
