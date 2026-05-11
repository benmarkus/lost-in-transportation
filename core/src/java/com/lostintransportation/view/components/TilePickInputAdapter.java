package com.lostintransportation.view.components;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.lostintransportation.gateway.commands.BuildRoadCommand;
import com.lostintransportation.gateway.commands.BuildStationCommand;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.view.GameCamera;
import com.lostintransportation.view.GameUI;

public class TilePickInputAdapter extends InputAdapter
{
    private final QueryInterfaceProvider stateView;
    private final CommandInterfaceProvider gateway;
    private final GameUI gameUI;
    private final GameCamera gameCamera;

    public TilePickInputAdapter(QueryInterfaceProvider stateView, CommandInterfaceProvider gateway, GameUI gameUI, GameCamera gameCamera) {
        this.stateView = stateView;
        this.gateway = gateway;
        this.gameUI = gameUI;
        this.gameCamera = gameCamera;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) {
            return false;
        }

        if (gameUI.isUiHit(screenX, screenY)) {
            gameUI.setActiveTool(ToolType.NONE);
            return true;
        }

        Tile picked = Raycaster.pickTile(screenX, screenY, gameCamera.getCamera(), stateView.getGrid(), gameCamera.getGridOriginX(), gameCamera.getGridOriginY());
        if (picked != null) {
            if (gameUI.isRouteAssignmentActive()) {
                ToolType activeTool = gameUI.getActiveTool();
                if (activeTool != ToolType.NONE) {
                    gameUI.cancelRouteAssignment();
                } else if (gameUI.tryAddRouteStationFromTile(picked)) {
                    return true;
                }
            }

            ToolType activeTool = gameUI.getActiveTool();
            switch (activeTool) {
                case ToolType.NONE          -> gameUI.setSelectedTile(picked);
                case ToolType.BUILD_ROAD -> {
                    CommandResult r = gateway.dispatch(new BuildRoadCommand(picked));
                    if (r instanceof CommandResult.Failure f) gameUI.showCommandFailure(f.reason());
                }
                case ToolType.BUILD_STATION -> {
                    CommandResult r = gateway.dispatch(new BuildStationCommand(picked));
                    if (r instanceof CommandResult.Failure f) gameUI.showCommandFailure(f.reason());
                }
            }
            return true;
        }
        return false;
    }
}
