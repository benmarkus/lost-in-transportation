package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;

public interface CommandHandler<T extends Command>
{
    CommandResult handle(T command);
}