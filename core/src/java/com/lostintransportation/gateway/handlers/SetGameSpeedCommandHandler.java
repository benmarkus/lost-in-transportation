package com.lostintransportation.gateway.handlers;

import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.gateway.commands.SetGameSpeedCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.interfaces.CommandResult;
import java.util.function.Consumer;

public class SetGameSpeedCommandHandler implements CommandHandler<SetGameSpeedCommand> {
  private final Consumer<GameSpeed> onSpeedChange;

  public SetGameSpeedCommandHandler(Consumer<GameSpeed> onSpeedChange) {
    this.onSpeedChange = onSpeedChange;
  }

  @Override
  public CommandResult handle(SetGameSpeedCommand command) {
    try {
      onSpeedChange.accept(command.speed());
      return new CommandResult.Success();
    } catch (Exception e) {
      return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
    }
  }
}
