package com.lostintransportation.services;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameState;

import java.awt.FileDialog;
import java.awt.Frame;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Handles game save/load operations using Java object serialization.
 */
public class SaveGameService {
    private static final Path SAVE_DIR = Paths.get("").toAbsolutePath().resolve(GameSettings.SAVE_DIR_NAME);

    private SaveGameService() {
    }

    private static Path saveToPath(GameState gameState, Path savePath) {
        try {
            Path parent = savePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(savePath.toFile()))) {
                out.writeObject(gameState);
            }
            return savePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save game state", e);
        }
    }

    public static Optional<Path> save(GameState gameState) {
        Optional<Path> selectedPath = chooseSavePath();
        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(saveToPath(gameState, selectedPath.get()));
    }

    private static Optional<GameState> loadFromPath(Path savePath) {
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

    public static Optional<GameState> load() {
        Optional<Path> selectedFile = chooseLoadFile();
        if (selectedFile.isEmpty()) {
            return Optional.empty();
        }
        return loadFromPath(selectedFile.get());
    }

    private static Optional<Path> chooseSavePath() {
        String defaultFileName = "LIT_" + LocalDateTime.now().format(GameSettings.FILE_TS_FORMAT) + GameSettings.SAVE_EXTENSION;
        Frame frame = new Frame();
        try {
            FileDialog dialog = new FileDialog(frame, "Save Game", FileDialog.SAVE);
            dialog.setDirectory(SAVE_DIR.toString());
            dialog.setFile(defaultFileName);
            dialog.setVisible(true);

            String selectedDir = dialog.getDirectory();
            String selectedFile = dialog.getFile();
            if (selectedDir == null || selectedFile == null) {
                return Optional.empty();
            }

            if (!selectedFile.toLowerCase().endsWith(GameSettings.SAVE_EXTENSION)) {
                selectedFile += GameSettings.SAVE_EXTENSION;
            }

            return Optional.of(Paths.get(selectedDir, selectedFile));
        } finally {
            frame.dispose();
        }
    }

    private static Optional<Path> chooseLoadFile() {
        Frame frame = new Frame();
        try {
            FileDialog dialog = new FileDialog(frame, "Load Save File", FileDialog.LOAD);
            dialog.setDirectory(SAVE_DIR.toString());
            dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(GameSettings.SAVE_EXTENSION));
            dialog.setVisible(true);

            String selectedDir = dialog.getDirectory();
            String selectedFile = dialog.getFile();
            if (selectedDir == null || selectedFile == null) {
                return Optional.empty();
            }

            return Optional.of(Paths.get(selectedDir, selectedFile));
        } finally {
            frame.dispose();
        }
    }
}
