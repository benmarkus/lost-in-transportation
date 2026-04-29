package com.lostintransportation.gateway;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.lostintransportation.gateway.handlers.AssignVehicleRouteCommandHandler;
import com.lostintransportation.gateway.handlers.BuildRoadCommandHandler;
import com.lostintransportation.gateway.handlers.BuildStationCommandHandler;
import com.lostintransportation.gateway.handlers.BuyBreadTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyBusCommandHandler;
import com.lostintransportation.gateway.handlers.BuyCrudeOilTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyGrainTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyLivestockTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyMeatTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyMetalTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyOreTruckCommandHandler;
import com.lostintransportation.gateway.handlers.BuyPetrolTruckCommandHandler;
import com.lostintransportation.gateway.handlers.SetGameSpeedCommandHandler;
import com.lostintransportation.gateway.handlers.UpgradeVehicleCommandHandler;
import com.lostintransportation.gateway.commands.AssignVehicleRouteCommand;
import com.lostintransportation.gateway.commands.BuildRoadCommand;
import com.lostintransportation.gateway.commands.BuildStationCommand;
import com.lostintransportation.gateway.commands.BuyBreadTruckCommand;
import com.lostintransportation.gateway.commands.BuyBusCommand;
import com.lostintransportation.gateway.commands.BuyCrudeOilTruckCommand;
import com.lostintransportation.gateway.commands.BuyGrainTruckCommand;
import com.lostintransportation.gateway.commands.BuyLivestockTruckCommand;
import com.lostintransportation.gateway.commands.BuyMeatTruckCommand;
import com.lostintransportation.gateway.commands.BuyMetalTruckCommand;
import com.lostintransportation.gateway.commands.BuyOreTruckCommand;
import com.lostintransportation.gateway.commands.BuyPetrolTruckCommand;
import com.lostintransportation.gateway.commands.SetGameSpeedCommand;
import com.lostintransportation.gateway.commands.UpgradeVehicleCommand;
import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;

/**
 * Dispatches commands to their registered handlers.
 * All handlers are wired at construction time.
 */
public class CommandGateway implements CommandInterfaceProvider
{
    private final Map<Class<?>, CommandHandler<?>> handlers = new HashMap<>();

    public CommandGateway(PlayerController playerController, GridController gridController, Grid grid,
                          Player player, Consumer<GameSpeed> onSpeedChange) {
        register(SetGameSpeedCommand.class,       new SetGameSpeedCommandHandler(onSpeedChange));
        register(BuyBusCommand.class,             new BuyBusCommandHandler(playerController, player));
        register(BuyBreadTruckCommand.class,      new BuyBreadTruckCommandHandler(playerController, player));
        register(BuyCrudeOilTruckCommand.class,   new BuyCrudeOilTruckCommandHandler(playerController, player));
        register(BuyGrainTruckCommand.class,      new BuyGrainTruckCommandHandler(playerController, player));
        register(BuyLivestockTruckCommand.class,  new BuyLivestockTruckCommandHandler(playerController, player));
        register(BuyMeatTruckCommand.class,       new BuyMeatTruckCommandHandler(playerController, player));
        register(BuyMetalTruckCommand.class,      new BuyMetalTruckCommandHandler(playerController, player));
        register(BuyOreTruckCommand.class,        new BuyOreTruckCommandHandler(playerController, player));
        register(BuyPetrolTruckCommand.class,     new BuyPetrolTruckCommandHandler(playerController, player));
        register(UpgradeVehicleCommand.class,     new UpgradeVehicleCommandHandler(playerController, player));
        register(BuildRoadCommand.class,          new BuildRoadCommandHandler(gridController, playerController, player));
        register(BuildStationCommand.class,       new BuildStationCommandHandler(gridController, grid, playerController, player));
        register(AssignVehicleRouteCommand.class, new AssignVehicleRouteCommandHandler(gridController, grid));
    }

    public <C extends Command> void register(Class<C> type, CommandHandler<C> handler) {
        handlers.put(type, handler);
    }

    @SuppressWarnings("unchecked")
    public <C extends Command> CommandResult dispatch(C command) {
        CommandHandler<C> handler = (CommandHandler<C>) handlers.get(command.getClass());
        if (handler == null) {
            return new CommandResult.Failure("No handler registered for " + command.getClass().getSimpleName());
        }
        return handler.handle(command);
    }
}
