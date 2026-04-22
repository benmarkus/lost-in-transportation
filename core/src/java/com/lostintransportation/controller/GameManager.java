package com.lostintransportation.controller;

import java.util.Objects;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.commands.AssignVehicleRouteCommand;
import com.lostintransportation.commands.BuildRoadCommand;
import com.lostintransportation.commands.BuildStationCommand;
import com.lostintransportation.commands.BuyBusCommand;
import com.lostintransportation.commands.CommandGateway;
import com.lostintransportation.commands.SetGameSpeedCommand;
import com.lostintransportation.commands.UpgradeVehicleCommand;
import com.lostintransportation.commands.handlers.AssignVehicleRouteCommandHandler;
import com.lostintransportation.commands.handlers.BuildRoadCommandHandler;
import com.lostintransportation.commands.handlers.BuildStationCommandHandler;
import com.lostintransportation.commands.handlers.BuyBusCommandHandler;
import com.lostintransportation.commands.handlers.BuyTruckCommandHandler;
import com.lostintransportation.commands.handlers.UpgradeVehicleCommandHandler;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Player;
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
        this.gridController    = new GridController(this.gameState.getGrid());
        this.vehicleController = new VehicleController(this.gridController);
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
        this.gridController    = new GridController(loadedState.getGrid());
        this.vehicleController = new VehicleController(this.gridController);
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
        this.gameState.getEconomySites().forEach(site -> site.tick());
        this.gridController.tickSpreadable();

        playerController.tick();
        vehicleController.tickVehicles(playerController.getVehicles());

        int currentTick = this.gameState.getTickCount();
        logger.info(String.format("GameTick happened, current tick count: %d", currentTick));
        return true;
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

}
