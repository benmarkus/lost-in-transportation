package com.lostintransportation.commands;

import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;

public interface CommandHandler<T extends Command>
{
    CommandResult handle(T command);
}