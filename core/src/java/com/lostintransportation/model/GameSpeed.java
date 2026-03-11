package com.lostintransportation.model;

public enum GameSpeed {
    PAUSED(-1),
    NORMAL(1),
    FAST(2),
    ULTRAFAST(4);

    public final int speed;
    
    GameSpeed(int speed) {
        this.speed = speed;
    }
}
