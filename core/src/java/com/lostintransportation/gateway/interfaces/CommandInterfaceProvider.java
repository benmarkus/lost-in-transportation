package com.lostintransportation.gateway.interfaces;

import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.model.interfaces.CommandResult;

public interface CommandInterfaceProvider
{
    <C extends Command> void register(Class<C> type, CommandHandler<C> handler);
    <C extends Command> CommandResult dispatch(C command);
}
