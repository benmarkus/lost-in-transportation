package com.lostintransportation;

import com.badlogic.gdx.Game;
import com.lostintransportation.view.GameScreen;
import com.lostintransportation.view.MainMenuScreen;

public class LostInTransportationApp extends Game
{
    @Override
    public void create() {
        setScreen(new MainMenuScreen(this::goToGame));
    }

    private void goToGame() {
        setScreen(new GameScreen(this::goToMainMenu));
    }

    private void goToMainMenu() {
        setScreen(new MainMenuScreen(this::goToGame));
    }
}
