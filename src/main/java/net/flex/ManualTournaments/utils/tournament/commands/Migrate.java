package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.TournamentDatabase;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

public class Migrate implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.reload")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (!TournamentDatabase.getInstance().isAvailable()) {
            sender.sendMessage("§6MySQL is not enabled or connected. Set mysql-enabled: true in config.yml and restart.");
            return true;
        }
        boolean migrated = TournamentManager.getInstance().migrateToMySQL();
        if (migrated) {
            sender.sendMessage("§aTournament data migrated from YAML to MySQL.");
        } else {
            sender.sendMessage("§6Migration failed. Check console for details.");
        }
        return true;
    }
}
