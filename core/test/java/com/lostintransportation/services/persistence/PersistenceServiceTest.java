package com.lostintransportation.services.persistence;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ObjectOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceServiceTest {

    private static final int[][] MINIMAL_MAP = {{ 0 }};

    private static GameState newGameState(String playerName) {
        return new GameState(new Player(playerName), MINIMAL_MAP);
    }

    @Test
    void save_returns_path(@TempDir Path dir) {
        Path target = dir.resolve("test.litsave");
        Optional<Path> result = PersistenceService.save(newGameState("Alice"), target);
        assertTrue(result.isPresent());
        assertEquals(target, result.get());
        assertTrue(Files.exists(target));
    }

    @Test
    void save_null_state_returns_empty(@TempDir Path dir) {
        assertTrue(PersistenceService.save(null, dir.resolve("test.litsave")).isEmpty());
    }

    @Test
    void save_null_path_returns_empty() {
        assertTrue(PersistenceService.save(newGameState("Alice"), null).isEmpty());
    }

    @Test
    void load_roundtrip_preserves_player_name(@TempDir Path dir) {
        Path target = dir.resolve("test.litsave");
        PersistenceService.save(newGameState("Bob"), target);

        Optional<GameState> loaded = PersistenceService.load(target);
        assertTrue(loaded.isPresent());
        assertEquals("Bob", loaded.get().getPlayer().getName());
    }

    @Test
    void load_roundtrip_preserves_capital(@TempDir Path dir) {
        Path target = dir.resolve("test.litsave");
        GameState state = newGameState("Carol");
        state.getPlayer().charge(com.lostintransportation.model.types.MoneyAmount.of(1000));
        PersistenceService.save(state, target);

        Optional<GameState> loaded = PersistenceService.load(target);
        assertTrue(loaded.isPresent());
        assertEquals(com.lostintransportation.model.types.MoneyAmount.of(GameSettings.STARTING_CAPITAL - 1000), loaded.get().getPlayer().getCapital());
    }

    @Test
    void load_nonexistent_returns_empty(@TempDir Path dir) {
        assertTrue(PersistenceService.load(dir.resolve("missing.litsave")).isEmpty());
    }

    @Test
    void load_null_returns_empty() {
        assertTrue(PersistenceService.load(null).isEmpty());
    }

    @Test
    void load_returns_empty_for_incompatible_format_version(@TempDir Path dir) throws Exception {
        Path target = dir.resolve("old.litsave");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(target))) {
            out.writeLong(-1L); // wrong version
            out.writeUTF("Player");
            out.writeUTF("date");
            out.writeInt(0);
            out.writeInt(0);
            out.writeObject(newGameState("Player"));
        }
        assertTrue(PersistenceService.load(target).isEmpty());
    }

    @Test
    void load_returns_empty_for_corrupt_file(@TempDir Path dir) throws Exception {
        Path target = dir.resolve("corrupt.litsave");
        Files.writeString(target, "not a valid save file");
        assertTrue(PersistenceService.load(target).isEmpty());
    }

    @Test
    void listSaveMetadata_returns_correct_player_name(@TempDir Path dir) {
        PersistenceService.save(newGameState("Dave"), dir.resolve("a.litsave"));

        List<SaveMetadata> list = PersistenceService.listSaveMetadata(dir);
        assertEquals(1, list.size());
        assertEquals("Dave", list.get(0).playerName);
    }

    @Test
    void listSaveMetadata_marks_current_saves_compatible(@TempDir Path dir) {
        PersistenceService.save(newGameState("Eve"), dir.resolve("a.litsave"));

        SaveMetadata meta = PersistenceService.listSaveMetadata(dir).get(0);
        assertTrue(meta.compatible);
    }

    @Test
    void listSaveMetadata_marks_incompatible_version_as_not_compatible(@TempDir Path dir) throws Exception {
        Path target = dir.resolve("old.litsave");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(target))) {
            out.writeLong(-1L);
            out.writeUTF("Player");
            out.writeUTF("date");
            out.writeInt(0);
            out.writeInt(0);
            out.writeObject(newGameState("Player"));
        }

        SaveMetadata meta = PersistenceService.listSaveMetadata(dir).get(0);
        assertFalse(meta.compatible);
    }

    @Test
    void listSaveMetadata_shows_placeholder_for_corrupt_file(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("corrupt.litsave"), "garbage");

        List<SaveMetadata> list = PersistenceService.listSaveMetadata(dir);
        assertEquals(1, list.size());
        assertFalse(list.get(0).compatible);
    }

    @Test
    void listSaveMetadata_returns_newest_first(@TempDir Path dir) throws Exception {
        Path a = dir.resolve("a.litsave");
        Path b = dir.resolve("b.litsave");
        PersistenceService.save(newGameState("First"), a);
        Thread.sleep(50);
        PersistenceService.save(newGameState("Second"), b);

        List<SaveMetadata> list = PersistenceService.listSaveMetadata(dir);
        assertEquals("Second", list.get(0).playerName);
        assertEquals("First",  list.get(1).playerName);
    }

    @Test
    void listSaveMetadata_ignores_non_lit_files(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("notes.txt"), "hello");
        PersistenceService.save(newGameState("Frank"), dir.resolve("save.litsave"));

        assertEquals(1, PersistenceService.listSaveMetadata(dir).size());
    }

    @Test
    void listSaveMetadata_empty_dir_returns_empty_list(@TempDir Path dir) {
        assertTrue(PersistenceService.listSaveMetadata(dir).isEmpty());
    }

    @Test
    void readMeta_missing_empty(@TempDir Path dir) {
        Optional<SaveMetadata> meta = invokeReadMetadata(dir.resolve("missing.litsave"));
        assertTrue(meta.isEmpty());
    }

    @Test
    void lastModified_missing_minValue(@TempDir Path dir) {
        long value = invokeSaveLastModified(dir.resolve("missing.litsave"));
        assertEquals(Long.MIN_VALUE, value);
    }

    @Test
    void ctor_throws() throws Exception {
        Constructor<PersistenceService> ctor = PersistenceService.class.getDeclaredConstructor();
        ctor.setAccessible(true);

        Exception ex = assertThrows(Exception.class, ctor::newInstance);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalStateException);
    }

    private static Optional<SaveMetadata> invokeReadMetadata(Path savePath) {
        try {
            Method method = PersistenceService.class.getDeclaredMethod("readMetadata", Path.class);
            method.setAccessible(true);
            @SuppressWarnings("unchecked")
            Optional<SaveMetadata> result = (Optional<SaveMetadata>) method.invoke(null, savePath);
            return result;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke readMetadata", e);
        }
    }

    private static long invokeSaveLastModified(Path savePath) {
        try {
            Method method = PersistenceService.class.getDeclaredMethod("saveLastModified", Path.class);
            method.setAccessible(true);
            return (long) method.invoke(null, savePath);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke saveLastModified", e);
        }
    }
}
