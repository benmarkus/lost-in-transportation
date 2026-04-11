package com.lostintransportation.model.components;

import java.util.List;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.types.MoneyAmount;

public class FinancesComponent implements TickingEntity, java.io.Serializable
{
    private static final long serialVersionUID = 1L;
    private MoneyAmount wealth;
    private List<Maintainable> maintainables;

    private final int maximumTicksInDebt;
    private int debtPatienceTicksLeft;

    public FinancesComponent() {
        this.wealth = MoneyAmount.of(GameSettings.STARTING_CAPITAL);
        this.maximumTicksInDebt = GameSettings.MAX_TICKS_IN_DEBT;
        this.debtPatienceTicksLeft = maximumTicksInDebt;
        this.maintainables = new java.util.ArrayList<>();
    }

    public boolean isWealthNegative() {
        return wealth.isNegative();
    }

    public boolean isDebtOverdue() {
        return this.debtPatienceTicksLeft < 1;
    }

    public void award(MoneyAmount amount) {
        this.wealth = this.wealth.add(amount);
    }

    public void deduct(MoneyAmount amount) {
        this.wealth = this.wealth.subtract(amount);
    }

    public MoneyAmount getWealth() {
        return wealth;
    }

    public boolean isWealthGreaterThanOrEqual(MoneyAmount amount) {
        return this.wealth.isGreaterThanOrEqual(amount);
    }

    @Override
    public void tick() {
        this.updateDebtStatus();
    }

    private void updateDebtStatus() {
        if (this.isWealthNegative()) {
            this.debtPatienceTicksLeft--;
        } else {
            this.debtPatienceTicksLeft = this.maximumTicksInDebt;
        }
    }

    /**
     * WE MAKIN IT OUT THE FUNCTIONAL HOOD WITH THIS ONE
    */
   public MoneyAmount calculateMonthlyMaintenanceCost() {
       return maintainables.stream()
       .map(Maintainable::getMaintenanceCost)
       .reduce(MoneyAmount.zero(), MoneyAmount::add);
    }

    public void addMaintainable(Maintainable m) {
        this.maintainables.add(m);
    }

    public void removeMaintainable(Maintainable m) {
        this.maintainables.remove(m);
    }
}
