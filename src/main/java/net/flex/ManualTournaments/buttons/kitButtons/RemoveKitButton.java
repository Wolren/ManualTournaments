package net.flex.ManualTournaments.buttons.kitButtons;

import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.buttons.Button;
import net.flex.ManualTournaments.buttons.ButtonBuilder;
import net.flex.ManualTournaments.factories.KitFactory;
import net.flex.ManualTournaments.utils.gui.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import static net.flex.ManualTournaments.guis.KitGUI.kitGUI;
import static net.flex.ManualTournaments.utils.SharedComponents.config;

public class RemoveKitButton extends ButtonBuilder {
    public RemoveKitButton(Player sender, String arenaName) {
        super(sender, arenaName);
    }

    @Override
    protected Button configureButton(Player sender, String name) {
        return new Button(new ItemBuilder(Material.REDSTONE_BLOCK)
                .name(config.getString("gui-kit-settings-remove-name"))
                .lore(config.getString("gui-kit-settings-remove-lore"))
                .build()).withListener(event -> {
            if (event.isLeftClick()) {
                sender.closeInventory();
                KitFactory.getCommand("REMOVE").execute(sender, name, DataStore.getInstance().hasKit(name));
                kitGUI(sender);
            }
        });
    }
}
