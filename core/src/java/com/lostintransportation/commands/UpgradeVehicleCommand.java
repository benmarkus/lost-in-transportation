package com.lostintransportation.commands;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Command;

/**
 * Command that upgrades an owned vehicle.
 *
 * @param vehicle the target vehicle to upgrade
 */
public record UpgradeVehicleCommand(Vehicle vehicle) implements Command {}
