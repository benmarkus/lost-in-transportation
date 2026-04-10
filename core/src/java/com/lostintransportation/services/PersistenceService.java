package com.lostintransportation.services;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameState;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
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
 */
public final class PersistenceService {
    private PersistenceService() {
        throw new IllegalStateException();
    }

    /**
     * Saves the given state to a timestamped file under the configured save directory.
     */
    public static Optional<Path> save(GameState gameState) {
        if (gameState == null) {
            return Optional.empty();
        }
        String fileName = "LIT_" + LocalDateTime.now().format(GameSettings.FILE_TS_FORMAT) + AssetPaths.SAVE_EXTENSION;
        Path savePath = AssetPaths.SAVE_DIR.resolve(fileName);
        return save(gameState, savePath);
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
                out.writeObject(new SaveFileEnvelope(GameSettings.SAVE_FORMAT_VERSION, gameState));
            }
            return Optional.of(savePath);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * Returns all save files sorted by modification time, newest first.
     */
    public static List<Path> listSaves() {
        if (!Files.isDirectory(AssetPaths.SAVE_DIR)) {
            return List.of();
        }
        try (Stream<Path> saves = Files.list(AssetPaths.SAVE_DIR)) {
            return saves
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase().endsWith(AssetPaths.SAVE_EXTENSION))
                .sorted(Comparator.comparingLong(PersistenceService::safeLastModified).reversed())
                .collect(Collectors.toList());
        } catch (IOException e) {
            return List.of();
        }
    }

    /**
     * Returns metadata for all valid save files, sorted newest first.
     */
    public static List<SaveMetadata> listSaveMetadata() {
        List<SaveMetadata> result = new ArrayList<>();
        for (Path path : listSaves()) {
            load(path).ifPresent(state -> result.add(new SaveMetadata(
                path,
                state.getPlayer().getName(),
                state.getCurrentDateInfo(),
                state.getPlayer().getCapital(),
                state.getPlayer().getAssets().size()
            )));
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
            Object obj = in.readObject();
            if (obj instanceof SaveFileEnvelope envelope) {
                if (envelope.formatVersion != GameSettings.SAVE_FORMAT_VERSION || envelope.gameState == null) {
                    return Optional.empty();
                }
                return Optional.of(envelope.gameState);
            }
            // Backward compatibility for older raw GameState saves.
            if (obj instanceof GameState gameState) {
                return Optional.of(gameState);
            }
            return Optional.empty();
        } catch (IOException | ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    /**
     * Loads the most recently modified valid save file from the save directory.
     */
    public static Optional<GameState> loadLatest() {
        if (!Files.isDirectory(AssetPaths.SAVE_DIR)) {
            return Optional.empty();
        }

        try (Stream<Path> saves = Files.list(AssetPaths.SAVE_DIR)) {
            Optional<Path> latest = saves
                .filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().toLowerCase().endsWith(AssetPaths.SAVE_EXTENSION))
                .sorted(Comparator.comparingLong(PersistenceService::safeLastModified).reversed())
                .findFirst();

            if (latest.isEmpty()) {
                return Optional.empty();
            }
            return load(latest.get());
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static long safeLastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return Long.MIN_VALUE;
        }
    }

    private static final class SaveFileEnvelope implements Serializable {
        private static final long serialVersionUID = 1L;

        private final long formatVersion;
        private final GameState gameState;

        private SaveFileEnvelope(long formatVersion, GameState gameState) {
            this.formatVersion = formatVersion;
            this.gameState = gameState;
        }
    }
}
