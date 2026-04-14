package com.lostintransportation.commands;

import com.lostintransportation.commands.interfaces.Command;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Command that upgrades an owned vehicle.
 *
 * @param vehicle the target vehicle to upgrade
 */
public record UpgradeVehicleCommand(Vehicle vehicle) implements Command {}
