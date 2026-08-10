package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Set implements TournamentSubCommand {

    private static final List<String> SET_OPTIONS =
            Collections.unmodifiableList(java.util.Arrays.asList(
                    "arena", "kit", "maxplayers", "matchtimeout", "teamsize"));

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.set")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 4) {
            sender.sendMessage("§7Usage: §e/tournament set <name> <arena|kit|maxplayers> <value>");
            return true;
        }
        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t == null) {
            sender.sendMessage("§6Tournament '§e" + args[1] + "§6' doesn't exist.");
            return true;
        }
        if (t.getPhase() != Tournament.Phase.REGISTRATION) {
            sender.sendMessage("§6Can only modify tournament during registration phase.");
            return true;
        }

        String option = args[2].toLowerCase();
        String value = args[3];

        switch (option) {
            case "arena":
                if (!DataStore.getInstance().hasArena(value)) {
                    sender.sendMessage("§6Arena '§e" + value + "§6' doesn't exist.");
                    return true;
                }
                t.setArenaName(value);
                sender.sendMessage("§aTournament arena set to §e" + value);
                break;
            case "kit":
                if (!DataStore.getInstance().hasKit(value)) {
                    sender.sendMessage("§6Kit '§e" + value + "§6' doesn't exist.");
                    return true;
                }
                t.setKitName(value);
                sender.sendMessage("§aTournament kit set to §e" + value);
                break;
            case "maxplayers":
                int max = TournamentSubCommand.parseInt(value, -1);
                if (max <= 0 || (max & (max - 1)) != 0 || max > 64) {
                    sender.sendMessage("§6maxPlayers must be a power of 2 (2, 4, 8, 16, 32, 64).");
                    return true;
                }
                if (t.getPlayerCount() > max) {
                    sender.sendMessage("§6Cannot reduce maxPlayers below current player count (" + t.getPlayerCount() + ").");
                    return true;
                }
                sender.sendMessage("§7Max players will apply to new tournaments. Recreate to change.");
                break;
            case "matchtimeout":
                int timeout = TournamentSubCommand.parseInt(value, -1);
                if (timeout < 0 || timeout > 3600) {
                    sender.sendMessage("§6Match timeout must be 0-3600 seconds (0 = use config default).");
                    return true;
                }
                t.setMatchTimeout(timeout);
                sender.sendMessage("§aMatch timeout set to §e" + timeout + " §aseconds (0 = config default).");
                break;
            case "teamsize":
                int ts = TournamentSubCommand.parseInt(value, -1);
                if (ts < 1 || ts > 16) {
                    sender.sendMessage("§6Team size must be 1-16.");
                    return true;
                }
                if (t.getPlayerCount() > 0 && t.getPlayerCount() < ts * 2 && t.getPlayerCount() >= 2) {
                    sender.sendMessage("§6Current player count (" + t.getPlayerCount() + ") needs at least " + (ts * 2) + " for 2 full teams.");
                    return true;
                }
                t.setTeamSize(ts);
                sender.sendMessage("§aTeam size set to §e" + ts + "§a.");
                break;
            default:
                sender.sendMessage("§6Unknown option. Use: arena, kit, maxplayers, matchtimeout, teamsize");
        }
        TournamentManager.getInstance().saveAll();
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) return SET_OPTIONS;
        if (args.length == 2) {
            String option = args[0].toLowerCase();
            if (option.equals("arena")) return new ArrayList<>(DataStore.getInstance().getArenaNames());
            if (option.equals("kit")) return new ArrayList<>(DataStore.getInstance().getKitNames());
        }
        return Collections.emptyList();
    }
}
