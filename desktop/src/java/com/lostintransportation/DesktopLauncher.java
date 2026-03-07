package com.lostintransportation;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Lost in Transportation");
        config.setWindowedMode(1280, 720);
        config.setForegroundFPS(30);
        new Lwjgl3Application(new LostInTransportationApp(), config);
    }
}
