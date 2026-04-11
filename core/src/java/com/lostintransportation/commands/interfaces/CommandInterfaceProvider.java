package com.lostintransportation.commands.interfaces;

import com.lostintransportation.commands.handlers.CommandHandler;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;

public interface CommandInterfaceProvider
{
    <C extends Command> void register(Class<C> type, CommandHandler<C> handler);
    <C extends Command> CommandResult dispatch(C command);
}
