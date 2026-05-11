package com.lostintransportation;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.services.persistence.PersistenceService;
import com.lostintransportation.view.GameScreen;
import com.lostintransportation.view.LoadSaveScreen;
import com.lostintransportation.view.MainMenuScreen;

public class LostInTransportationApp extends Game
{
    private final Logger logger = new Logger(GameManager.class.getSimpleName(), Logger.INFO);

    @Override
    public void create() {
        goToMainMenu();
    }

    private void goToGame(String playerName) {
        setScreen(new GameScreen(this::goToMainMenu, logger, playerName));
    }

    private void goToLoadSave() {
        setScreen(new LoadSaveScreen(
            path -> PersistenceService.load(path).ifPresent(
                state -> setScreen(new GameScreen(this::goToMainMenu, logger, state))
            ),
            this::goToMainMenu
        ));
    }

    private void goToMainMenu() {
        setScreen(new MainMenuScreen(this::goToGame, this::goToLoadSave));
    }
}
