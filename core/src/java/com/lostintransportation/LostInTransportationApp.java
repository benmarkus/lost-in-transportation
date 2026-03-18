package com.lostintransportation;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.view.GameScreen;
import com.lostintransportation.view.MainMenuScreen;

public class LostInTransportationApp extends Game
{
    private final Logger logger = new Logger(GameManager.class.getSimpleName(), Logger.INFO);

public class LostInTransportationApp extends Game
{
    @Override
    public void create() {
        setScreen(new MainMenuScreen(this::goToGame));
    }

    private void goToGame() {
        setScreen(new GameScreen(this::goToMainMenu, logger));
    }

    private void goToMainMenu() {
        setScreen(new MainMenuScreen(this::goToGame));
    }
}
