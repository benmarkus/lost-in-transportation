package com.lostintransportation.gateway.interfaces;

import java.util.List;

import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Read-only view of the game state exposed to the view layer.
 * The view dispatches mutations through {@link CommandGateway} and reads state through this interface.
 */
public interface QueryInterfaceProvider
{
    GameSpeed   getGameSpeed();
    boolean     isGameOver();
    
    Grid        getGrid();
    List<Tile>  getSiteTiles(EconomySite site);
    
    String      getPlayerName();
    String      getCurrentDateInfo();
    
    int         getOwnedAssetCount();
    boolean     canAfford(MoneyAmount amount);
    MoneyAmount getPlayerCapital();
    MoneyAmount getTotalIncome();
    MoneyAmount getTotalMaintenanceCost();
    MoneyAmount getTickIncome();
    MoneyAmount getTickMaintenanceCost();
    
    List<Vehicle> getVehicles();
    List<Describable.Attribute> getEconomySiteAttributes(EconomySite selected);
}
