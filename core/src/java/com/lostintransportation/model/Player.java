package com.lostintransportation.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.lostintransportation.model.components.FinancesComponent;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.types.MoneyAmount;

/**
 * Represents the player in the game.
 * The player has a name, starting capital and a list of owned assets.
 */
public class Player implements Serializable, TickingEntity {
    private String name;
    private FinancesComponent financesComponent;
    private List<Purchasable> assets = new ArrayList<>();

    /**
     * Constructs a new Player with a specified name and starting capital.
     * The user can change the starting capital in the settings
     * @param name the name of the player
     */
    public Player(String name){
        this.name = name;
        this.financesComponent = new FinancesComponent();
    }

    public boolean isInDebt() {
        return financesComponent.isWealthNegative();
    }

    public boolean reachedDebtPatienceLimit() {
        return financesComponent.isDebtOverdue();
    }

    /**
     * Increases the player's capital by a specific amount.
     * Called when the player completes a delivery or sells an asset.
     *
     * @param amount the amount added to the player's capital
     */
    public void award(MoneyAmount amount){
        this.financesComponent.award(amount);
    }

    /**
     * Decreases the player's capital by a specific amount.
     * Called when the player pays maintenance costs or purchases an asset.
     *
     * @param amount the amount removed from the player's capital
     */
    public void charge(MoneyAmount amount){
        this.financesComponent.deduct(amount);
    }

    public void tick() {
        this.financesComponent.tick();
    }

    /**
     * Checks whether the player can afford a given amount.
     *
     * @param amount the amount to check
     * @return true if player has at least this much capital
     */
    public boolean canAfford(MoneyAmount amount) {
        return this.financesComponent.isWealthGreaterThanOrEqual(amount);
    }

    /**
     * Sums all maintenance costs for currently owned assets.
     *
     * @return total maintenance cost
     */
    public MoneyAmount getTotalMaintenanceCost() {
        return this.financesComponent.calculateMonthlyMaintenanceCost();
    }

    /**
     * Returns the player's gross monthly income.
     *
     * @return monthly income amount
     */
    public int getTotalIncome() {
        return 10000; // Placeholder for income calculation logic
    }

    public MoneyAmount getCapital() {
        return this.financesComponent.getWealth();
    }

    public void addAsset(Purchasable asset) {
        assets.add(asset);
        if (asset instanceof Maintainable m) {
            financesComponent.addMaintainable(m);
        }
    }

    public List<Purchasable> getAssets() {
        return Collections.unmodifiableList(assets);
    }

    /**
     * Returns the player's name.
     *
     * @return the name of the player
     */
    public String getName(){
        return name;
    }
}