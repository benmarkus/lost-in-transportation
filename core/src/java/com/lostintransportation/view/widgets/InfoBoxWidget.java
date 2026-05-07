package com.lostintransportation.view.widgets;

import java.util.function.Consumer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.vehicles.Vehicle;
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

    private final Texture bgTexture;
    private final Texture tabActiveTexture;
    private final Texture tabInactiveTexture;
    private final TextButton infoTabButton;
    private final TextButton vehiclesTabButton;
    private final TextButton.TextButtonStyle activeTabStyle;
    private final TextButton.TextButtonStyle inactiveTabStyle;
    private final InfoPanel infoPanel;
    private final VehicleManagementPanel vehiclePanel;
    private int currentPage = 0;

    private float prefWidth;
    private float prefHeight;

    /**
     * Creates the info box widget with 45% of window height.
     *
     * @param stateView the query interface used to poll game state
     * @param gateway   the command interface used to dispatch player actions
     * @param onFailure callback invoked with a reason string when a command fails
     */
    public InfoBoxWidget(QueryInterfaceProvider stateView, CommandInterfaceProvider gateway, Consumer<String> onFailure) {
        this.prefWidth = Gdx.graphics.getWidth() * 0.30f;
        this.prefHeight = Gdx.graphics.getHeight() * 0.45f;

        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        Pixmap tabActivePm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        tabActivePm.setColor(1f, 1f, 1f, 0.28f);
        tabActivePm.fill();
        tabActiveTexture = new Texture(tabActivePm);
        tabActivePm.dispose();

        Pixmap tabInactivePm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        tabInactivePm.setColor(1f, 1f, 1f, 0.08f);
        tabInactivePm.fill();
        tabInactiveTexture = new Texture(tabInactivePm);
        tabInactivePm.dispose();

        activeTabStyle = new TextButton.TextButtonStyle();
        activeTabStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);
        activeTabStyle.up = new TextureRegionDrawable(new TextureRegion(tabActiveTexture));

        inactiveTabStyle = new TextButton.TextButtonStyle();
        inactiveTabStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.GRAY);
        inactiveTabStyle.up = new TextureRegionDrawable(new TextureRegion(tabInactiveTexture));

        infoTabButton = new TextButton("InfoBox", activeTabStyle);
        vehiclesTabButton = new TextButton("Manage Vehicles", inactiveTabStyle);

        infoTabButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setPage(0);
            }
        });
        vehiclesTabButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setPage(1);
            }
        });

        Table tabRow = new Table();
        tabRow.left();
        infoTabButton.pad(6f, 14f, 6f, 14f);
        vehiclesTabButton.pad(6f, 14f, 6f, 14f);
        tabRow.add(infoTabButton).padRight(4f);
        tabRow.add(vehiclesTabButton);

        infoPanel = new InfoPanel(stateView);
        vehiclePanel = new VehicleManagementPanel(stateView, gateway, onFailure);
        vehiclePanel.setVisible(false);

        Stack pageStack = new Stack();
        pageStack.add(infoPanel);
        pageStack.add(vehiclePanel);

        top().left();
        add(tabRow).growX().pad(4f, 8f, 0f, 8f).row();
        add(pageStack).grow().pad(4f, 12f, 12f, 12f).left().top();
    }

    public void setSelectedObject(Tile selectedTile) {
        infoPanel.setSelectedTile(selectedTile);
    }

    public Tile getSelectedObject() {
        return infoPanel.getSelectedTile();
    }

    @Override
    public float getPrefWidth() {
        prefWidth = Gdx.graphics.getWidth() * 0.23f;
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
        setSize(getPrefWidth(), getPrefHeight());
        if (currentPage == 1) {
            vehiclePanel.update();
        } else {
            infoPanel.update();
        }
    }

    private void setPage(int page) {
        currentPage = page;
        infoPanel.setVisible(page == 0);
        vehiclePanel.setVisible(page == 1);
        infoTabButton.setStyle(page == 0 ? activeTabStyle : inactiveTabStyle);
        vehiclesTabButton.setStyle(page == 1 ? activeTabStyle : inactiveTabStyle);
    }

    public void invalidateVehicleList() {
        vehiclePanel.invalidateVehicleList();
    }

    public void setRouteAssignmentStarter(Consumer<Vehicle> routeAssignmentStarter) {
        vehiclePanel.setRouteAssignmentStarter(routeAssignmentStarter);
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
        tabActiveTexture.dispose();
        tabInactiveTexture.dispose();
        infoPanel.dispose();
        vehiclePanel.dispose();
    }
}
