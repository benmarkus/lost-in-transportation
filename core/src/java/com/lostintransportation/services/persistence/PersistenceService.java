package com.lostintransportation.services.persistence;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameState;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Handles game state persistence (save/load) without desktop UI dependencies.
 * <p>
 * Save file format (written sequentially into one {@link ObjectOutputStream}):
 * <ol>
 *   <li>Metadata header — five raw primitives written with
 *       {@code writeLong}/{@code writeUTF}/{@code writeInt}. No class name is
 *       embedded, so renaming or moving {@link SaveMetadata} never invalidates
 *       existing saves.</li>
 *   <li>{@link GameState} — written with {@code writeObject}.  The composite
 *       graph fingerprint stored in {@link GameSettings#SAVE_FORMAT_VERSION} covers every
 *       {@link java.io.Serializable} class reachable from {@link GameState},
 *       not just {@link GameState} itself.  Any structural change to any
 *       participating class changes the fingerprint, so older saves are
 *       rejected before deserialization is attempted.</li>
 * </ol>
 */
public final class PersistenceService
{
    /**
     * Saves the given state to a timestamped file under the configured save directory.
     */
    public static Optional<Path> save(GameState gameState) {
        if (gameState == null) {
            return Optional.empty();
        }
        String fileName = "LIT_" + LocalDateTime.now().format(GameSettings.FILE_TS_FORMAT) + AssetPaths.SAVE_EXTENSION;
        return save(gameState, AssetPaths.SAVE_DIR.resolve(fileName));
    }

    /**
     * Saves the given state to the provided path.
     */
    public static Optional<Path> save(GameState gameState, Path savePath) {
        if (gameState == null || savePath == null) {
            return Optional.empty();
        }
        try {
            Path parent = savePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(savePath))) {
                out.writeLong(GameSettings.SAVE_FORMAT_VERSION);
                out.writeUTF(gameState.getPlayer().getName());
                out.writeUTF(gameState.getCurrentDateInfo());
                out.writeLong(gameState.getPlayer().getCapital().toLong());
                out.writeInt(gameState.getPlayer().getAssets().size());
                out.writeObject(gameState);
            }
            return Optional.of(savePath);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * Returns all save files in {@link AssetPaths#SAVE_DIR} sorted by modification time, newest first.
     */
    public static List<Path> listSaves() {
        return listSaves(AssetPaths.SAVE_DIR);
    }

    /**
     * Returns all save files in the given directory sorted by modification time, newest first.
     */
    public static List<Path> listSaves(Path saveDir) {
        if (!Files.isDirectory(saveDir)) {
            return List.of();
        }
        try (Stream<Path> saves = Files.list(saveDir)) {
            return saves
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase().endsWith(AssetPaths.SAVE_EXTENSION))
                .sorted(Comparator.comparingLong(PersistenceService::saveLastModified).reversed())
                .collect(Collectors.toList());
        } catch (IOException e) {
            return List.of();
        }
    }

    /**
     * Returns metadata for all save files in {@link AssetPaths#SAVE_DIR}, newest first.
     * Only the primitive header fields are read — {@link GameState} is never deserialized.
     */
    public static List<SaveMetadata> listSaveMetadata() {
        return listSaveMetadata(AssetPaths.SAVE_DIR);
    }

    /**
     * Returns metadata for all save files in the given directory, newest first.
     * Only the primitive header fields are read — {@link GameState} is never deserialized.
     */
    public static List<SaveMetadata> listSaveMetadata(Path saveDir) {
        List<SaveMetadata> result = new ArrayList<>();
        for (Path path : listSaves(saveDir)) {
            readMetadata(path).ifPresent(result::add);
        }
        return result;
    }

    /**
     * Loads a game state from the given path if possible.
     */
    public static Optional<GameState> load(Path savePath) {
        if (savePath == null || !Files.exists(savePath)) {
            return Optional.empty();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(savePath))) {
            long formatVersion = in.readLong();
            if (formatVersion != GameSettings.SAVE_FORMAT_VERSION) {
                return Optional.empty();
            }
            in.readUTF();  // playerName
            in.readUTF();  // inGameDate
            in.readLong(); // capital
            in.readInt();  // assetCount
            return Optional.of((GameState) in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            return Optional.empty();
        }
    }

    /**
     * Loads the most recently modified valid save file.
     */
    public static Optional<GameState> loadLatest() {
        return listSaves().stream().findFirst().flatMap(PersistenceService::load);
    }

    private static Optional<SaveMetadata> readMetadata(Path savePath) {
        if (!Files.exists(savePath)) {
            return Optional.empty();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(savePath))) {
            long   formatVersion = in.readLong();
            String playerName    = in.readUTF();
            String inGameDate    = in.readUTF();
            long   capital       = in.readLong();
            int    assetCount    = in.readInt();

            SaveMetadata meta = new SaveMetadata(formatVersion, playerName, inGameDate, capital, assetCount);
            meta.path       = savePath;
        meta.compatible = (formatVersion == GameSettings.SAVE_FORMAT_VERSION);
            return Optional.of(meta);
        } catch (IOException e) {
            SaveMetadata placeholder = new SaveMetadata(-1, "?", "?", 0, 0);
            placeholder.path       = savePath;
            placeholder.compatible = false;
            return Optional.of(placeholder);
        }
    }

    private static long saveLastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return Long.MIN_VALUE;
        }
    }

    private PersistenceService() { throw new IllegalStateException(); }
}
