package com.lostintransportation.controller;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameState;
import com.lostintransportation.controller.interfaces.TickController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.model.vehicles.statemachine.VehicleState;

/**
 * Coordinates high-level game flow.
 * Owns the runtime controllers and advances game state on each tick.
 *
 * <p>The command gateway and query interface are composed externally and hold
 * references to the controllers exposed here — {@link GameManager} does not
 * depend on either of them.</p>
 */
public class GameManager implements TickController
{
    private final Logger logger;

    private GameState gameState;

    private PlayerController  playerController;
    private GridController    gridController;
    private VehicleController vehicleController;

    /**
     * Creates a game manager in paused state.
     *
     * @param logger logger instance used for runtime messages
     */
    public GameManager(Logger logger) {
        this.logger = logger;
        this.playerController = new PlayerController();
    }

    /**
     * Initializes a new game session with the provided tile map.
     *
     * @param tileMap source tile map used to build the grid
     */
    public void startNewGame(String playerName, int[][] tileMap) {
        logger.info("New game starting!");
        this.playerController  = new PlayerController();
        this.gameState         = new GameState(new Player(playerName), tileMap);
        this.gridController    = new GridController();
        this.vehicleController = new VehicleController(this.gameState.getGrid());
    }

    /**
     * Initializes the session from an already persisted game state.
     *
     * @param loadedState persisted state to continue from
     */
    public void startFromLoadedGame(GameState loadedState) {
        Objects.requireNonNull(loadedState);
        this.gameState         = loadedState;
        this.playerController  = new PlayerController();
        this.gridController    = new GridController();
        this.vehicleController = new VehicleController(loadedState.getGrid());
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

        if (gameState.getTickCount() % 8 == 0) {
            playerController.chargeTickMaintenance(gameState.getPlayer());
        }
        playerController.updateDebtStatus(gameState.getPlayer());

        for (Vehicle vehicle : playerController.getVehicles(gameState.getPlayer())) {
            VehicleState next = vehicle.getState().advance(vehicle, vehicleController);
            vehicle.setState(next);
        }

        for (Station station : gameState.getGrid().getStations()) {
            MoneyAmount payout = station.awardPayout();
            if (!payout.isZero()) {
                gameState.getPlayer().award(payout);
            }
        }

        int currentTick = this.gameState.getTickCount();
        logger.info(String.format("GameTick happened, current tick count: %d", currentTick));
        return true;
    }

    /**
     * Collects any dependencies that would prevent the app from gracefully
     * closing the game. The naming of this method is closely related to
     * the libGDX convention of dispose() methods.
    */
   public void dispose() {
       logger.info("Shutting down current game.");
    }

    private boolean isFirstTickOfTheDay() {
        return this.gameState.getTickCount() % (GameSettings.TICKS_PER_MONTH / 30) == 0;
    }

    public PlayerController getPlayerController() { return playerController; }
    public GridController getGridController() { return gridController; }
    public GameState getGameState() { return gameState; }

}
