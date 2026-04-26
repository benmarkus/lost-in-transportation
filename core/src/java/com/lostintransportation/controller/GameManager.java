package com.lostintransportation.controller;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.model.vehicles.statemachine.VehicleState;
import com.lostintransportation.services.GameTickScheduler;

/**
 * Coordinates high-level game flow.
 * Owns the runtime controllers and advances game state on each tick.
 *
 * <p>The command gateway and query interface are composed externally and hold
 * references to the controllers exposed here — {@link GameManager} does not
 * depend on either of them.</p>
 */
public class GameManager
{
    private final Logger logger;
    private GameSpeed gameSpeed;
    private final GameTickScheduler gameTickScheduler = new GameTickScheduler(this);

    private GameState gameState;

    private PlayerController  playerController;
    private GridController    gridController;
    private VehicleController vehicleController;

    private final Player player;

    /**
     * Creates a game manager in paused state.
     *
     * @param logger logger instance used for runtime messages
     */
    public GameManager(Logger logger) {
        this.logger    = logger;
        this.gameSpeed = GameSpeed.PAUSED;
        this.player    = new Player("CICA");
        this.playerController = new PlayerController(this.player);
    }

    /**
     * Initializes a new game session with the provided tile map.
     *
     * @param tileMap source tile map used to build the grid
     */
    public void startNewGame(int[][] tileMap) {
        logger.info("New game starting!");
        this.playerController  = new PlayerController(player);
        this.gameState         = new GameState(player, tileMap);
        this.gridController    = new GridController();
        this.vehicleController = new VehicleController(this.gameState.getGrid());
        this.gameSpeed         = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
    }

    /**
     * Initializes the session from an already persisted game state.
     *
     * @param loadedState persisted state to continue from
     */
    public void startFromLoadedGame(GameState loadedState) {
        Objects.requireNonNull(loadedState);
        this.gameState         = loadedState;
        this.playerController  = new PlayerController(loadedState.getPlayer());
        this.gridController    = new GridController();
        this.vehicleController = new VehicleController(loadedState.getGrid());
        this.gameSpeed         = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
    }

    /**
     * Advances the game by one tick.
     *
     * @return true if the tick was processed, false if game is over or not initialized
     */
    public boolean tick() {
        if (gameState == null || gameState.isGameOver()) return false;

        this.gameState.incrementTick();

        for (EconomySite site : this.gameState.getEconomySites()) {
            site.updateProductionState();
            if (isFirstTickOfTheDay()) {
                site.consumeGoods();
                site.produceGoods();
            }
        }

        Grid grid = this.gameState.getGrid();
        for (Spreadable spreadable : this.gameState.getSpreadables()) {
            spreadable.grow();

            if (!spreadable.reachedSpreadThreshold()) {
                continue;
            }

            List<Tile> candidates = this.gridController.getBarrenNeighbors(grid, grid.getTileForSpreadable(spreadable));
            boolean hasEligibleNeighbour = !candidates.isEmpty();
            boolean wantsToSpread = ThreadLocalRandom.current().nextDouble() < spreadable.spreadChance();

            if (hasEligibleNeighbour && wantsToSpread) {
                Tile target = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
                this.gridController.spread(target, spreadable);
            }
        }

        playerController.awardTickIncome();
        playerController.chargeTickMaintenance();
        playerController.updateDebtStatus();

        for (Vehicle vehicle : playerController.getVehicles()) {
            VehicleState next = vehicle.getState().advance(vehicle, vehicleController);
            vehicle.setState(next);
        }

        int currentTick = this.gameState.getTickCount();
        logger.info(String.format("GameTick happened, current tick count: %d", currentTick));
        return true;
    }

    private boolean isFirstTickOfTheDay() {
        return this.gameState.getTickCount() % (GameSettings.TICKS_PER_MONTH / 30) == 0;
    }

    /**
     * Changes the simulation speed and reschedules the tick timer.
     * Called by the {@code SetGameSpeedCommand} handler.
     *
     * @param speed new game speed
     */
    public void changeGameSpeed(GameSpeed speed) {
        this.gameSpeed = speed;
        this.gameTickScheduler.updateScheduling();
    }

    /**
     * Returns current simulation speed. Also read by {@link GameTickScheduler}.
     *
     * @return current game speed
     */
    public GameSpeed getGameSpeed() {
        return this.gameSpeed;
    }

    /**
     * Returns the player controller. Used by the composition root to wire
     * the command gateway and query service.
     *
     * @return player controller
     */
    public PlayerController getPlayerController() {
        return playerController;
    }

    /**
     * Returns the grid controller. Used by the composition root to wire
     * the command gateway and query service.
     *
     * @return grid controller
     */
    public GridController getGridController() {
        return gridController;
    }

    /**
     * Returns the active game state. Used for persistence and by the query service.
     *
     * @return current game state, or null before a game is started
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Collects any dependencies that would prevent the app from gracefully
     * closing the game. The naming of this method is closely related to
     * the libGDX convention of dispose() methods.
     */
    public void dispose() {
        logger.info("Shutting down current game.");
        gameTickScheduler.shutdown();
    }
}
