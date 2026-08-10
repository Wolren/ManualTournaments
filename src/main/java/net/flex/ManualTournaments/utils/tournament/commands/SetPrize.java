package net.flex.ManualTournaments.utils.tournament.commands;

import net.flex.ManualTournaments.utils.tournament.Tournament;
import net.flex.ManualTournaments.utils.tournament.TournamentManager;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SetPrize implements TournamentSubCommand {

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mt.tournament.setprize")) {
            sender.sendMessage("§6You don't have permission.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage("§7Usage:");
            sender.sendMessage("§e/tournament setprize <name> add <command>");
            sender.sendMessage("§e/tournament setprize <name> remove <index>");
            sender.sendMessage("§e/tournament setprize <name> list");
            sender.sendMessage("§7Use {player} as placeholder for winner name.");
            return true;
        }
        Tournament t = TournamentManager.getInstance().getTournament(args[1]);
        if (t == null) {
            sender.sendMessage("§6Tournament '§e" + args[1] + "§6' doesn't exist.");
            return true;
        }
        String action = args[2].toLowerCase();
        switch (action) {
            case "add": {
                if (args.length < 4) {
                    sender.sendMessage("§6Specify a command, e.g. §e give {player} diamond 64");
                    return true;
                }
                StringBuilder cmd = new StringBuilder();
                for (int i = 3; i < args.length; i++) {
                    if (i > 3) cmd.append(" ");
                    cmd.append(args[i]);
                }
                t.addPrizeCommand(cmd.toString());
                TournamentManager.getInstance().saveAll();
                sender.sendMessage("§aPrize added: §e/" + cmd);
                break;
            }
            case "remove": {
                if (args.length < 4) {
                    sender.sendMessage("§6Specify the prize index. Use §e/tournament setprize <name> list");
                    return true;
                }
                try {
                    int index = Integer.parseInt(args[3]);
                    if (index < 1 || index > t.getPrizeCommands().size()) {
                        sender.sendMessage("§6Index out of range (1-" + t.getPrizeCommands().size() + ").");
                        return true;
                    }
                    String removed = t.getPrizeCommands().get(index - 1);
                    t.removePrizeCommand(index - 1);
                    TournamentManager.getInstance().saveAll();
                    sender.sendMessage("§aRemoved prize §e#" + index + ": §7/" + removed);
                } catch (NumberFormatException e) {
                    sender.sendMessage("§6Index must be a number.");
                }
                break;
            }
            case "list": {
                List<String> prizes = t.getPrizeCommands();
                if (prizes.isEmpty()) {
                    sender.sendMessage("§7No prizes configured for §e" + t.getName());
                } else {
                    sender.sendMessage("§6=== Prizes for §e" + t.getName() + " §6===");
                    for (int i = 0; i < prizes.size(); i++) {
                        sender.sendMessage(" §e#" + (i + 1) + " §7/" + prizes.get(i));
                    }
                }
                break;
            }
            default:
                sender.sendMessage("§6Use: add, remove, or list.");
        }
        return true;
    }
}
