package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ForceAdvance implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        Player player = TournamentSubCommand.checkPlayer(sender);
        if (player == null) return true;
        if (!player.hasPermission("mt.tournament.forceadvance")) {
            player.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 3) {
            player.sendMessage("§7Usage: §e/tournament forceadvance <name> <player>");
            return true;
        }
        Player target = Bukkit.getPlayer(args[2]);
        if (target == null) {
            player.sendMessage("§6Player '§e" + args[2] + "§6' not found.");
            return true;
        }
        TournamentManager.getInstance().requireConfirm(player,
                "Force-advance tournament '§e" + args[1] + "§6' - " + target.getName() + " wins?",
                () -> {
                    TournamentManager.getInstance().forceAdvance(args[1], target.getUniqueId());
                    player.sendMessage("§aForce-advanced.");
                });
        return true;
    }
}
