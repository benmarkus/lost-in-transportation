package com.lostintransportation;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.view.GameScreen;
import com.lostintransportation.view.MainMenuScreen;
import com.lostintransportation.services.SaveGameService;

public class LostInTransportationApp extends Game
{
    private final Logger logger = new Logger(GameManager.class.getSimpleName(), Logger.INFO);
    private final SaveGameService saveGameService = new SaveGameService();

    @Override
    public void create() {
        goToMainMenu();
    }

    private void goToGame() {
        setScreen(new GameScreen(this::goToMainMenu, logger, saveGameService, null));
    }

    private void goToLatestSave() {
        saveGameService.loadLatest().ifPresent(state ->
            setScreen(new GameScreen(this::goToMainMenu, logger, saveGameService, state))
        );
    }

    private void goToMainMenu() {
        setScreen(new MainMenuScreen(this::goToGame, this::goToLatestSave));
    }
}
