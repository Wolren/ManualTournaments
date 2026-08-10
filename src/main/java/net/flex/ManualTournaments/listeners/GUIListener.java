package net.flex.ManualTournaments.listeners;

import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.factories.ArenaFactory;
import net.flex.ManualTournaments.factories.KitFactory;
import net.flex.ManualTournaments.factories.SettingsFactory;
import net.flex.ManualTournaments.guis.ArenaGUI;
import net.flex.ManualTournaments.guis.KitGUI;
import net.flex.ManualTournaments.guis.SettingsGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static net.flex.ManualTournaments.Main.getPlugin;
import static net.flex.ManualTournaments.utils.SharedComponents.send;

public class GUIListener implements Listener {
    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();
        if (!message.startsWith("*")) return;
        if (ArenaGUI.isOpenerActive.contains(player.getUniqueId()) && player.hasPermission("mt.arena")) {
            handleArenaGUI(player, message);
            event.setCancelled(true);
        } else if (KitGUI.isOpenerActive.contains(player.getUniqueId()) && player.hasPermission("mt.kit")) {
            handleKitGUI(player, message);
            event.setCancelled(true);
        } else if (SettingsGUI.isOpenerActive.contains(player.getUniqueId()) && player.hasPermission("mt.settings")) {
            handleSettingsGUI(player, message);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        ArenaGUI.isOpenerActive.remove(uuid);
        KitGUI.isOpenerActive.remove(uuid);
        SettingsGUI.isOpenerActive.remove(uuid);
    }

    private void handleArenaGUI(Player player, String message) {
        if (message.endsWith("cancel")) {
            ArenaGUI.isOpenerActive.remove(player.getUniqueId());
            send(player, "gui-arena-creation-cancelled");
        } else {
            String arenaName = message.replace("*", "");
            ArenaFactory.getCommand("CREATE").execute(player, arenaName, DataStore.getInstance().hasArena(arenaName));
            Bukkit.getScheduler().runTask(getPlugin(), () -> new ArenaGUI().arenaGUI(player));
        }
    }

    private void handleKitGUI(Player player, String message) {
        if (message.endsWith("cancel")) {
            KitGUI.isOpenerActive.remove(player.getUniqueId());
            send(player, "gui-kit-creation-cancelled");
        } else {
            String kitName = message.replace("*", "");
            KitFactory.getCommand("CREATE").execute(player, kitName, DataStore.getInstance().hasKit(kitName));
            Bukkit.getScheduler().runTask(getPlugin(), () -> KitGUI.kitGUI(player));
        }
    }

    private void handleSettingsGUI(Player player, String message) {
        if (message.endsWith("cancel")) {
            SettingsGUI.isOpenerActive.remove(player.getUniqueId());
            send(player, "gui-preset-creation-cancelled");
        } else {
            String presetName = message.replace("*", "");
            SettingsFactory.getCommand("CREATE").execute(player, presetName, presetName);
            Bukkit.getScheduler().runTask(getPlugin(), () -> SettingsGUI.settingsGUI(player));
        }
    }
}
