package com.lostintransportation.view.widgets;

import java.util.List;
import java.util.function.Consumer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.gateway.commands.UpgradeVehicleCommand;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.view.components.FontLoader;

/**
 * Sub-panel of {@link InfoBoxWidget} that displays and manages the vehicle list.
 */
class VehicleManagementPanel extends Table implements Disposable {

    private final QueryInterfaceProvider stateView;
    private final CommandInterfaceProvider gateway;
    private final Consumer<String> onFailure;
    private Consumer<Vehicle> routeAssignmentStarter;

    private final Texture scrollBarTexture;
    private final Texture scrollKnobTexture;
    private final Texture buttonActiveTexture;
    private final Texture buttonInactiveTexture;

    private final Label.LabelStyle vehicleLabelStyle;
    private final TextButton.TextButtonStyle upgradeButtonStyle;
    private final Table vehicleContentTable;

    private int vehicleListHash = Integer.MIN_VALUE;

    VehicleManagementPanel(QueryInterfaceProvider stateView, CommandInterfaceProvider gateway, Consumer<String> onFailure) {
        this.stateView = stateView;
        this.gateway = gateway;
        this.onFailure = onFailure;

        Pixmap scrollBarPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        scrollBarPixmap.setColor(1f, 1f, 1f, 0.18f);
        scrollBarPixmap.fill();
        scrollBarTexture = new Texture(scrollBarPixmap);
        scrollBarPixmap.dispose();

        Pixmap scrollKnobPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        scrollKnobPixmap.setColor(1f, 1f, 1f, 0.55f);
        scrollKnobPixmap.fill();
        scrollKnobTexture = new Texture(scrollKnobPixmap);
        scrollKnobPixmap.dispose();

        Pixmap buttonActivePm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        buttonActivePm.setColor(1f, 1f, 1f, 0.28f);
        buttonActivePm.fill();
        buttonActiveTexture = new Texture(buttonActivePm);
        buttonActivePm.dispose();

        Pixmap buttonInactivePm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        buttonInactivePm.setColor(1f, 1f, 1f, 0.08f);
        buttonInactivePm.fill();
        buttonInactiveTexture = new Texture(buttonInactivePm);
        buttonInactivePm.dispose();

        ScrollPane.ScrollPaneStyle scrollPaneStyle = new ScrollPane.ScrollPaneStyle();
        scrollPaneStyle.hScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.hScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));
        scrollPaneStyle.vScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.vScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));

        vehicleLabelStyle = new Label.LabelStyle();
        vehicleLabelStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);

        upgradeButtonStyle = new TextButton.TextButtonStyle();
        upgradeButtonStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE - 2, Color.WHITE);
        upgradeButtonStyle.up = new TextureRegionDrawable(new TextureRegion(buttonInactiveTexture));
        upgradeButtonStyle.down = new TextureRegionDrawable(new TextureRegion(buttonActiveTexture));

        vehicleContentTable = new Table();
        vehicleContentTable.top().left();

        ScrollPane vehicleScrollPane = new ScrollPane(vehicleContentTable, scrollPaneStyle);
        vehicleScrollPane.setFadeScrollBars(false);
        vehicleScrollPane.setOverscroll(false, false);
        vehicleScrollPane.setFlickScroll(true);
        vehicleScrollPane.setScrollingDisabled(false, false);

        add(vehicleScrollPane).grow();
    }

    void update() {
        List<Vehicle> vehicles = stateView.getVehicles();
        int currentHash = calculateVehicleListHash(vehicles);
        if (currentHash == vehicleListHash) {
            return;
        }
        vehicleListHash = currentHash;
        vehicleContentTable.clearChildren();

        if (vehicles.isEmpty()) {
            Label emptyLabel = new Label("No vehicles owned.", vehicleLabelStyle);
            emptyLabel.setAlignment(Align.topLeft);
            vehicleContentTable.add(emptyLabel).left().top();
            return;
        }

        for (Vehicle v : vehicles) {
            Table row = new Table();
            row.left();

            Label vehicleInfoLabel = new Label(renderAttributes(v.describe()), vehicleLabelStyle);
            vehicleInfoLabel.setAlignment(Align.topLeft);
            TextButton upgradeButton = new TextButton("Upgrade", upgradeButtonStyle);
            TextButton routeButton = new TextButton("Route", upgradeButtonStyle);
            upgradeButton.pad(4f, 10f, 4f, 10f);
            routeButton.pad(4f, 10f, 4f, 10f);
            upgradeButton.setDisabled(!stateView.canAfford(v.getUpgradeCost()));

            upgradeButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (upgradeButton.isDisabled()) return;
                    CommandResult result = gateway.dispatch(new UpgradeVehicleCommand(v));
                    if (result instanceof CommandResult.Failure f) onFailure.accept(f.reason());
                    vehicleListHash = Integer.MIN_VALUE;
                }
            });

            routeButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (routeAssignmentStarter == null) return;
                    routeAssignmentStarter.accept(v);
                }
            });

            Table actions = new Table();
            actions.right();
            actions.add(upgradeButton).padBottom(4f).row();
            actions.add(routeButton);

            row.add(vehicleInfoLabel).left().expandX().fillX().padRight(10f);
            row.add(actions).right();
            vehicleContentTable.add(row).growX().padBottom(8f).row();
        }
    }

    void invalidateVehicleList() {
        vehicleListHash = Integer.MIN_VALUE;
    }

    void setRouteAssignmentStarter(Consumer<Vehicle> starter) {
        this.routeAssignmentStarter = starter;
    }

    private int calculateVehicleListHash(List<Vehicle> vehicles) {
        int hash = 1;
        hash = 31 * hash + stateView.getPlayerCapital().hashCode();
        for (Vehicle v : vehicles) {
            hash = 31 * hash + v.getId().hashCode();
            hash = 31 * hash + v.getMaintenanceCost().hashCode();
            hash = 31 * hash + v.getSpeed().hashCode();
            hash = 31 * hash + v.getLevel().getCurrent();
            hash = 31 * hash + routeSignature(v.getRoute()).hashCode();
            hash = 31 * hash + routeSignature(v.getPendingRoute()).hashCode();
        }
        return hash;
    }

    private String routeSignature(Route route) {
        if (route == null || route.size() == 0) return "-";
        StringBuilder sb = new StringBuilder();
        route.getStations().forEach(station -> {
            if (station == null || station.getId() == null) {
                sb.append("null;");
            } else {
                sb.append(station.getId()).append(';');
            }
        });
        return sb.toString();
    }

    private String renderAttributes(List<Describable.Attribute> attributes) {
        StringBuilder sb = new StringBuilder();
        for (Describable.Attribute attr : attributes) {
            sb.append(attr.name()).append(": ").append(attr.value()).append("\n");
        }
        return sb.toString().stripTrailing();
    }

    @Override
    public void dispose() {
        scrollBarTexture.dispose();
        scrollKnobTexture.dispose();
        buttonActiveTexture.dispose();
        buttonInactiveTexture.dispose();
    }
}
