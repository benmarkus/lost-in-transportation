package com.lostintransportation.model.structures;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;

import java.util.Set;
import java.util.UUID;
import java.util.Map;

/**
 * Abstract base class for economical structures in the game.
 * The EconomySite has a unique id and a name
 */
public sealed abstract class EconomySite implements Structure
    permits Bakery, City, Mine, Farm, Factory, Butchery
{
    private UUID id;
    private String name;
    protected EconomyComponent economyComponent;

    /**
     * Constructs a new EconomySite with the given name and a randomly generated
     * unique id.
     *
     * @param name the display name of the site
     */
    public EconomySite(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
    }

    public void updateProductionState() {
        economyComponent.updateProductionState();
    }

    public void consumeGoods() {
        economyComponent.facilityConsume();
    }

    public void produceGoods() {
        economyComponent.produceGoods();
    }

    public void addToInputStorage(Goods goods) {
        economyComponent.addToInputStorage(goods);
    }

    public Goods takeFromOutputStorage(GoodsType type){
        return economyComponent.takeFromOutputStorage(type);
    }

    public Goods takeFromOutputStorage(GoodsType type, int maxAmount) {
        return economyComponent.takeFromOutputStorage(type, maxAmount);
    }

    public MoneyAmount calculateDeliveryReward(Goods goods){
        float totalValue = goods.getBaseValue();

        return MoneyAmount.of((long) totalValue); 
    }

    /**
     * Returns the unique id of this site.
     *
     * @return the unique id of the site
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the name of this site.
     *
     * @return the name of the site
     */
    public String getName() {
        return name;
    }

    public String getType() {
        return this.getClass().getSimpleName();
    }

    public Set<GoodsType> getInputAllowed() {
        return economyComponent.getInputAllowed();
    }

    public Set<GoodsType> getOutputAllowed() {
        return economyComponent.getOutputAllowed();
    }

    public int getInputStorageCapacity()  {
        return economyComponent.getInputStorageCapacity();
    }
    public int getOutputStorageCapacity() {
        return economyComponent.getOutputStorageCapacity();
    }

    public int getInputStorageRemaining(GoodsType type) {
        return economyComponent.getInputStorageRemaining(type);
    }

    public Map<GoodsType, Goods> getInputView() {
        return economyComponent.getInputView();
    }

    public Map<GoodsType, Goods> getOutputView() {
        return economyComponent.getOutputView();
    }

    public Set<GoodsType> getProductionAllowed() {
        return economyComponent.getProductionAllowed();
    }

    public Map<GoodsType, Float> getProductionView() {
        return economyComponent.getProductionView();
    }

    public Set<GoodsType> getConsumptionAllowed() {
        return economyComponent.getConsumptionAllowed();
    }

    public Map<GoodsType, Float> getConsumptionView() {
        return economyComponent.getConsumptionView();
    }

    public String getProductionStateName() {
        return economyComponent.getProductionStateName();
    }
}
