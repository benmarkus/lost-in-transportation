package com.lostintransportation.controller;

import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.services.GameTickScheduler;

public class GameManager 
{
    private GameSpeed gameSpeed;
    private GameTickScheduler gameTickScheduler = new GameTickScheduler(this);

    public GameManager() {
        this.gameSpeed = GameSpeed.PAUSED;
    }

    public boolean tick() {
        return true;
    }

    public GameSpeed getGameSpeed() {
        return this.gameSpeed;
    }
}
