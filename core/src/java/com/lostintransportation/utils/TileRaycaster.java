package com.lostintransportation.utils;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector3;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.controller.commands.*;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.view.GameCamera;

public class TileRaycaster extends InputAdapter {
    private final GameManager gameManager;
    private final GameCamera  gameCamera;

    public TileRaycaster(GameManager gameManager, GameCamera gameCamera) {
        this.gameManager = gameManager;
        this.gameCamera  = gameCamera;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) return false;

        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        gameCamera.getCamera().unproject(worldPos);

        int halfW = ViewSettings.ISO_TILE_WIDTH / 2;
        int halfH = ViewSettings.ISO_TILE_H / 2;

        float dx = worldPos.x - gameCamera.getGridOriginX();
        float dy = worldPos.y - gameCamera.getGridOriginY();

        int col = (int) Math.floor((dx / halfW - dy / halfH) / 2);
        int row = (int) Math.floor((-dy / halfH - dx / halfW) / 2);

        Tile tile = gameManager.getGrid().getTileAt(row, col);
        if (tile == null) return false;

        ToolType activeTool = gameManager.getActiveTool();
        if(activeTool == ToolType.NONE){
            return false;
        }

        switch(activeTool){
            case BUILD_ROAD    -> gameManager.getPlayerController().addCommand(new BuildRoadCommand(tile, gameManager));
            case DEMOLISH_ROAD -> gameManager.getPlayerController().addCommand(new DemolishRoadCommand(tile, gameManager));
        }

        return true;
    }
}