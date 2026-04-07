package com.lostintransportation;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.services.PersistenceService;
import com.lostintransportation.view.GameScreen;
import com.lostintransportation.view.MainMenuScreen;

public class LostInTransportationApp extends Game
{
    private final Logger logger = new Logger(GameManager.class.getSimpleName(), Logger.INFO);

    @Override
    public void create() {
        goToMainMenu();
    }

    private void goToGame() {
        setScreen(new GameScreen(this::goToMainMenu, logger, null));
    }

    private void goToLatestSave() {
        PersistenceService.loadLatest().ifPresent(state ->
            setScreen(new GameScreen(this::goToMainMenu, logger, state))
        );
    }

    private void goToMainMenu() {
        setScreen(new MainMenuScreen(this::goToGame, this::goToLatestSave));
    }
}
