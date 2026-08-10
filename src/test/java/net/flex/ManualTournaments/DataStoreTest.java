package net.flex.ManualTournaments;

import net.flex.ManualTournaments.utils.DataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import static org.junit.jupiter.api.Assertions.*;

class DataStoreTest {

    private ServerMock server;
    private Main plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(Main.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void seedsFromConfigAtEnable() {
        DataStore store = DataStore.getInstance();
        // Seeded from kits.yml/arenas.yml/presets.yml shipped with the plugin
        assertNotNull(store.getKitNames());
        assertNotNull(store.getArenaNames());
        assertNotNull(store.getPresetNames());
    }

    @Test
    void addAndRemoveStayConsistent() {
        DataStore store = DataStore.getInstance();
        String testArena = "unit-test-arena";
        assertFalse(store.hasArena(testArena));
        store.addArena(testArena);
        assertTrue(store.hasArena(testArena));
        store.removeArena(testArena);
        assertFalse(store.hasArena(testArena));
    }

    @Test
    void reloadReseedsFromDisk() {
        DataStore store = DataStore.getInstance();
        String testKit = "unit-test-kit";
        store.addKit(testKit);
        assertTrue(store.hasKit(testKit));
        // Reload re-seeds from disk; the in-memory-only kit disappears
        store.reload();
        assertFalse(store.hasKit(testKit));
    }
}
