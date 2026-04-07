package com.lostintransportation.services;

import com.lostintransportation.config.AssetPaths;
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
    /**
     * Serializes and saves the provided game state to the specified file path.
     * Parent directories are created automatically when needed.
     *
     * @param gameState state to persist
     * @param savePath absolute or relative target file path
     * @return the final path where the state was written
     */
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

    /**
     * Opens a native save dialog, lets the user choose a file location,
     * then writes the current game state into the selected .lit file.
     *
     * @param gameState state to save
     * @return optional of written save path, empty when user cancels
     */
    public static Optional<Path> save(GameState gameState) {
        Optional<Path> selectedPath = chooseSavePath();
        if (selectedPath.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(saveToPath(gameState, selectedPath.get()));
    }

    /**
     * Reads and deserializes a game state from the given file path.
     *
     * @param savePath path of the save file
     * @return optional game state when file exists and can be deserialized
     */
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

    /**
     * Opens a native load dialog and loads the selected .lit save file.
     *
     * @return optional loaded state, empty when user cancels or file is invalid
     */
    public static Optional<GameState> load() {
        Optional<Path> selectedFile = chooseLoadFile();
        if (selectedFile.isEmpty()) {
            return Optional.empty();
        }
        return loadFromPath(selectedFile.get());
    }

    /**
     * Opens a native file-save dialog with a default LIT timestamped filename.
     *
     * @return optional selected target file path, empty when user cancels
     */
    private static Optional<Path> chooseSavePath() {
        String defaultFileName = "LIT_" + LocalDateTime.now().format(GameSettings.FILE_TS_FORMAT) + AssetPaths.SAVE_EXTENSION;
        Frame frame = new Frame();
        try {
            FileDialog dialog = new FileDialog(frame, "Save Game", FileDialog.SAVE);
            dialog.setDirectory(AssetPaths.SAVE_DIR.toString());
            dialog.setFile(defaultFileName);
            dialog.setVisible(true);

            String selectedDir = dialog.getDirectory();
            String selectedFile = dialog.getFile();
            if (selectedDir == null || selectedFile == null) {
                return Optional.empty();
            }

            if (!selectedFile.toLowerCase().endsWith(AssetPaths.SAVE_EXTENSION)) {
                selectedFile += AssetPaths.SAVE_EXTENSION;
            }

            return Optional.of(Paths.get(selectedDir, selectedFile));
        } finally {
            frame.dispose();
        }
    }

    /**
     * Opens a native file-open dialog filtered to .lit save files.
     *
     * @return optional selected save path, empty when user cancels
     */
    private static Optional<Path> chooseLoadFile() {
        Frame frame = new Frame();
        try {
            FileDialog dialog = new FileDialog(frame, "Load Save File", FileDialog.LOAD);
            dialog.setDirectory(AssetPaths.SAVE_DIR.toString());
            dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(AssetPaths.SAVE_EXTENSION));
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
