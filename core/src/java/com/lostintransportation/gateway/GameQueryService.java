package com.lostintransportation.gateway;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Read-only view of game state, implementing the query side of the CQRS boundary.
 * Holds references to the runtime controllers so the view layer can read state
 * without going through {@link GameManager}.
 */
public class GameQueryService implements QueryInterfaceProvider
{
    private final GameState gameState;
    private final PlayerController playerController;
    private final GridController gridController;
    private final Supplier<GameSpeed> speedSupplier;

    public GameQueryService(PlayerController playerController, GridController gridController,
                            GameState gameState, Supplier<GameSpeed> speedSupplier) {
        this.playerController = playerController;
        this.gridController   = gridController;
        this.gameState        = gameState;
        this.speedSupplier    = speedSupplier;
    }

    @Override public Grid getGrid()               { return gameState.getGrid(); }
    @Override public boolean isGameOver()          { return gameState.isGameOver(); }
    @Override public GameSpeed getGameSpeed()      { return speedSupplier.get(); }
    @Override public String getCurrentDateInfo()   { return gameState.getCurrentDateInfo(); }

    @Override public List<Tile> getSiteTiles(EconomySite site) {
        return gridController.getTilesForSite(gameState.getGrid(), site);
    }

    @Override public String getPlayerName()                    { return playerController.getPlayerName(gameState.getPlayer()); }
    @Override public MoneyAmount getPlayerCapital()            { return playerController.getPlayerCapital(gameState.getPlayer()); }
    @Override public int getOwnedAssetCount()                  { return playerController.getOwnedAssetCount(gameState.getPlayer()); }
    @Override public MoneyAmount getTotalIncome()              { return playerController.getTotalIncome(gameState.getPlayer()); }
    @Override public MoneyAmount getTotalMaintenanceCost()     { return playerController.getTotalMaintenanceCost(gameState.getPlayer()); }
    @Override public MoneyAmount getTickIncome()               { return playerController.getTickIncome(gameState.getPlayer()); }
    @Override public MoneyAmount getTickMaintenanceCost()      { return playerController.getTickMaintenanceCost(gameState.getPlayer()); }
    @Override public boolean canAfford(MoneyAmount amount)     { return playerController.canAfford(gameState.getPlayer(), amount); }
    @Override public List<Vehicle> getVehicles()               { return playerController.getVehicles(gameState.getPlayer()); }

    @Override
    public List<Describable.Attribute> getEconomySiteAttributes(EconomySite selected) {
        List<Tile> relatedSites = getSiteTiles(selected);

        Set<GoodsType> inputAllowed      = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> inputTotals  = new EnumMap<>(GoodsType.class);
        Set<GoodsType> outputAllowed     = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> outputTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> productionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> productionTotals   = new EnumMap<>(GoodsType.class);
        Set<GoodsType> consumptionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> consumptionTotals  = new EnumMap<>(GoodsType.class);
        int totalPopulation = 0;

        Set<UUID> seen = new HashSet<>();
        for (Tile siteTile : relatedSites) {
            EconomySite site = (EconomySite) siteTile.getStructure();
            if (!seen.add(site.getId())) continue;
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
        addGoodsAttributes(attrs, "Input",  inputAllowed,  inputTotals,  outputTotals);
        addGoodsAttributes(attrs, "Output", outputAllowed, outputTotals, inputTotals);
        addRateAttributes(attrs, "Production",  productionAllowed,  productionTotals);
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
}
