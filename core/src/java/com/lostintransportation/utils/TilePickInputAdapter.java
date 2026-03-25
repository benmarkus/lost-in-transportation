package com.lostintransportation.utils;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.utils.Logger;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.controller.commands.BuildRoadCommand;
import com.lostintransportation.controller.commands.BuildStationCommand;
import com.lostintransportation.controller.commands.BuyBusCommand;
import com.lostintransportation.controller.commands.BuyTruckCommand;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.view.GameCamera;
import com.lostintransportation.view.GameUI;

public class TilePickInputAdapter extends InputAdapter {

    private final GameManager gameManager;
    private final GameUI gameUI;
    private final GameCamera gameCamera;
    private final Logger logger;

    public TilePickInputAdapter(GameManager gameManager, GameUI gameUI, GameCamera gameCamera, Logger logger) {
        this.gameManager = gameManager;
        this.gameUI = gameUI;
        this.gameCamera = gameCamera;
        this.logger = logger;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) {
            return false;
        }

        if (gameUI.isUiHit(screenX, screenY)) {
            gameManager.setActiveTool(ToolType.NONE);
            return true;
        }

        Tile picked = Raycaster.pickTile(screenX, screenY, gameCamera.getCamera(), gameManager.getGrid(), gameCamera.getGridOriginX(), gameCamera.getGridOriginY());
        if (picked != null) {
            ToolType activeTool = gameManager.getActiveTool();
            switch (activeTool) {
                case ToolType.NONE          -> gameUI.setSelectedTile(picked);
                case ToolType.BUILD_ROAD    -> gameManager.getPlayerController().addCommand(new BuildRoadCommand(picked, gameManager));
                case ToolType.BUILD_STATION -> gameManager.getPlayerController().addCommand(new BuildStationCommand(picked, gameManager));
                case ToolType.BUY_BUS -> {
                    gameManager.getPlayerController().addCommand(new BuyBusCommand(gameManager));
                    gameManager.setActiveTool(ToolType.NONE);
                }
                case ToolType.BUY_TRUCK -> {
                    gameManager.getPlayerController().addCommand(new BuyTruckCommand(gameManager));
                    gameManager.setActiveTool(ToolType.NONE);
                }
                default -> logger.debug("something broken :(");
            }
            return true;
        }
        return false;
    }
}
