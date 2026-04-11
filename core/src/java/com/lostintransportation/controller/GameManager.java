package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.controller.commands.BuyBusCommand;
import com.lostintransportation.controller.commands.BuyTruckCommand;
import com.lostintransportation.controller.commands.AssignVehicleRouteCommand;
import com.lostintransportation.controller.commands.UpgradeVehicleCommand;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.services.GameTickScheduler;

/**
 * Coordinates high-level game flow.
 * Owns runtime controllers and advances game state based on ticks.
 */
public class GameManager
{
    private GameSpeed gameSpeed;
    private GameTickScheduler gameTickScheduler = new GameTickScheduler(this);
    private PlayerController playerController;
    private GameState gameState;
    private GridController gridController;
    private Logger logger;

    /**
     * Creates a game manager in paused state.
     *
     * @param logger logger instance used for runtime messages
     */
    public GameManager(Logger logger) {
        this.logger    = logger;
        this.gameSpeed = GameSpeed.PAUSED;
        Player player = new Player("CICA");
        this.playerController = new PlayerController(player);
    }

    /**
     * Initializes a new game session with the provided player and map.
     *
     * @param player player for the session
     * @param tileMap source tile map used to build the grid
     */
    public void startNewGame(Player player, int[][] tileMap) {
        logger.info("New game starting!");
        Player actualPlayer = player != null ? player : new Player("CICA");
        this.playerController = new PlayerController(actualPlayer);
        this.gameState = new GameState(actualPlayer, tileMap);
        this.gridController = new GridController(this.gameState.getGrid());
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
        addInitialRoads();
    }

    /**
     * Initializes the session from an already persisted game state.
     *
     * @param loadedState persisted state to continue from
     */
    public void startFromLoadedGame(GameState loadedState) {
        Objects.requireNonNull(loadedState);

        this.gameState = loadedState;
        this.playerController = new PlayerController(loadedState.getPlayer());
        this.gridController = new GridController(loadedState.getGrid());
        this.gameSpeed = GameSpeed.NORMAL;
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
        this.gameState.getEconomySites().forEach(site -> site.tick());
        this.gridController.tickSpreadable();

        playerController.tick();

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
        shutdownGame();
    }

    /**
     * Gets current simulation speed.
     *
     * @return current game speed
     */
    public GameSpeed getGameSpeed() {
        return this.gameSpeed;
    }

    /**
     * Updates simulation speed and reschedules tick execution.
     *
     * @param speed new game speed
     */
    public void setGameSpeed(GameSpeed speed) {
        this.gameSpeed = speed;
        this.gameTickScheduler.updateScheduling();
    }

    /**
     * Indicates whether the active game has ended.
     *
     * @return true if game over, false otherwise
     */
    public boolean isGameOver() {
        return gameState != null && gameState.isGameOver();
    }

    /**
     * Returns the active grid.
     *
     * @return grid or null when no game is active
     */
    public Grid getGrid() {
        return gameState != null ? gameState.getGrid() : null;
    }

    /**
     * Returns all economy-site tiles sharing the given site name.
     *
     * @param id site name to match
     * @return list of matching site tiles
     */
    public List<Tile> getSitesByName(String id) {
        List<Tile> sites = new ArrayList<>();
        for (Tile site : gridController.getAllEconomySite()) {
            String name = ((EconomySite)(site.getStructure())).getName();
            if (id.toString().equals(name.toString())) {
                sites.add(site);
            }
        }
        return sites;
    }

    /**
     * Places a road if grid rules and player budget both allow it.
     *
     * @param tile target tile
     * @return Success, or Failure with a specific reason
     */
    public CommandResult placeRoad(Tile tile) {
        if (gridController == null || playerController == null || tile == null) {
            return new CommandResult.Failure("Cannot place road here");
        }

        boolean wasForestTile = tile.getStructure() instanceof Forest;
        Road newRoad = new Road();
        int roadCost = wasForestTile
            ? newRoad.getPurchasePrice() * GameSettings.FOREST_ROAD_COST_MULTIPLIER
            : newRoad.getPurchasePrice();
        int forestExtraCost = roadCost - newRoad.getPurchasePrice();

        if (!playerController.canAfford(roadCost)) {
            return new CommandResult.Failure("Not enough capital to build a road");
        }

        CommandResult placed = gridController.addRoad(tile, newRoad);
        if (placed instanceof CommandResult.Failure) return placed;

        playerController.purchase(newRoad);
        if (forestExtraCost > 0) {
            playerController.chargeExtraCost(forestExtraCost);
        }

        return new CommandResult.Success();
    }

