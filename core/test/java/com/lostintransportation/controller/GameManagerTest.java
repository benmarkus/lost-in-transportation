package com.lostintransportation.controller;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.commands.BuildRoadCommand;
import com.lostintransportation.commands.SetGameSpeedCommand;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.types.MoneyAmount;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void startFromLoadedGame_throwsOnNullState() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            assertThrows(NullPointerException.class, () -> manager.startFromLoadedGame(null));
        } finally {
            manager.dispose();
        }
    }

    @Test
    void playerQueryMethods_returnConsistentValuesAfterStart() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            manager.startNewGame(new int[][]{
                {0, 0},
                {0, 0}
            });

            assertNotNull(manager.getPlayerName());
            assertFalse(manager.getPlayerName().isBlank());
            assertNotNull(manager.getPlayerCapital());
            assertNotNull(manager.getTotalIncome());
            assertNotNull(manager.getTotalMaintenanceCost());
            assertNotNull(manager.getTickIncome());
            assertNotNull(manager.getTickMaintenanceCost());
            assertTrue(manager.getOwnedAssetCount() >= 0);
            assertTrue(manager.canAfford(MoneyAmount.zero()));
            assertNotNull(manager.getVehicles());
        } finally {
            manager.dispose();
        }
    }

    @Test
    void getEconomySiteAttributes_returnsPopulationAndSectionAttributesForCity() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            manager.startNewGame(new int[][]{
                {2, 2, 2, 0},
                {2, 2, 2, 0},
                {2, 2, 2, 0},
                {0, 0, 0, 0}
            });

            EconomySite city = (EconomySite) manager.getGrid().getTileAt(0, 0).getStructure();
            List<Describable.Attribute> attributes = manager.getEconomySiteAttributes(city);

            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Site") && a.value().contains(city.getName())));
            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Population")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().startsWith("Input")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().startsWith("Output")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().startsWith("Production")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().startsWith("Consumption")));
        } finally {
            manager.dispose();
        }
    }

    @Test
    void getEconomySiteAttributes_returnsNoneSectionsWhenSiteHasNoTiles() {
        GameManager manager = new GameManager(new Logger("test", Logger.NONE));
        try {
            manager.startNewGame(new int[][]{
                {0, 0},
                {0, 0}
            });

            EconomySite detachedSite = new City("Detached");
            List<Describable.Attribute> attributes = manager.getEconomySiteAttributes(detachedSite);

            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Site") && a.value().contains("Detached")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Input storage") && a.value().equals("none")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Output storage") && a.value().equals("none")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Production") && a.value().equals("none")));
            assertTrue(attributes.stream().anyMatch(a -> a.name().equals("Consumption") && a.value().equals("none")));
        } finally {
            manager.dispose();
        }
    }
}
