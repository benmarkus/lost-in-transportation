package com.lostintransportation.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Logger;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.controller.commands.BuildRoadCommand;
import com.lostintransportation.controller.commands.BuildStationCommand;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.utils.Raycaster;
import com.lostintransportation.view.audio.AudioDriver;
import com.lostintransportation.view.renderers.SceneRenderer;

public class GameScreen implements Screen {
    private final Runnable onClose;

    private GameUI gameUI;
    private GameCamera gameCamera;
    private SceneRenderer sceneRenderer;
    private AudioDriver audioDriver;
    private InputAdapter tilePickAdapter;

    private final Logger logger;
    private GameManager gameManager;

    private boolean gameOverShown;

    public GameScreen(Runnable onClose, Logger logger) {
        this.onClose = onClose;
        this.logger = logger;
    }

    @Override
    public void show() {
        gameManager = new GameManager(logger);
        gameManager.startNewGame(null, GameSettings.DUMMY_TILE_MAP);

        gameCamera = new GameCamera();
        sceneRenderer = new SceneRenderer();
        audioDriver = new AudioDriver(ViewSettings.MUSIC_TRACKLIST_PATHS);
        gameUI      = new GameUI(new Stage(new ScreenViewport()), onClose, gameManager, audioDriver);
        tilePickAdapter = new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button != Input.Buttons.LEFT) return false;
                if (gameUI.isUiHit(screenX, screenY)) return false;

                Tile picked = Raycaster.pickTile(screenX, screenY, gameCamera.getCamera(), gameManager.getGrid(), gameCamera.getGridOriginX(), gameCamera.getGridOriginY());
                if (picked != null) {
                    ToolType activeTool = gameManager.getActiveTool();
                    switch (activeTool) {
                        case ToolType.NONE          -> gameUI.setSelectedTile(picked);
                        case ToolType.BUILD_ROAD    -> gameManager.getPlayerController().addCommand(new BuildRoadCommand(picked, gameManager));
                        case ToolType.BUILD_STATION -> gameManager.getPlayerController().addCommand(new BuildStationCommand(picked, gameManager));
                        default -> logger.debug("Tool " + activeTool + " not implemented yet.");
                    }
                    return true;
                }
                return false;
            }
        };
        Gdx.input.setInputProcessor(new InputMultiplexer(gameUI.getStage(), gameCamera.getInputAdapter(), tilePickAdapter));
        gameCamera.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), gameManager.getGrid());

        audioDriver.playBackgroundMusicSequentially();
    }

    @Override
    public void render(float delta) {
        clearScreenWithBackgroundColor();

        sceneRenderer.renderGrid(
                gameManager.getGrid(),
                gameCamera.getGridOriginX(),
                gameCamera.getGridOriginY(),
                gameCamera.getCamera(),
                gameUI.getSelectedTile());

        if (gameManager.isGameOver() && !gameOverShown) {
            gameOverShown = true;
            gameUI.showGameOverDialog("The game cannot continue.", onClose);
        }

        gameUI.getStage().act(delta);
        gameUI.getStage().draw();
    }

    @Override
    public void resize(int width, int height) {
        gameUI.getStage().getViewport().update(width, height, true);
        gameCamera.resize(width, height, gameManager.getGrid());
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        if (audioDriver != null) {
            audioDriver.stop();
            audioDriver.dispose();
            audioDriver = null;
        }
        if (gameManager != null) gameManager.dispose();
    }

    @Override
    public void dispose() {
        gameUI.dispose();
        sceneRenderer.dispose();
        gameManager.dispose();
        if (gameUI != null) {
            gameUI.dispose();
            gameUI = null;
        }
        if (sceneRenderer != null) {
            sceneRenderer.dispose();
            sceneRenderer = null;
        }
        if (gameManager != null) {
            gameManager.dispose();
            gameManager = null;
        }
    }

    private void clearScreenWithBackgroundColor() {
        Gdx.gl.glClearColor(ViewSettings.BG_R, ViewSettings.BG_G, ViewSettings.BG_B, ViewSettings.BG_A);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }
}
