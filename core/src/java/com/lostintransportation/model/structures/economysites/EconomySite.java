package com.lostintransportation.model.structures.economysites;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.interfaces.TickingEntity;

import java.util.Set;
import java.util.UUID;
import java.util.Map;

/**
 * Abstract base class for economical structures in the game.
 * The EconomySite has a unique id and a name
 */
public abstract class EconomySite implements Structure, TickingEntity {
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

    /**
     * Updates the site every game tick.
     */
    public void tick() {
        System.out.println(this.name + " ticks.");
        this.economyComponent.tick();
    }

    public void addToInputStorage(Goods goods) {
        economyComponent.addToInputStorage(goods);
    }

    public Goods takeFromOutputStorage(GoodsType type){
        return economyComponent.takeFromOutputStorage(type);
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
}
