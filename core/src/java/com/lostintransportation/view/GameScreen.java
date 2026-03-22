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
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.utils.Raycaster;
import com.lostintransportation.view.audio.AudioDriver;
import com.lostintransportation.view.renderers.SceneRenderer;

/**
 * Main gameplay screen.
 * <p>
 * Owns camera, world renderer, HUD stage, input adapters and background audio
 * for the active game session.
 * </p>
 */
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

    /**
     * Creates a new gameplay screen.
     *
     * @param onClose callback used to leave gameplay
     * @param logger logger used for runtime messages
     */
    public GameScreen(Runnable onClose, Logger logger) {
        this.onClose = onClose;
        this.logger = logger;
    }

    /**
     * Initializes game state and wires rendering/input dependencies.
     */
    @Override
    public void show() {
        gameManager = new GameManager(logger);
        gameManager.startNewGame(null, GameSettings.DUMMY_TILE_MAP);

        gameCamera = new GameCamera();
        sceneRenderer = new SceneRenderer();
        gameUI = new GameUI(new Stage(new ScreenViewport()), onClose, gameManager);
        tilePickAdapter = new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button != Input.Buttons.LEFT || gameUI.isUiHit(screenX, screenY)) { 
                    gameManager.setActiveTool(ToolType.NONE);
                    return false;
                }

                Tile picked = Raycaster.pickTile(screenX, screenY, gameCamera.getCamera(), gameManager.getGrid(), gameCamera.getGridOriginX(), gameCamera.getGridOriginY());
                if (picked != null) {
                    ToolType activeTool = gameManager.getActiveTool();
                    switch (activeTool) {
                        case ToolType.NONE -> gameUI.setSelectedTile(picked);
                        case ToolType.BUILD_ROAD -> gameManager.getPlayerController().addCommand(new BuildRoadCommand(picked, gameManager));
                        default -> logger.debug("something broken :(");
                    }
                    return true;
                }
                return false;
            }
        };
        Gdx.input.setInputProcessor(new InputMultiplexer(gameUI.getStage(), gameCamera.getInputAdapter(), tilePickAdapter));
        gameCamera.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), gameManager.getGrid());

        audioDriver = new AudioDriver(ViewSettings.MUSIC_TRACKLIST_PATHS);
        audioDriver.playBackgroundMusicSequentially();
    }

    /**
     * Renders one gameplay frame.
     *
     * @param delta elapsed seconds since previous frame
     */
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

    /**
     * Handles viewport and camera resize.
     *
     * @param width new viewport width in pixels
     * @param height new viewport height in pixels
     */
    @Override
    public void resize(int width, int height) {
        gameUI.getStage().getViewport().update(width, height, true);
        gameCamera.resize(width, height, gameManager.getGrid());
    }

    /**
     * Called when the application is paused.
     */
    @Override
    public void pause() {
    }

    /**
     * Called when the application resumes after pause.
     */
    @Override
    public void resume() {
    }

    /**
     * Stops background services when screen becomes hidden.
     */
    @Override
    public void hide() {
        audioDriver.stop();
        audioDriver.dispose();
        gameManager.dispose();
    }

    /**
     * Releases all owned resources.
     */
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

    /**
     * Clears the backbuffer with configured background color.
     */
    private void clearScreenWithBackgroundColor() {
        Gdx.gl.glClearColor(ViewSettings.BG_R, ViewSettings.BG_G, ViewSettings.BG_B, ViewSettings.BG_A);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }
}
