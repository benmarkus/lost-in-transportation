package com.lostintransportation.view.widgets;

import java.util.Set;
import java.util.Map;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.commands.UpgradeVehicleCommand;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Describable;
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
    private final QueryInterfaceProvider stateView;
    private final CommandInterfaceProvider gateway;
    private Consumer<Vehicle> routeAssignmentStarter;
    private final Consumer<String> onFailure;
    private final Texture bgTexture;
    private final Texture scrollBarTexture;
    private final Texture scrollKnobTexture;
    private final Label infoLabel;
    private final Table contentTable;
    private final ScrollPane infoScrollPane;
    private Tile selectedTile;
    private boolean scrollResetRequested;

    private float prefWidth;
    private float prefHeight;

    private int currentPage = 0;
    private Texture tabActiveTexture;
    private Texture tabInactiveTexture;
    private TextButton infoTabButton;
    private TextButton vehiclesTabButton;
    private TextButton.TextButtonStyle activeTabStyle;
    private TextButton.TextButtonStyle inactiveTabStyle;
    private TextButton.TextButtonStyle upgradeButtonStyle;
    private Label.LabelStyle vehicleLabelStyle;
    private Table vehicleContentTable;
    private ScrollPane vehicleScrollPane;
    private int vehicleListHash = Integer.MIN_VALUE;

    /**
     * Creates the info box widget with 45% of window height.
     *
     * @param gameManager the game manager used to poll game state
     */
    public InfoBoxWidget(QueryInterfaceProvider stateView, CommandInterfaceProvider gateway, Consumer<String> onFailure) {
        this.stateView = stateView;
        this.gateway = gateway;
        this.onFailure = onFailure;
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
        infoLabel = new Label("", labelStyle);
        infoLabel.setAlignment(Align.topLeft);
        infoLabel.setWrap(false);

        ScrollPane.ScrollPaneStyle scrollPaneStyle = new ScrollPane.ScrollPaneStyle();
        scrollPaneStyle.hScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.hScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));
        scrollPaneStyle.vScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.vScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));

        contentTable = new Table();
        contentTable.top().left();
        contentTable.add(infoLabel).left().top();

        infoScrollPane = new ScrollPane(contentTable, scrollPaneStyle);
        infoScrollPane.setFadeScrollBars(false);
        infoScrollPane.setOverscroll(false, false);
        infoScrollPane.setFlickScroll(true);
        infoScrollPane.setScrollingDisabled(false, false);

        activeTabStyle = new TextButton.TextButtonStyle();
        activeTabStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);
        activeTabStyle.up = new TextureRegionDrawable(new TextureRegion(tabActiveTexture));

        inactiveTabStyle = new TextButton.TextButtonStyle();
        inactiveTabStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.GRAY);
        inactiveTabStyle.up = new TextureRegionDrawable(new TextureRegion(tabInactiveTexture));

        upgradeButtonStyle = new TextButton.TextButtonStyle();
        upgradeButtonStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE - 2, Color.WHITE);
        upgradeButtonStyle.up = new TextureRegionDrawable(new TextureRegion(tabInactiveTexture));
        upgradeButtonStyle.down = new TextureRegionDrawable(new TextureRegion(tabActiveTexture));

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

        vehicleLabelStyle = new Label.LabelStyle();
        vehicleLabelStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);

        vehicleContentTable = new Table();
        vehicleContentTable.top().left();

        vehicleScrollPane = new ScrollPane(vehicleContentTable, scrollPaneStyle);
        vehicleScrollPane.setFadeScrollBars(false);
        vehicleScrollPane.setOverscroll(false, false);
        vehicleScrollPane.setFlickScroll(true);
        vehicleScrollPane.setScrollingDisabled(false, false);
        vehicleScrollPane.setVisible(false);

        Table tabRow = new Table();
        tabRow.left();
        infoTabButton.pad(6f, 14f, 6f, 14f);
        vehiclesTabButton.pad(6f, 14f, 6f, 14f);
        tabRow.add(infoTabButton).padRight(4f);
        tabRow.add(vehiclesTabButton);

        Stack pageStack = new Stack();
        pageStack.add(infoScrollPane);
        pageStack.add(vehicleScrollPane);

        top().left();
        add(tabRow).growX().pad(4f, 8f, 0f, 8f).row();
        add(pageStack).grow().pad(4f, 12f, 12f, 12f).left().top();
    }

    public void setSelectedObject(Tile selectedTile) {
        if (this.selectedTile != selectedTile) {
            this.selectedTile = selectedTile;
            scrollResetRequested = true;
        }
    }

    public Tile getSelectedObject() {
        return selectedTile;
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

        // Update size dynamically based on window size changes
        setSize(getPrefWidth(), getPrefHeight());

        // Update the info display based on current page and selected object
        if (currentPage == 1) {
            showVehicleManagement();
        } else if (selectedTile == null) {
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

        if (scrollResetRequested) {
            resetScrollPosition();
            scrollResetRequested = false;
        }
    }

    private void showDefaultInfo() {
        infoLabel.setText(renderAttributes(List.<Describable.Attribute>of(
            new Describable.Attribute("Monthly income", stateView.getTotalIncome().toString()),
            new Describable.Attribute("Monthly maintenance", stateView.getTotalMaintenanceCost().toString()),
            new Describable.Attribute("Tick income", stateView.getTickIncome().toString()),
            new Describable.Attribute("Tick maintenance", stateView.getTickMaintenanceCost().toString())
        )));
    }

    private void showInfoBarren(SurfaceType surfaceType) {
        infoLabel.setText("Barren land with no structures.\n\nSurface type: " + surfaceType);
    }

    private void showInfoForest(Forest selected) {
        infoLabel.setText("Forest\nLevel " + selected.getLevel() + "\n\nA natural forest area that can spread and grow over time.");
    }

    private void showInfoRoad(Road selected) {
        infoLabel.setText(renderAttributes(selected.describe()));

        if (selected.hasStation()) {
            showInfoStation(selected.getStation());
        } else {
            appendInfoText("\n\nRoad with no station.");
        }

        if (selected.getLeftVehicle() != null) {
            appendInfoText("\n\nLeft lane:");
            showInfoVehicle(selected.getLeftVehicle());
        }
        else {
            appendInfoText("\n\nLeft lane is empty.");
        }

        if (selected.getRightVehicle() != null) {
            appendInfoText("\n\nRight lane:");
            showInfoVehicle(selected.getRightVehicle());
        }
        else {
            appendInfoText("\n\nRight lane is empty.");
        }

        appendInfoText("\n\n" + selected.getVehiclesWaitingCount() + " vehicle(s) waiting to enter the road.");
    }

    private void showInfoEconomySite(EconomySite selected) {
        infoLabel.setText(renderAttributes(stateView.getEconomySiteAttributes(selected)));
    }

    private void appendInfoText(String s) {
        infoLabel.setText(infoLabel.getText().toString() + s);
    }

    private String renderAttributes(List<Describable.Attribute> attributes) {
        StringBuilder sb = new StringBuilder();
        for (Describable.Attribute attr : attributes) {
            sb.append(attr.name()).append(": ").append(attr.value()).append("\n");
        }
        return sb.toString().stripTrailing();
    }

    private void resetScrollPosition() {
        contentTable.invalidateHierarchy();
        infoScrollPane.invalidateHierarchy();
        infoScrollPane.layout();
        infoScrollPane.setScrollPercentX(0f);
        infoScrollPane.setScrollPercentY(0f);
        infoScrollPane.updateVisualScroll();
    }

    private void setPage(int page) {
        currentPage = page;
        infoScrollPane.setVisible(page == 0);
        vehicleScrollPane.setVisible(page == 1);
        infoTabButton.setStyle(page == 0 ? activeTabStyle : inactiveTabStyle);
        vehiclesTabButton.setStyle(page == 1 ? activeTabStyle : inactiveTabStyle);
    }

    private void showVehicleManagement() {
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
                    if (upgradeButton.isDisabled()) {
                        return;
                    }
                    CommandResult result = gateway.dispatch(new UpgradeVehicleCommand(v));
                    if (result instanceof CommandResult.Failure f) onFailure.accept(f.reason());
                    vehicleListHash = Integer.MIN_VALUE;
                }
            });

            routeButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (routeAssignmentStarter == null) {
                        return;
                    }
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

    private int calculateVehicleListHash(List<Vehicle> vehicles) {
        int hash = 1;
        hash = 31 * hash + stateView.getPlayerCapital().hashCode();
        for (Vehicle v : vehicles) {
            hash = 31 * hash + v.getId().hashCode();
            hash = 31 * hash + v.getMaintenanceCost().hashCode();
            hash = 31 * hash + v.getSpeed();
            hash = 31 * hash + v.getLevel();
            hash = 31 * hash + routeSignature(v.getRoute()).hashCode();
            hash = 31 * hash + routeSignature(v.getPendingRoute()).hashCode();
        }
        return hash;
    }

    private String showRoute(Route route) {
        if (route == null || route.size() == 0) {
            return "none";
        }
        return route.size() + " stops";
    }

    private String routeSignature(Route route) {
        if (route == null || route.size() == 0) {
            return "-";
        }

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

    private void showInfoStation(Station selected) {
        appendInfoText("\n\n" + renderAttributes(selected.describe()));

        if (selected.getCurrentVehicle() != null) {
            appendInfoText("\n\nVehicle currently at the station:");
            showInfoVehicle(selected.getCurrentVehicle());
        }
        else {
            appendInfoText("\n\nNo vehicle currently at the station.");
        }
    }

    private void showInfoVehicle(Vehicle selected) {
        appendInfoText("\n" + renderAttributes(selected.describe()));
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
        scrollBarTexture.dispose();
        scrollKnobTexture.dispose();
        tabActiveTexture.dispose();
        tabInactiveTexture.dispose();
    }

    public void invalidateVehicleList() {
        vehicleListHash = Integer.MIN_VALUE;
    }

    public void setRouteAssignmentStarter(Consumer<Vehicle> routeAssignmentStarter) {
        this.routeAssignmentStarter = routeAssignmentStarter;
    }
}
