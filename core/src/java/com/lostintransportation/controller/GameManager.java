package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import java.util.Objects;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.commands.BuildRoadCommand;
import com.lostintransportation.commands.BuildStationCommand;
import com.lostintransportation.commands.BuyBusCommand;
import com.lostintransportation.commands.BuyTruckCommand;
import com.lostintransportation.commands.CommandGateway;
import com.lostintransportation.commands.SetGameSpeedCommand;
import com.lostintransportation.commands.UpgradeVehicleCommand;
import com.lostintransportation.commands.UpgradeVehicleCommandHandler;
import com.lostintransportation.commands.handlers.BuildRoadCommandHandler;
import com.lostintransportation.commands.handlers.BuildStationCommandHandler;
import com.lostintransportation.commands.handlers.BuyBusCommandHandler;
import com.lostintransportation.commands.handlers.BuyTruckCommandHandler;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.controller.commands.BuyBusCommand;
import com.lostintransportation.controller.commands.BuyTruckCommand;
import com.lostintransportation.controller.commands.UpgradeVehicleCommand;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.services.GameTickScheduler;

/**
 * Coordinates high-level game flow.
 * Owns runtime controllers and advances game state based on ticks.
 */
public class GameManager implements QueryInterfaceProvider
{
    private Logger logger;
    private GameSpeed gameSpeed;
    private GameTickScheduler gameTickScheduler = new GameTickScheduler(this);

    private GameState gameState;
    private Player player;
    private PlayerController playerController;
    private GridController gridController;
    private final CommandInterfaceProvider commandGateway = new CommandGateway();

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
        this.player = player;


    }

    /**
     * Initializes a new game session with the provided tile map.
     *
     * @param tileMap source tile map used to build the grid
     */
    public void startNewGame(int[][] tileMap) {
        logger.info("New game starting!");
        Player actualPlayer = player != null ? player : new Player("CICA");
        this.playerController = new PlayerController(actualPlayer);
        this.gameState = new GameState(actualPlayer, tileMap);
        this.gridController = new GridController(this.gameState.getGrid());
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
        addInitialRoads();

        commandGateway.register(SetGameSpeedCommand.class, cmd -> {
            this.gameSpeed = cmd.speed();
            this.gameTickScheduler.updateScheduling();
            return new CommandResult.Success();
        });
        commandGateway.register(BuyBusCommand.class, new BuyBusCommandHandler(playerController));
        commandGateway.register(BuyTruckCommand.class, new BuyTruckCommandHandler(playerController));
        commandGateway.register(UpgradeVehicleCommand.class, new UpgradeVehicleCommandHandler(playerController));
        commandGateway.register(BuildRoadCommand.class, new BuildRoadCommandHandler(gridController, playerController));
        commandGateway.register(BuildStationCommand.class, new BuildStationCommandHandler(gridController, playerController));
    }

    /**
     * Returns the command gateway for dispatching mutations from the view layer.
     *
     * @return the command gateway
     */
    public CommandInterfaceProvider getCommandGateway() {
        return commandGateway;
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

    public String getPlayerName()          { return playerController.getPlayerName(); }
    public MoneyAmount getPlayerCapital()  { return playerController.getPlayerCapital(); }
    public int getOwnedAssetCount()        { return playerController.getOwnedAssetCount(); }
    public MoneyAmount getTotalIncome()    { return playerController.getTotalIncome(); }
    public MoneyAmount getTotalMaintenanceCost() { return playerController.getTotalMaintenanceCost(); }
    public MoneyAmount getTickIncome()     { return playerController.getTickIncome(); }
    public MoneyAmount getTickMaintenanceCost()  { return playerController.getTickMaintenanceCost(); }
    public boolean canAfford(MoneyAmount amount) { return playerController.canAfford(amount); }

    public List<Describable.Attribute> getEconomySiteAttributes(EconomySite selected) {
        List<Tile> relatedSites = getSitesByName(selected.getName());

        Set<GoodsType> inputAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> inputTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> outputAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> outputTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> productionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> productionTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> consumptionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> consumptionTotals = new EnumMap<>(GoodsType.class);
        int totalPopulation = 0;

        for (Tile siteTile : relatedSites) {
            EconomySite site = (EconomySite) siteTile.getStructure();
            inputAllowed.addAll(site.getInputAllowed());
            sumGoodsAmounts(inputTotals, site.getInputView(), site.getInputAllowed());
            outputAllowed.addAll(site.getOutputAllowed());
            sumGoodsAmounts(outputTotals, site.getOutputView(), site.getOutputAllowed());
            productionAllowed.addAll(site.getProductionAllowed());
            sumRates(productionTotals, site.getProductionView(), site.getProductionAllowed());
            consumptionAllowed.addAll(site.getConsumptionAllowed());
            sumRates(consumptionTotals, site.getConsumptionView(), site.getConsumptionAllowed());
            if (site instanceof City city) totalPopulation += city.getPopulation();
        }

        List<Describable.Attribute> attrs = new ArrayList<>();
        attrs.add(new Describable.Attribute("Site", selected.getType() + ": " + selected.getName()));
        if (selected instanceof City) {
            attrs.add(new Describable.Attribute("Population", String.valueOf(totalPopulation)));
        }
        addGoodsAttributes(attrs, "Input", inputAllowed, inputTotals, outputTotals);
        addGoodsAttributes(attrs, "Output", outputAllowed, outputTotals, inputTotals);
        addRateAttributes(attrs, "Production", productionAllowed, productionTotals);
        addRateAttributes(attrs, "Consumption", consumptionAllowed, consumptionTotals);
        return attrs;
    }

    private void sumGoodsAmounts(Map<GoodsType, Integer> totals, Map<GoodsType, Goods> view, Set<GoodsType> allowed) {
        allowed.forEach(type -> {
            Goods goods = view.get(type);
            totals.merge(type, goods != null ? goods.getAmount() : 0, Integer::sum);
        });
    }

    private void sumRates(Map<GoodsType, Float> totals, Map<GoodsType, Float> view, Set<GoodsType> allowed) {
        allowed.forEach(type -> totals.merge(type, view.getOrDefault(type, 0f), Float::sum));
    }

    private void addGoodsAttributes(List<Describable.Attribute> attrs, String section,
            Set<GoodsType> allowed, Map<GoodsType, Integer> totals, Map<GoodsType, Integer> ignored) {
        if (allowed.isEmpty()) {
            attrs.add(new Describable.Attribute(section + " storage", "none"));
        } else {
            allowed.stream().sorted().forEach(type ->
                attrs.add(new Describable.Attribute(section + " - " + type, String.valueOf(totals.getOrDefault(type, 0))))
            );
        }
    }

    private void addRateAttributes(List<Describable.Attribute> attrs, String section,
            Set<GoodsType> allowed, Map<GoodsType, Float> totals) {
        if (allowed.isEmpty()) {
            attrs.add(new Describable.Attribute(section, "none"));
        } else {
            allowed.stream().sorted().forEach(type ->
                attrs.add(new Describable.Attribute(section + " - " + type, String.format("%.2f", totals.getOrDefault(type, 0f))))
            );
        }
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
