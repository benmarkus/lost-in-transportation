package com.lostintransportation.commands.handlers;

import java.util.function.Consumer;

import com.lostintransportation.commands.SetGameSpeedCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.interfaces.CommandResult;

public class SetGameSpeedCommandHandler implements CommandHandler<SetGameSpeedCommand>
{
    private final Consumer<GameSpeed> onSpeedChange;

    public SetGameSpeedCommandHandler(Consumer<GameSpeed> onSpeedChange) {
        this.onSpeedChange = onSpeedChange;
    }

    @Override
    public CommandResult handle(SetGameSpeedCommand command) {
        onSpeedChange.accept(command.speed());
        return new CommandResult.Success();
    }
}
