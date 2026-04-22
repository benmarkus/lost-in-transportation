package com.lostintransportation.controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import java.util.Objects;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.commands.AssignVehicleRouteCommand;
import com.lostintransportation.commands.BuildRoadCommand;
import com.lostintransportation.commands.BuildStationCommand;
import com.lostintransportation.commands.BuyBusCommand;
import com.lostintransportation.commands.BuyOreTruckCommand;
import com.lostintransportation.commands.BuyCrudeOilTruckCommand;
import com.lostintransportation.commands.BuyMetalTruckCommand;
import com.lostintransportation.commands.BuyPetrolTruckCommand;
import com.lostintransportation.commands.BuyLivestockTruckCommand;
import com.lostintransportation.commands.BuyGrainTruckCommand;
import com.lostintransportation.commands.BuyBreadTruckCommand;
import com.lostintransportation.commands.BuyMeatTruckCommand;
import com.lostintransportation.commands.CommandGateway;
import com.lostintransportation.commands.SetGameSpeedCommand;
import com.lostintransportation.commands.UpgradeVehicleCommand;
import com.lostintransportation.commands.handlers.AssignVehicleRouteCommandHandler;
import com.lostintransportation.commands.handlers.BuildRoadCommandHandler;
import com.lostintransportation.commands.handlers.BuildStationCommandHandler;
import com.lostintransportation.commands.handlers.BuyBusCommandHandler;
import com.lostintransportation.commands.handlers.BuyOreTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyCrudeOilTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyMetalTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyPetrolTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyLivestockTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyGrainTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyBreadTruckCommandHandler;
import com.lostintransportation.commands.handlers.BuyMeatTruckCommandHandler;
import com.lostintransportation.commands.handlers.UpgradeVehicleCommandHandler;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;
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

    private final CommandInterfaceProvider commandGateway = new CommandGateway();

    private GameState gameState;

    private PlayerController    playerController;
    private GridController      gridController;
    private VehicleController   vehicleController;

    private Player player;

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
        this.vehicleController = new VehicleController(this.gridController);
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
        registerCommandHandlers();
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
        this.vehicleController = new VehicleController(this.gridController);
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
        registerCommandHandlers();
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
        vehicleController.tickVehicles(playerController.getVehicles());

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
     * Returns all tiles occupied by the given economy site instance.
     *
     * @param site the shared economy site instance
     * @return tiles that reference this exact site object
     */
    public List<Tile> getSiteTiles(EconomySite site) {
        return gridController.getTilesForSite(site);
    }

    /**
     * Returns formatted date info for the current simulation tick.
     *
     * @return current date string, or empty when no game is active
     */
    public String getCurrentDateInfo() {
        return gameState != null ? gameState.getCurrentDateInfo() : "";
    }

    private void registerCommandHandlers() {
        commandGateway.register(SetGameSpeedCommand.class, cmd -> {
            this.gameSpeed = cmd.speed();
            this.gameTickScheduler.updateScheduling();
            return new CommandResult.Success();
        });
        commandGateway.register(BuyBusCommand.class, new BuyBusCommandHandler(playerController));
        commandGateway.register(BuyOreTruckCommand.class,       new BuyOreTruckCommandHandler(playerController));
        commandGateway.register(BuyCrudeOilTruckCommand.class,  new BuyCrudeOilTruckCommandHandler(playerController));
        commandGateway.register(BuyMetalTruckCommand.class,     new BuyMetalTruckCommandHandler(playerController));
        commandGateway.register(BuyPetrolTruckCommand.class,    new BuyPetrolTruckCommandHandler(playerController));
        commandGateway.register(BuyLivestockTruckCommand.class, new BuyLivestockTruckCommandHandler(playerController));
        commandGateway.register(BuyGrainTruckCommand.class,     new BuyGrainTruckCommandHandler(playerController));
        commandGateway.register(BuyBreadTruckCommand.class,     new BuyBreadTruckCommandHandler(playerController));
        commandGateway.register(BuyMeatTruckCommand.class,      new BuyMeatTruckCommandHandler(playerController));
        commandGateway.register(UpgradeVehicleCommand.class, new UpgradeVehicleCommandHandler(playerController));
        commandGateway.register(BuildRoadCommand.class, new BuildRoadCommandHandler(gridController, playerController));
        commandGateway.register(BuildStationCommand.class, new BuildStationCommandHandler(gridController, playerController));
        commandGateway.register(AssignVehicleRouteCommand.class, new AssignVehicleRouteCommandHandler(gridController));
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
        List<Tile> relatedSites = getSiteTiles(selected);

        Set<GoodsType> inputAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> inputTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> outputAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> outputTotals = new EnumMap<>(GoodsType.class);
        Map<GoodsType, Integer> inputCapacities = new EnumMap<>(GoodsType.class);
        Map<GoodsType, Integer> outputCapacities = new EnumMap<>(GoodsType.class);
        Set<GoodsType> productionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> productionTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> consumptionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> consumptionTotals = new EnumMap<>(GoodsType.class);
        int totalPopulation = 0;

        for (Tile siteTile : relatedSites) {
            EconomySite site = (EconomySite) siteTile.getStructure();
            inputAllowed.addAll(site.getInputAllowed());
            sumGoodsAmounts(inputTotals, site.getInputView(), site.getInputAllowed());
            sumCapacities(inputCapacities, site.getInputStorageCapacity(), site.getInputAllowed());
            outputAllowed.addAll(site.getOutputAllowed());
            sumGoodsAmounts(outputTotals, site.getOutputView(), site.getOutputAllowed());
            sumCapacities(outputCapacities, site.getOutputStorageCapacity(), site.getOutputAllowed());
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
        addGoodsAttributes(attrs, "Input", inputAllowed, inputTotals, inputCapacities);
        addGoodsAttributes(attrs, "Output", outputAllowed, outputTotals, outputCapacities);
        if(!(selected instanceof City)) {
            attrs.add(new Describable.Attribute("Production stage", selected.getProductionStateName()));
        }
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
            Set<GoodsType> allowed, Map<GoodsType, Integer> totals, Map<GoodsType, Integer> capacities) {
        if (allowed.isEmpty()) {
            attrs.add(new Describable.Attribute(section + " storage", "none"));
        } else {
            allowed.stream().sorted().forEach(type -> {
                int current = totals.getOrDefault(type, 0);
                int max = capacities.getOrDefault(type, 0);
                attrs.add(new Describable.Attribute(section + " - " + type, current + "/" + max));
            });
        }
    }

    private void sumCapacities(Map<GoodsType, Integer> totals, int capacity, Set<GoodsType> allowed) {
        allowed.forEach(type -> totals.merge(type, capacity, Integer::sum));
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

}
