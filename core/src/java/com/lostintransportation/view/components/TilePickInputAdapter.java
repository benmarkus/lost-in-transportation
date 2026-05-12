package com.lostintransportation.view.components;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.Tile;
import com.lostintransportation.view.GameCamera;
import com.lostintransportation.view.GameUI;

public class TilePickInputAdapter extends InputAdapter
{
    private final QueryInterfaceProvider stateView;
    private final GameUI gameUI;
    private final GameCamera gameCamera;

    public TilePickInputAdapter(QueryInterfaceProvider stateView, GameUI gameUI, GameCamera gameCamera) {
        this.stateView = stateView;
        this.gameUI = gameUI;
        this.gameCamera = gameCamera;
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
            gameUI.getActiveTool().apply(picked);
            return true;
        }
        return false;
    }
}
