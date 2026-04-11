package com.lostintransportation.controller;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.commands.BuildRoadCommand;
import com.lostintransportation.commands.SetGameSpeedCommand;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.CommandResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameManagerTest {

    @Test
    void tick_returnsFalseWhenGameIsNotInitialized() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            assertFalse(manager.tick());
        } finally {
            manager.dispose();
        }
    }

    @Test
    void startNewGame_initializesStateAndTickAdvances() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            manager.startNewGame(new int[][]{
                {0, 0},
                {0, 0}
            });

            assertNotNull(manager.getGrid());
            assertEquals(GameSpeed.NORMAL, manager.getGameSpeed());

            boolean ticked = manager.tick();
            assertTrue(ticked);
            assertEquals(1, manager.getGameState().getTickCount());
            assertFalse(manager.getCurrentDateInfo().isBlank());
        } finally {
            manager.dispose();
        }
    }

    @Test
    void commandGateway_dispatchesSetSpeedAndBuildRoadCommands() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            manager.startNewGame(new int[][]{
                {0, 0},
                {0, 0}
            });

            CommandResult speedResult = manager.getCommandGateway().dispatch(new SetGameSpeedCommand(GameSpeed.FAST));
            assertInstanceOf(CommandResult.Success.class, speedResult);
            assertEquals(GameSpeed.FAST, manager.getGameSpeed());

            Tile targetTile = manager.getGrid().getTileAt(0, 0);
            CommandResult buildRoadResult = manager.getCommandGateway().dispatch(new BuildRoadCommand(targetTile));
            assertInstanceOf(CommandResult.Success.class, buildRoadResult);
            assertTrue(targetTile.hasRoad());
        } finally {
            manager.dispose();
        }
    }

    @Test
    void startFromLoadedGame_usesProvidedState() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        GameState loadedState = new GameState(new Player("Loaded"), new int[][]{
            {0, 0},
            {0, 0}
        });

        try {
            manager.startFromLoadedGame(loadedState);

            assertSame(loadedState, manager.getGameState());
            assertEquals(GameSpeed.NORMAL, manager.getGameSpeed());
            assertTrue(manager.tick());
            assertEquals(1, manager.getGameState().getTickCount());
        } finally {
            manager.dispose();
        }
    }
}
