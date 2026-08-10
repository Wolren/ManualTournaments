package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.commands.Spectate;
import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static net.flex.ManualTournaments.utils.SharedComponents.optional;

public class SpectateTournament implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = optional(sender);
        if (player == null) return true;
        if (args.length < 2) {
            player.sendMessage("§7Usage: §e/tournament spectate <name>");
            return true;
        }
        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t == null) {
            player.sendMessage("§6Tournament '§e" + args[1] + "§6' doesn't exist.");
            return true;
        }
        if (t.getPhase() != Tournament.Phase.IN_PROGRESS) {
            player.sendMessage("§6Tournament is not in progress.");
            return true;
        }

        String arenaName = t.getArenaName();
        if (arenaName == null || !DataStore.getInstance().hasArena(arenaName)) {
            player.sendMessage("§6Tournament arena not configured.");
            return true;
        }

        // Use existing Spectate command for the teleport, but track as tournament spectator
        Spectate spectatorCmd = new Spectate();
        spectatorCmd.onCommand(player, null, "spectate", new String[]{arenaName});
        TournamentManager.getInstance().addSpectator(t.getName(), player.getUniqueId());
        player.sendMessage("§7Now spectating §e" + t.getName() + "§7. Use §e/spec stop §7to leave.");
        return true;
    }
}
