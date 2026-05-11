package com.lostintransportation.view.tools;

import java.util.Objects;
import java.util.function.Consumer;

import com.lostintransportation.gateway.commands.BuildStationCommand;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.CommandResult;

public final class BuildStationTool implements TileTool
{
    private final CommandInterfaceProvider gateway;
    private final Consumer<String> onFailure;

    public BuildStationTool(CommandInterfaceProvider gateway, Consumer<String> onFailure) {
        this.gateway = Objects.requireNonNull(gateway);
        this.onFailure = Objects.requireNonNull(onFailure);
    }

    @Override
    public void apply(Tile tile) {
        CommandResult result = gateway.dispatch(new BuildStationCommand(tile));
        if (result instanceof CommandResult.Failure failure) {
            onFailure.accept(failure.reason());
        }
    }
}