    /**
     * Places a station if grid rules and player budget both allow it.
     *
     * @param tile target tile
     * @return Success, or Failure with a specific reason
     */
    public CommandResult placeStation(Tile tile){
        if (gridController == null || playerController == null || tile == null) {
            return new CommandResult.Failure("Cannot place station here");
        }

        if (!tile.hasRoad()) {
            return new CommandResult.Failure("Station must be placed on a road");
        }

        if (!gridController.isAdjacentToEconomySite(tile)) {
            return new CommandResult.Failure("Station must be adjacent to a city");
        }

        Station newStation = new Station();

        if (!playerController.canAfford(newStation.getPurchasePrice())) {
            return new CommandResult.Failure("Not enough capital to build a station");
        }

        CommandResult placed = gridController.placeStation(newStation, tile);
        if (placed instanceof CommandResult.Failure) return placed;

        EconomySite adjacentEconomySite = gridController.getAdjacentEconomySite(tile);
        newStation.setEconomySite(adjacentEconomySite);

        playerController.purchase(newStation);
        return new CommandResult.Success();
    }

    /**
     * Returns formatted date info for the current simulation tick.
     *
     * @return current date string, or empty when no game is active
     */
    public String getCurrentDateInfo() {
        return gameState != null ? gameState.getCurrentDateInfo() : "";
    }

    private void addInitialRoads() {
        playerController.addInitialRoadsToAssets(gridController.getRoadTiles());
    }

    private void shutdownGame() {
        logger.info("Shutting down current game.");
        gameTickScheduler.shutdown();
    }

    public PlayerController getPlayerController() {
        return this.playerController;
    }

    /**
     * Returns the active player name.
     *
     * @return player display name
     */
    public String getPlayerName() {
        return playerController.getPlayerName();
    }

    /**
     * Returns current player capital.
     *
     * @return available capital
     */
    public int getPlayerCapital() {
        return playerController.getPlayerCapital();
    }

    /**
     * Returns number of currently owned assets.
     *
     * @return owned asset count
     */
    public int getOwnedAssetCount() {
        return playerController.getOwnedAssetCount();
    }

    public CommandResult buyBus() {
        return playerController.addCommand(new BuyBusCommand(this));
    }

    public CommandResult buyTruck() {
        return playerController.addCommand(new BuyTruckCommand(this));
    }

    /**
     * Returns all vehicles currently owned by the player.
     *
     * @return list of owned vehicles
     */
    public List<Vehicle> getVehicles() {
        return playerController.getVehicles();
    }

    public GameState getGameState() {
        return gameState;
    }

    /**
     * Queues a vehicle-upgrade command for execution on the next tick.
     *
     * @param vehicle vehicle to upgrade
     */
    public CommandResult vehicleUpgrade(Vehicle vehicle) {
        if (vehicle == null) {
            return new CommandResult.Failure("No vehicle selected");
        }
        return playerController.addCommand(new UpgradeVehicleCommand(vehicle, playerController));
    }

    /**
     * Validates and assigns a route to a vehicle.
     * Returns a failure if the vehicle cannot reach all stations via connected roads.
     *
     * @param vehicle target vehicle
     * @param stations ordered stations of the route
     * @return Success, or Failure with a specific reason
     */
    public CommandResult vehicleAssignRoute(Vehicle vehicle, List<Station> stations) {
        Objects.requireNonNull(vehicle);
        Objects.requireNonNull(stations);

        if (stations.size() < 2) {
            return new CommandResult.Failure("A route must contain at least 2 stations");
        }

        if (!gridController.areStationsReachableBy(vehicle, stations)) {
            return new CommandResult.Failure("Not all stations are reachable by this vehicle");
        }

        return playerController.addCommand(new AssignVehicleRouteCommand(vehicle, List.copyOf(stations)));
    }
}
