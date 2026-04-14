package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.view.components.FontLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Widget used to edit a vehicle route by clicking stations on the map.
 */
public class RouteBoxWidget extends Table implements Disposable {

    private final Texture bgTexture;
    private final Texture tabActiveTexture;
    private final Texture tabInactiveTexture;

    private final TextButton.TextButtonStyle buttonStyle;
    private final Label titleLabel;
    private final Label stationListLabel;
    private final ArrayList<Station> draftStations = new ArrayList<>();
    private float prefWidth;
    private float prefHeight;

    private Vehicle targetVehicle;
    private BiConsumer<Vehicle, List<Station>> onFinish;
    private Runnable onCancel;

    public RouteBoxWidget() {
        this.prefWidth = Gdx.graphics.getWidth() * 0.23f;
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

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);

        titleLabel = new Label("RouteBox", labelStyle);
        titleLabel.setAlignment(Align.left);

        stationListLabel = new Label("Pick stations by clicking on map.", labelStyle);
        stationListLabel.setAlignment(Align.topLeft);
        stationListLabel.setWrap(true);

        buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE - 2, Color.WHITE);
        buttonStyle.up = new TextureRegionDrawable(new TextureRegion(tabInactiveTexture));
        buttonStyle.down = new TextureRegionDrawable(new TextureRegion(tabActiveTexture));

        TextButton finishButton = new TextButton("Finish", buttonStyle);
        TextButton cancelButton = new TextButton("Cancel", buttonStyle);
        finishButton.pad(8f, 16f, 8f, 16f);
        cancelButton.pad(8f, 16f, 8f, 16f);

        finishButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!isEditing() || draftStations.isEmpty() || onFinish == null) {
                    return;
                }
                onFinish.accept(targetVehicle, new ArrayList<>(draftStations));
                clearEditingState();
            }
        });

        cancelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!isEditing()) {
                    return;
                }
                if (onCancel != null) {
                    onCancel.run();
                }
                clearEditingState();
            }
        });

        ScrollPane stationListPane = new ScrollPane(stationListLabel);
        stationListPane.setFadeScrollBars(false);
        stationListPane.setOverscroll(false, false);
        stationListPane.setFlickScroll(true);
        stationListPane.setScrollingDisabled(true, false);

        Table buttonRow = new Table();
        buttonRow.left();
        buttonRow.add(finishButton).padRight(10f);
        buttonRow.add(cancelButton);

        top().left();
        pad(8f);
        add(titleLabel).left().growX().row();
        add(stationListPane).grow().minHeight(90f).padTop(6f).row();
        add(buttonRow).left().padTop(6f);

        setVisible(false);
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
    }

    public void startRouteEdit(Vehicle vehicle) {
        this.targetVehicle = vehicle;
        this.draftStations.clear();
        updateText();
        setVisible(vehicle != null);
    }

    public void setOnFinish(BiConsumer<Vehicle, List<Station>> onFinish) {
        this.onFinish = onFinish;
    }

    public void setOnCancel(Runnable onCancel) {
        this.onCancel = onCancel;
    }

    public boolean isEditing() {
        return targetVehicle != null;
    }

    public boolean addStation(Station station) {
        if (!isEditing() || station == null) {
            return false;
        }

        if (!draftStations.isEmpty()) {
            Station last = draftStations.get(draftStations.size() - 1);
            if (last != null && last.getId() != null && last.getId().equals(station.getId())) {
                return false;
            }
        }

        draftStations.add(station);
        updateText();
        return true;
    }

    public void cancelEditing() {
        if (!isEditing()) {
            return;
        }
        if (onCancel != null) {
            onCancel.run();
        }
        clearEditingState();
    }

    private void clearEditingState() {
        targetVehicle = null;
        draftStations.clear();
        updateText();
        setVisible(false);
    }

    private void updateText() {
        if (!isEditing()) {
            titleLabel.setText("RouteBox");
            stationListLabel.setText("Pick stations by clicking on map.");
            return;
        }

        titleLabel.setText(String.format("RouteBox - %s-%s", targetVehicle.getType(), targetVehicle.getId().toString().substring(0, 4)));

        StringBuilder sb = new StringBuilder();
        sb.append("Current route:\n" + formatRoute(targetVehicle.getRoute()) + "\n");

        if (targetVehicle.hasPendingRoute()) {
            sb.append("\nPending route (activates after current loop):\n" + formatRoute(targetVehicle.getPendingRoute()) + "\n");
        }

        if (draftStations.isEmpty()) {
            sb.append("\nPick stations by clicking on map to create a new route.");
            stationListLabel.setText(sb.toString());
            return;
        }

        sb.append("\nNew route draft:\n");
        for (int i = 0; i < draftStations.size(); i++) {
            Station station = draftStations.get(i);
            sb.append((i + 1))
                .append(". Station - ")
                .append(station.getId().toString(), 0, 4)
                .append("\n");
        }
        stationListLabel.setText(sb.toString());
    }

    private String formatRoute(Route route) {
        if (route == null || route.size() == 0) {
            return "No active route.";
        }

        StringBuilder sb = new StringBuilder();
        List<Station> stations = route.getStations();
        for (int i = 0; i < stations.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(stationShortId(stations.get(i)));
        }
        return sb.toString();
    }

    private String stationShortId(Station station) {
        if (station == null || station.getId() == null) {
            return "????";
        }
        String value = station.getId().toString();
        return value.substring(0, Math.min(4, value.length()));
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
        tabActiveTexture.dispose();
        tabInactiveTexture.dispose();
    }
}
