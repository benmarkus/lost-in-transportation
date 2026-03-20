package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.model.interfaces.Selectable;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Station;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.view.components.FontLoader;

/**
 * HUD widget that displays information about the selected object or game state.
 * Takes up approximately 45% of the game window height and is positioned above
 * the date widget.
 * <p>
 * Must be {@link #dispose() disposed} to release the background texture and
 * font.
 * </p>
 */
public class InfoBoxWidget extends Table implements Disposable {
    private final GameManager gameManager;
    private final Texture bgTexture;
    private final Label infoLabel;
    private Selectable selectedObject;

    private float prefWidth;
    private float prefHeight;

    /**
     * Creates the info box widget with 45% of window height.
     *
     * @param gameManager the game manager used to poll game state
     */
    public InfoBoxWidget(GameManager gameManager) {
        this.gameManager = gameManager;
        this.prefWidth = Gdx.graphics.getWidth() * 0.30f;
        this.prefHeight = Gdx.graphics.getHeight() * 0.45f;

        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = FontLoader.getFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);
        infoLabel = new Label("", labelStyle);
        infoLabel.setAlignment(Align.topLeft);
        infoLabel.setWrap(true);
        top().left();
        add(infoLabel).grow().pad(12f).left().top();
    }

    public void setSelectedObject(Selectable selectedObject) {
        this.selectedObject = selectedObject;
    }

    @Override
    public float getPrefWidth() {
        prefWidth = Gdx.graphics.getWidth() * 0.25f;
        return prefWidth;
    }

    @Override
    public float getPrefHeight() {
        prefHeight = Gdx.graphics.getHeight() * 0.45f;
        return prefHeight;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        // Update size dynamically based on window size changes
        setWidth(prefWidth);
        setHeight(prefHeight);
        // Update the info display based on the selected object
        switch (selectedObject) {
            case null                    -> showDefaultInfo();
            case Tile tile               -> showInfoTile(tile);
            case Station station         -> showInfoStation(station);
            case Vehicle vehicle         -> showInfoVehicle(vehicle);
            default                      -> showDefaultInfo();
        }
    }

    public void showDefaultInfo() {
        int totalIncome = gameManager.getPlayerController().getTotalIncome();
        int totalMaintenanceCost = gameManager.getPlayerController().getTotalMaintenanceCost();
        double tickIncome = totalIncome / (double) GameSettings.TICKS_PER_MONTH;
        double tickMaintenanceCost = totalMaintenanceCost / (double) GameSettings.TICKS_PER_MONTH;
        infoLabel.setText(String.format(
            "Monthly income: %d\n\n" +
            "Monthly maintenance cost: %d\n\n" +
            "Current income: %.2f\n\n" +
            "Current maintenance cost: %.2f",
            totalIncome,
            totalMaintenanceCost,
            tickIncome,
            tickMaintenanceCost
        ));
    }

    public void showInfoTile(Tile selected) {
        // TODO: Implement detailed info display for tiles, including surface type and
        // structure if present
    }

    public void showInfoStation(Station selected) {
        // TODO: Implement detailed info display for stations, including maintenance
        // cost and current vehicle if present
    }

    public void showInfoVehicle(Vehicle selected) {
        // TODO: Implement detailed info display for vehicles, including type, speed,
        // maintenance cost, and current station if applicable
    }

    /** Releases the background texture from GPU memory. */
    @Override
    public void dispose() {
        bgTexture.dispose();
    }
}
