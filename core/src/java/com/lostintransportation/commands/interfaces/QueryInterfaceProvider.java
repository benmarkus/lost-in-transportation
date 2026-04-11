package com.lostintransportation.commands.interfaces;

import java.util.ArrayList;
import java.util.List;

import com.lostintransportation.commands.CommandGateway;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.model.types.MoneyAmount;

/**
 * Read-only view of the game state exposed to the view layer.
 * The view dispatches mutations through {@link CommandGateway} and reads state through this interface.
 */
public interface QueryInterfaceProvider
{
    Grid getGrid();
    boolean isGameOver();
    ArrayList<Tile> getSitesByName(String id);

    GameSpeed getGameSpeed();
    String getCurrentDateInfo();

    String getPlayerName();
    MoneyAmount getPlayerCapital();
    int getOwnedAssetCount();
    MoneyAmount getTotalIncome();
    MoneyAmount getTotalMaintenanceCost();
    MoneyAmount getTickIncome();
    MoneyAmount getTickMaintenanceCost();
    boolean canAfford(MoneyAmount amount);

    List<Vehicle> getVehicles();
    List<Describable.Attribute> getEconomySiteAttributes(EconomySite selected);
}
