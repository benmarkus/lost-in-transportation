package com.lostintransportation.commands;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.lostintransportation.commands.handlers.AssignVehicleRouteCommandHandler;
import com.lostintransportation.commands.handlers.BuildRoadCommandHandler;
import com.lostintransportation.commands.handlers.BuildStationCommandHandler;
import com.lostintransportation.commands.handlers.BuyBusCommandHandler;
import com.lostintransportation.commands.handlers.BuyTruckCommandHandler;
import com.lostintransportation.commands.handlers.SetGameSpeedCommandHandler;
import com.lostintransportation.commands.handlers.UpgradeVehicleCommandHandler;
import com.lostintransportation.commands.interfaces.Command;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.interfaces.CommandResult;

/**
 * Dispatches commands to their registered handlers.
 * All handlers are wired at construction time.
 */
public class CommandGateway implements CommandInterfaceProvider
{
    private final Map<Class<?>, CommandHandler<?>> handlers = new HashMap<>();

    public CommandGateway(PlayerController playerController, GridController gridController,
                          Consumer<GameSpeed> onSpeedChange) {
        register(SetGameSpeedCommand.class,       new SetGameSpeedCommandHandler(onSpeedChange));
        register(BuyBusCommand.class,             new BuyBusCommandHandler(playerController));
        register(BuyTruckCommand.class,           new BuyTruckCommandHandler(playerController));
        register(UpgradeVehicleCommand.class,     new UpgradeVehicleCommandHandler(playerController));
        register(BuildRoadCommand.class,          new BuildRoadCommandHandler(gridController, playerController));
        register(BuildStationCommand.class,       new BuildStationCommandHandler(gridController, playerController));
        register(AssignVehicleRouteCommand.class, new AssignVehicleRouteCommandHandler(gridController));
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
