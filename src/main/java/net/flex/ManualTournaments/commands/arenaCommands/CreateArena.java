package net.flex.ManualTournaments.commands.arenaCommands;

import lombok.SneakyThrows;
import net.flex.ManualTournaments.Main;
import net.flex.ManualTournaments.utils.DataStore;
import net.flex.ManualTournaments.interfaces.ArenaCommand;
import org.bukkit.entity.Player;

import java.util.Objects;

import static net.flex.ManualTournaments.Main.*;
import static net.flex.ManualTournaments.utils.SharedComponents.*;

public final class CreateArena implements ArenaCommand {
    @SneakyThrows
    @Override
    public void execute(Player player, String arenaName, boolean arenaExists) {
        if (!arenaExists) {
            if (Objects.requireNonNull(config.getString("current-arena")).isEmpty())  {
                config.set("current-arena", arenaName);
                getPlugin().saveConfig();
                config = getPlugin().getConfig();
            }
            getArenaConfig().set("Arenas." + arenaName, "");
            getArenaConfig().save(getArenaConfigFile());
            DataStore.getInstance().addArena(arenaName);
            send(player, "arena-create");
        } else sendNotExists(player);
    }
}