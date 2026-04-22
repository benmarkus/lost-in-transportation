package com.lostintransportation.commands.interfaces;

import com.lostintransportation.model.interfaces.CommandResult;

public interface CommandHandler<T extends Command>
{
    CommandResult handle(T command);
}