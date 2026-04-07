package com.lostintransportation.services;

import com.lostintransportation.model.GameState;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Handles game save/load operations using Java object serialization.
 */
public class SaveGameService {
    private static final String SAVE_DIR_NAME = "saves";
    private static final String SAVE_EXTENSION = ".lit";
    private static final DateTimeFormatter FILE_TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final Path saveDir;

    public SaveGameService() {
        this(Paths.get("").toAbsolutePath().resolve(SAVE_DIR_NAME));
    }

    SaveGameService(Path saveDir) {
        this.saveDir = saveDir;
    }

    public Path save(GameState gameState) {
        try {
            Files.createDirectories(saveDir);
            String fileName = "LIT_" + LocalDateTime.now().format(FILE_TS_FORMAT) + SAVE_EXTENSION;
            Path savePath = saveDir.resolve(fileName);

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(savePath.toFile()))) {
                out.writeObject(gameState);
            }
            return savePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save game state", e);
        }
    }

    public Optional<GameState> loadLatest() {
        try {
            if (!Files.exists(saveDir)) {
                return Optional.empty();
            }

            try (Stream<Path> files = Files.list(saveDir)) {
                return files
                    .filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(SAVE_EXTENSION))
                    .max(Comparator.comparing(Path::getFileName))
                    .flatMap(this::load);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to list save files", e);
        }
    }

    public Optional<GameState> load(Path savePath) {
        if (savePath == null || !Files.exists(savePath)) {
            return Optional.empty();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(savePath.toFile()))) {
            Object obj = in.readObject();
            if (obj instanceof GameState gameState) {
                return Optional.of(gameState);
            }
            return Optional.empty();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load game state", e);
        }
    }

    public boolean hasAnySave() {
        try {
            if (!Files.exists(saveDir)) {
                return false;
            }
            try (Stream<Path> files = Files.list(saveDir)) {
                return files.anyMatch(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(SAVE_EXTENSION));
            }
        } catch (IOException e) {
            return false;
        }
    }
}
