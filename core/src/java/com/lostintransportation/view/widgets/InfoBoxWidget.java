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

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.economysites.EconomySite;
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
    private Tile selectedTile;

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

    public void setSelectedObject(Tile selectedTile) {
        this.selectedTile = selectedTile;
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
        if (selectedTile == null) {
            showDefaultInfo();
        } else {
            switch (selectedTile.getStructure()) {
            case Barren b         -> showInfoBarren(selectedTile.getSurfaceType());
            case Road r           -> showInfoRoad(r);
            case EconomySite e    -> showInfoEconomySite(e);
            case Forest f         -> showInfoForest(f);
            default               -> showDefaultInfo();
            }
        }
    }

    private void showDefaultInfo() {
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

    private void showInfoBarren(SurfaceType surfaceType) {
        infoLabel.setText("Barren land with no structures.\n\nSurface type: " + surfaceType);
    }
    
    private void showInfoForest(Forest selected) {
        infoLabel.setText("Forest\nLevel " + selected.getLevel() + ")\n\nA natural forest area that can spread and grow over time.");
    }

    private void showInfoRoad(Road selected) {
        infoLabel.setText("Road maintanenance cost: " + selected.getMaintenanceCost());

        if (selected.hasStation()) {
            showInfoStation(selected.getStation());
        } else {
            infoLabel.setText(infoLabel.getText() + "\n\nRoad with no station.");
        }

        if (selected.getLeftVehicle() != null) {
            infoLabel.setText(infoLabel.getText() + "\n\nLeft lane:");
            showInfoVehicle(selected.getLeftVehicle());
        }
        else {
            infoLabel.setText(infoLabel.getText() + "\n\nLeft lane is empty.");
        }

        if (selected.getRightVehicle() != null) {
            infoLabel.setText(infoLabel.getText() + "\n\nRight lane:");
            showInfoVehicle(selected.getRightVehicle());
        }
        else {
            infoLabel.setText(infoLabel.getText() + "\n\nRight lane is empty.");
        }

        infoLabel.setText(infoLabel.getText() + "\n\n" + selected.getVehiclesWaitingCount() + " vehicle(s) waiting to enter the road.");
    }
    
    private void showInfoEconomySite(EconomySite selected) {
        //TODO: Implement detailed info display for economy sites, including current income and maintenance cost
    }

    private void showInfoStation(Station selected) {
        infoLabel.setText(infoLabel.getText() + "\n\nStation maintanenance cost: " + selected.getMaintenanceCost());

        if (selected.getCurrentVehicle() != null) {
            infoLabel.setText(infoLabel.getText() + "\n\nVehicle currently at the station:");
            showInfoVehicle(selected.getCurrentVehicle());
        }
        else {
            infoLabel.setText(infoLabel.getText() + "\n\nNo vehicle currently at the station.");
        }
    }

    private void showInfoVehicle(Vehicle selected) {
        infoLabel.setText(infoLabel.getText() + "\n"+selected.getType()+"-"+selected.getId()+":\n speed: " + selected.getSpeed() + "\n maintanance cost: " + selected.getMaintananceCost() + "\n level: " + selected.getLevel() + "\n state: " + selected.getState());
    }

    /** Releases the background texture from GPU memory. */
    @Override
    public void dispose() {
        bgTexture.dispose();
    }
}
