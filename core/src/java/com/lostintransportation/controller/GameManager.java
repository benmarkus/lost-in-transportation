package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.controller.commands.BuyBusCommand;
import com.lostintransportation.controller.commands.BuyTruckCommand;
import com.lostintransportation.controller.commands.UpgradeVehicleCommand;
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
        if (loadedState == null) {
            throw new IllegalArgumentException("loadedState cannot be null");
        }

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
    public ArrayList<Tile> getSitesByName(String id) {
        ArrayList<Tile> sites = new ArrayList<>();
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
     * @return true if placement and purchase succeeded
     */
    public boolean placeRoad(Tile tile) {
        if (gridController == null || playerController == null || tile == null) {
            return false;
        }

        Road newRoad = new Road();

        if (!gridController.addRoad(tile, newRoad)) {
            return false;
        }

        if (!playerController.canAfford(newRoad.getPurchasePrice())) {
            gridController.removeRoad(tile);
            return false;
        }

        if (!playerController.purchase(newRoad)) {
            gridController.removeRoad(tile);
            return false;
        }

        return true;
    }

    /**
     * Places a station if grid rules and player budget both allow it.
     *
     * @param tile target tile
     * @return true if placement and purchase succeeded
     */
    public boolean placeStation(Tile tile){
        if (gridController == null || playerController == null || tile == null) {
            return false;
        }

        if(!gridController.isAdjacentToEconomySite(tile)){
            return false;
        }

        Station newStation = new Station();

        if(!gridController.placeStation(newStation, tile)){
            return false;
        }

        if(!playerController.canAfford(newStation.getPurchasePrice())){
            gridController.removeStation(tile);
            return false;
        }

        if(!playerController.purchase(newStation)){
            gridController.removeStation(tile);
            return false;
        }

        return true;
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

    /**
     * Gets the currently selected interaction tool.
     *
     * @return active tool type
     */
    public ToolType getActiveTool(){
        return playerController.getToolType();
    }

    /**
     * Sets the currently selected interaction tool.
     *
     * @param toolType tool to activate
     */
    public void setActiveTool(ToolType toolType){
        if (toolType == ToolType.BUY_BUS) {
            playerController.addCommand(new BuyBusCommand(this));
            playerController.setToolType(ToolType.NONE);
            return;
        }

        if (toolType == ToolType.BUY_TRUCK) {
            playerController.addCommand(new BuyTruckCommand(this));
            playerController.setToolType(ToolType.NONE);
            return;
        }

        playerController.setToolType(toolType);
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
    public void vehicleUpgrade(Vehicle vehicle) {
        if (vehicle == null) {
            return;
        }
        playerController.addCommand(new UpgradeVehicleCommand(vehicle, playerController));
    }
}
