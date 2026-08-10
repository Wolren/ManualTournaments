package net.flex.ManualTournaments.utils.tournament;

import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.tournament.commands.Bracket;
import net.flex.ManualTournaments.utils.tournament.commands.Cancel;
import net.flex.ManualTournaments.utils.tournament.commands.Confirm;
import net.flex.ManualTournaments.utils.tournament.commands.Create;
import net.flex.ManualTournaments.utils.tournament.commands.Delete;
import net.flex.ManualTournaments.utils.tournament.commands.ForceAdvance;
import net.flex.ManualTournaments.utils.tournament.commands.ForceStart;
import net.flex.ManualTournaments.utils.tournament.commands.History;
import net.flex.ManualTournaments.utils.tournament.commands.Info;
import net.flex.ManualTournaments.utils.tournament.commands.Join;
import net.flex.ManualTournaments.utils.tournament.commands.Kick;
import net.flex.ManualTournaments.utils.tournament.commands.Leave;
import net.flex.ManualTournaments.utils.tournament.commands.ListTournaments;
import net.flex.ManualTournaments.utils.tournament.commands.Migrate;
import net.flex.ManualTournaments.utils.tournament.commands.Pause;
import net.flex.ManualTournaments.utils.tournament.commands.Reload;
import net.flex.ManualTournaments.utils.tournament.commands.Resume;
import net.flex.ManualTournaments.utils.tournament.commands.Set;
import net.flex.ManualTournaments.utils.tournament.commands.SetPrize;
import net.flex.ManualTournaments.utils.tournament.commands.SpectateTournament;
import net.flex.ManualTournaments.utils.tournament.commands.Start;
import net.flex.ManualTournaments.utils.tournament.commands.Stats;
import net.flex.ManualTournaments.utils.tournament.commands.Substitute;
import net.flex.ManualTournaments.utils.tournament.commands.TournamentSubCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TournamentCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "create", "join", "leave", "start", "cancel", "info", "list",
            "set", "forcestart", "bracket", "setprize", "spectate", "pause", "resume",
            "forceadvance", "delete", "substitute", "reload", "history",
            "confirm", "kick", "stats", "migrate"
    );

    private static final Map<String, TournamentSubCommand> HANDLERS = new HashMap<>();

    static {
        HANDLERS.put("create", new Create());
        HANDLERS.put("join", new Join());
        HANDLERS.put("leave", new Leave());
        HANDLERS.put("start", new Start());
        HANDLERS.put("forcestart", new ForceStart());
        HANDLERS.put("cancel", new Cancel());
        HANDLERS.put("info", new Info());
        HANDLERS.put("list", new ListTournaments());
        HANDLERS.put("set", new Set());
        HANDLERS.put("bracket", new Bracket());
        HANDLERS.put("setprize", new SetPrize());
        HANDLERS.put("spectate", new SpectateTournament());
        HANDLERS.put("pause", new Pause());
        HANDLERS.put("resume", new Resume());
        HANDLERS.put("forceadvance", new ForceAdvance());
        HANDLERS.put("delete", new Delete());
        HANDLERS.put("substitute", new Substitute());
        HANDLERS.put("reload", new Reload());
        HANDLERS.put("history", new History());
        HANDLERS.put("confirm", new Confirm());
        HANDLERS.put("kick", new Kick());
        HANDLERS.put("stats", new Stats());
        HANDLERS.put("migrate", new Migrate());
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        TournamentSubCommand handler = HANDLERS.get(args[0].toLowerCase());
        if (handler == null) {
            sendUsage(sender);
            return true;
        }
        return handler.execute(sender, args);
    }

    // --- Tab completion ---
    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return SUBCOMMANDS;
        }
        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            switch (sub) {
                case "join":
                case "leave":
                case "start":
                case "forcestart":
                case "cancel":
                case "info":
                case "set":
                case "setprize":
                case "spectate":
                case "pause":
                case "resume":
                case "forceadvance":
                case "delete":
                case "substitute":
                case "kick":
                case "bracket":
                    return TournamentManager.getInstance().getTournamentNames();
                default:
                    return Collections.emptyList();
            }
        }
        if (args.length >= 3) {
            TournamentSubCommand handler = HANDLERS.get(args[0].toLowerCase());
            if (handler != null) {
                return handler.onTabComplete(sender, Arrays.copyOfRange(args, 1, args.length));
            }
        }
        return Collections.emptyList();
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("§6=== Tournament Commands ===");
        sender.sendMessage("§e/tournament create <name> [maxPlayers] [arena] [kit] [teamSize] §7- Create");
        sender.sendMessage("§e/tournament join <name> §7- Join tournament");
        sender.sendMessage("§e/tournament leave <name> §7- Leave tournament");
        sender.sendMessage("§e/tournament start <name> §7- Start tournament");
        sender.sendMessage("§e/tournament forcestart <name> §7- Force start (admin)");
        sender.sendMessage("§e/tournament cancel <name> §7- Cancel tournament");
        sender.sendMessage("§e/tournament pause <name> §7- Pause tournament");
        sender.sendMessage("§e/tournament resume <name> §7- Resume tournament");
        sender.sendMessage("§e/tournament forceadvance <name> <player> §7- Force-advance match");
        sender.sendMessage("§e/tournament delete <name> §7- Delete tournament");
        sender.sendMessage("§e/tournament substitute <name> <old> <new> §7- Replace a player");
        sender.sendMessage("§e/tournament reload §7- Reload tournament data");
        sender.sendMessage("§e/tournament history §7- Past winners");
        sender.sendMessage("§e/tournament info <name> §7- Tournament info");
        sender.sendMessage("§e/tournament list §7- List tournaments");
        sender.sendMessage("§e/tournament set <name> <opt> <val> §7- Modify settings");
        sender.sendMessage("§e/tournament setprize <name> add|remove|list §7- Manage prizes");
        sender.sendMessage("§e/tournament spectate <name> §7- Spectate tournament");
        sender.sendMessage("§e/tournament stats [player] §7- View statistics");
        sender.sendMessage("§e/tournament migrate §7- Migrate YAML data to MySQL");
        sender.sendMessage("§e/tournament confirm §7- Confirm pending action");
        sender.sendMessage("§e/tournament bracket <name> §7- Open bracket view");
    }
}
