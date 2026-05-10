package com.lostintransportation.utils;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.lostintransportation.gateway.commands.BuildRoadCommand;
import com.lostintransportation.gateway.commands.BuildStationCommand;
import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.view.GameCamera;
import com.lostintransportation.view.GameUI;
import com.lostintransportation.gateway.handlers.ToolCommandDispatcher;
import com.lostintransportation.gateway.commands.Tools;
import com.lostintransportation.gateway.commands.interfaces.Tool;

import java.util.Map;

public class TilePickInputAdapter extends InputAdapter
{
    private final QueryInterfaceProvider stateView;
    private final CommandInterfaceProvider gateway;
    private final GameUI gameUI;
    private final GameCamera gameCamera;
    private final ToolCommandDispatcher toolCommandDispatcher;

    public TilePickInputAdapter(QueryInterfaceProvider stateView, CommandInterfaceProvider gateway, GameUI gameUI, GameCamera gameCamera) {
        this.stateView = stateView;
        this.gateway = gateway;
        this.gameUI = gameUI;
        this.gameCamera = gameCamera;
        this.toolCommandDispatcher = new ToolCommandDispatcher(Map.of(
            Tools.NONE, gameUI::setSelectedTile,
            Tools.BUILD_ROAD, tile -> executeAndReport(new BuildRoadCommand(tile)),
            Tools.BUILD_STATION, tile -> executeAndReport(new BuildStationCommand(tile))
        ));
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) {
            return false;
        }

        if (gameUI.isUiHit(screenX, screenY)) {
            gameUI.clearActiveBuildTool();
            return true;
        }

        Tile picked = Raycaster.pickTile(screenX, screenY, gameCamera.getCamera(), stateView.getGrid(), gameCamera.getGridOriginX(), gameCamera.getGridOriginY());
        if (picked != null) {
            if (gameUI.isRouteAssignmentActive()) {
                if (gameUI.isAnyBuildToolActive()) {
                    gameUI.cancelRouteAssignment();
                } else if (gameUI.tryAddRouteStationFromTile(picked)) {
                    return true;
                }
            }

            var activeTool = resolveActiveTool();
            toolCommandDispatcher.dispatch(activeTool, picked);
            return true;
        }
        return false;
    }

    private Tool resolveActiveTool() {
        if (gameUI.isRoadBuildToolActive()) {
            return Tools.BUILD_ROAD;
        }
        if (gameUI.isStationBuildToolActive()) {
            return Tools.BUILD_STATION;
        }
        return Tools.NONE;
    }

    private void executeAndReport(Command command) {
        CommandResult result = gateway.dispatch(command);
        if (result instanceof CommandResult.Failure failure) {
            gameUI.showCommandFailure(failure.reason());
        }
    }
}
