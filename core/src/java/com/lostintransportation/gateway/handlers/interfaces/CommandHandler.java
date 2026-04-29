package com.lostintransportation.gateway.handlers.interfaces;

import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;

public interface CommandHandler<T extends Command>
{
    CommandResult handle(T command);
}