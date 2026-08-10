package net.flex.ManualTournaments.commands;

import lombok.SneakyThrows;
import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.factories.KitFactory;
import net.flex.ManualTournaments.factories.KitShortFactory;
import net.flex.ManualTournaments.guis.KitGUI;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static net.flex.ManualTournaments.Main.*;
import static net.flex.ManualTournaments.utils.SharedComponents.*;

public class Kit implements TabCompleter, CommandExecutor {
    @SneakyThrows
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String string, @NotNull String[] args) {
        Player player = optional(sender);
        if (player == null) return true;
        getPlugin().reloadConfig();
        config = getPlugin().getConfig();
        getKitConfig().load(getKitConfigFile());
        if (args.length == 0) {
            KitGUI.kitGUI(player);
        } else if (args.length == 1) {
            KitShortFactory.getCommand(args[0].toUpperCase()).execute(player, args[0]);
        } else if (args.length == 2) {
            KitFactory.getCommand(args[0].toUpperCase()).execute(player, args[1], DataStore.getInstance().hasKit(args[1]));
        } else if (args.length == 3) {
            Player target = Bukkit.getPlayer(args[2]);
            if (target != null) {
                KitFactory.getCommand(args[0].toUpperCase()).execute(target, args[1], DataStore.getInstance().hasKit(args[1]));
            }
        } else send(player, "kit-usage");
        return true;
    }

    @Nullable
    public List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String string, @NotNull String[] args) {
        if (args.length == 1) return new ArrayList<>(Arrays.asList("create", "give", "gui", "list", "remove", "unbreakable"));
        else if (args.length == 2) {
            List<String> list = new ArrayList<>();
            if (args[0].equals("create")) list.add("[name]");
            else if (args[0].equals("remove") || args[0].equals("give")) list.addAll(DataStore.getInstance().getKitNames());
            return list;
        }
        return Collections.emptyList();
    }
}
