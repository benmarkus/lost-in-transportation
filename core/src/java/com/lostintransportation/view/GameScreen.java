package com.lostintransportation.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Logger;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.services.MapLoaderService;
import com.lostintransportation.gateway.CommandGateway;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.gateway.GameQueryService;
import com.lostintransportation.services.GameTickScheduler;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.services.persistence.PersistenceService;
import com.lostintransportation.utils.TilePickInputAdapter;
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
    private final Runnable onSave;

    private GameUI gameUI;
    private GameCamera gameCamera;
    private SceneRenderer sceneRenderer;
    private AudioDriver audioDriver;
    private InputAdapter tilePickAdapter;

    private final Logger logger;
    private final Runnable startGame;
    private GameManager gameManager;
    private CommandInterfaceProvider commandGateway;
    private QueryInterfaceProvider queryService;

    private boolean gameOverShown;
    private GameTickScheduler gameTickScheduler;
    private GameSpeed currentSpeed = GameSpeed.NORMAL;

    /**
     * Creates a new gameplay screen that starts a fresh game.
     *
     * @param onClose callback used to leave gameplay
     * @param logger logger used for runtime messages
     */
    public GameScreen(Runnable onClose, Logger logger) {
        this.onClose = onClose;
        this.logger = logger;
        this.startGame = () -> gameManager.startNewGame(MapLoaderService.toTileMap(AssetPaths.DEFAULT_MAP));
        this.onSave = this::saveCurrentGame;
    }

    /**
     * Creates a new gameplay screen that resumes from a saved state.
     *
     * @param onClose callback used to leave gameplay
     * @param logger logger used for runtime messages
     * @param state previously saved game state to restore
     */
    public GameScreen(Runnable onClose, Logger logger, GameState state) {
        this.onClose = onClose;
        this.logger = logger;
        this.startGame = () -> gameManager.startFromLoadedGame(state);
        this.onSave = this::saveCurrentGame;
    }

    /**
     * Initializes game state and wires rendering/input dependencies.
     */
    @Override
    public void show() {
        gameManager = new GameManager(logger);
        startGame.run();

        gameTickScheduler = new GameTickScheduler(gameManager);
        gameTickScheduler.updateScheduling(currentSpeed);

        commandGateway = new CommandGateway(
                gameManager.getPlayerController(),
                gameManager.getGridController(),
                gameManager.getGameState().getGrid(),
                gameManager.getGameState().getPlayer(),
                speed -> { currentSpeed = speed; gameTickScheduler.updateScheduling(speed); });
        queryService   = new GameQueryService(
                gameManager.getPlayerController(),
                gameManager.getGridController(),
                gameManager.getGameState(),
                () -> currentSpeed);

        gameCamera      = new GameCamera();
        sceneRenderer   = new SceneRenderer();
        audioDriver     = new AudioDriver(GameSettings.getMusicTracklistPaths());
        gameUI          = new GameUI(new Stage(new ScreenViewport()), onClose, onSave, queryService, commandGateway, gameCamera, audioDriver);
        tilePickAdapter = new TilePickInputAdapter(queryService, commandGateway, gameUI, gameCamera);
        Gdx.input.setInputProcessor(new InputMultiplexer(gameUI.getStage(), gameCamera.getInputAdapter(), tilePickAdapter));

        gameCamera.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), queryService.getGrid());

        audioDriver.playBackgroundMusicRandomly();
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
                queryService.getGrid(),
                gameCamera.getGridOriginX(),
                gameCamera.getGridOriginY(),
                gameCamera.getCamera(),
                buildHighlightedTiles(gameUI.getSelectedTile()),
                queryService.getVehicles());

        if (queryService.isGameOver() && !gameOverShown) {
            gameOverShown = true;
            gameUI.showGameOverDialog("The game cannot continue.", onClose);
        }

        gameUI.getStage().act(delta);
        gameUI.getStage().draw();
    }

    private Set<Tile> buildHighlightedTiles(Tile selected) {
        if (selected == null) return Collections.emptySet();
        if (selected.getStructure() instanceof EconomySite e) {
            return new HashSet<>(queryService.getSiteTiles(e));
        }
        return Collections.singleton(selected);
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
        gameCamera.resize(width, height, queryService.getGrid());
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
        if (gameTickScheduler != null) {
            gameTickScheduler.shutdown();
            gameTickScheduler = null;
        }
        if (audioDriver != null) {
            audioDriver.stop();
            audioDriver.dispose();
            audioDriver = null;
        }
        if (gameManager != null) gameManager.dispose();
    }

    /**
     * Releases all owned resources.
     */
    @Override
    public void dispose() {
        if (gameUI != null) {
            gameUI.dispose();
            gameUI = null;
        }
        if (sceneRenderer != null) {
            sceneRenderer.dispose();
            sceneRenderer = null;
        }
        if (gameTickScheduler != null) {
            gameTickScheduler.shutdown();
            gameTickScheduler = null;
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
        Gdx.gl.glClearColor(ViewSettings.BG_COLOR.r, ViewSettings.BG_COLOR.g, ViewSettings.BG_COLOR.b, ViewSettings.BG_COLOR.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void saveCurrentGame() {
        if (gameManager == null || gameManager.getGameState() == null) {
            return;
        }
        PersistenceService.save(gameManager.getGameState());
    }
}
