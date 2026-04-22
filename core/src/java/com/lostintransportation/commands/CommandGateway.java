package com.lostintransportation.commands;

import java.util.HashMap;
import java.util.Map;

import com.lostintransportation.commands.interfaces.Command;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.model.interfaces.CommandResult;

public class CommandGateway implements CommandInterfaceProvider
{
    private final Map<Class<?>, CommandHandler<?>> handlers = new HashMap<>();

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
