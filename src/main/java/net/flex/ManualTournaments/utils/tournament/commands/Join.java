package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

import static net.flex.ManualTournaments.utils.SharedComponents.optional;

public class Join implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = optional(sender);
        if (player == null) return true;
        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament join <name>");
            return true;
        }

        String name = args[1];
        Tournament t = TournamentManager.getInstance().getTournament(name);
        if (t == null) {
            player.sendMessage("§6Tournament '§e" + name + "§6' doesn't exist.");
            return true;
        }
        if (t.getPhase() != Tournament.Phase.REGISTRATION) {
            player.sendMessage("§6Tournament '§e" + name + "§6' is not accepting players.");
            return true;
        }

        // Check if already in another tournament
        List<Tournament> active = TournamentManager.getInstance().getPlayerTournaments(player.getUniqueId());
        if (!active.isEmpty()) {
            player.sendMessage("§6You're already registered in '§e"
                    + active.get(0).getName() + "§6'. Leave first with §e/tournament leave");
            return true;
        }

        // Check per-tournament join permission if configured
        if (net.flex.ManualTournaments.Main.getPlugin().getConfig().getBoolean("tournament-require-join-permission", false)) {
            if (!player.hasPermission("mt.tournament.join." + name)) {
                player.sendMessage("§6You don't have permission to join this tournament.");
                return true;
            }
        }

        boolean joined = TournamentManager.getInstance().joinTournament(name, player.getUniqueId());
        if (joined) {
            player.sendMessage("§aJoined tournament '§e" + name + "§a' (" + t.getPlayerCount()
                    + "/" + t.getMaxPlayers() + ")");
            Bukkit.getLogger().info("[ManualTournaments] " + player.getName()
                    + " joined tournament '" + name + "'");
        } else if (t.getPlayerCount() >= t.getMaxPlayers()) {
            player.sendMessage("§6Tournament '§e" + name + "§6' is full (" + t.getMaxPlayers() + "/" + t.getMaxPlayers() + ")");
        } else {
            player.sendMessage("§6Could not join tournament '§e" + name + "§6'.");
        }
        return true;
    }
}
