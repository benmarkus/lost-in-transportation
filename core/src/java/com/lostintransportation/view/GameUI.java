package com.lostintransportation.view;

import java.util.List;
import java.util.Objects;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.gateway.commands.AssignVehicleRouteCommand;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.config.UIStringLiterals;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.view.audio.AudioDriver;
import com.lostintransportation.view.widgets.AudioSettingsWidget;
import com.lostintransportation.view.widgets.GameDateWidget;
import com.lostintransportation.view.widgets.GameOverDialog;
import com.lostintransportation.view.widgets.GameSpeedWidget;
import com.lostintransportation.view.widgets.InfoBoxWidget;
import com.lostintransportation.view.widgets.MinimapWidget;
import com.lostintransportation.view.widgets.RouteBoxWidget;
import com.lostintransportation.view.widgets.StatusBarWidget;
import com.lostintransportation.view.widgets.CommandFeedbackWidget;
import com.lostintransportation.view.widgets.ToolkitPanelBindings;
import com.lostintransportation.view.widgets.ToolkitPanelWidget;
import com.lostintransportation.view.widgets.TruckShopWidget;
import com.lostintransportation.view.components.FontLoader;
import com.lostintransportation.view.tools.BuildRoadTool;
import com.lostintransportation.view.tools.BuildStationTool;
import com.lostintransportation.view.tools.SelectTileTool;
import com.lostintransportation.view.tools.TileTool;

/**
 * Manages the in-game HUD overlay rendered on top of the game world.
 * <p>
 * Owns a {@link Stage} and populates it with UI widgets.
 * Must be {@link #dispose() disposed} when no longer needed to free GPU resources.
 * </p>
 */
public class GameUI implements Disposable
{
    private final Stage           stage;
    private final Array<Actor>    worldInputBlockers = new Array<>();
    private final Vector2         tmpStageCoords = new Vector2();
    private final Vector2         tmpLocalCoords = new Vector2();
    private final TileTool        defaultTool;
    private final TileTool        roadBuildTool;
    private final TileTool        stationBuildTool;
    private Texture               buttonTexture;
    private Texture               hudPixelTexture;

    private TileTool              activeTool;
    private AudioSettingsWidget   audioSettingsWidget;
    private GameSpeedWidget       speedWidget;
    private InfoBoxWidget         infoBoxWidget;
    private GameDateWidget        dateWidget;
    private StatusBarWidget       statusBarWidget;
    private ToolkitPanelWidget    toolkitPanelWidget;
    private MinimapWidget         minimapWidget;
    private CommandFeedbackWidget feedbackWidget;
    private RouteBoxWidget        routeBoxWidget;
    private TruckShopWidget       truckShopWidget;

    private final QueryInterfaceProvider   stateView;
    private final CommandInterfaceProvider  gateway;
    private final Runnable        onSave;

    /**
     * Constructs the UI and adds all widgets to the provided stage.
     *
     * @param stage     the Scene2D stage used for rendering UI elements
     * @param onClose   callback invoked when the user clicks the close button
     * @param stateView read-only game state used by display widgets
     * @param gateway   command gateway used by action widgets
     */
    public GameUI(Stage stage, Runnable onClose, Runnable onSave, QueryInterfaceProvider stateView, CommandInterfaceProvider gateway, GameCamera gameCamera, AudioDriver audioDriver) {
        this.stage       = stage;
        this.stateView   = stateView;
        this.gateway     = gateway;
        this.onSave      = onSave;
        this.defaultTool = new SelectTileTool(this::setSelectedTile);
        this.roadBuildTool = new BuildRoadTool(gateway, this::showCommandFailure);
        this.stationBuildTool = new BuildStationTool(gateway, this::showCommandFailure);
        this.activeTool = defaultTool;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(ViewSettings.HUD_CLOSE_BUTTON_COLOR);
        pixmap.fill();
        buttonTexture = new Texture(pixmap);

        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        hudPixelTexture = new Texture(pixmap);
        pixmap.dispose();

        initUiTop(onClose, audioDriver);
        initStatusBar();
        float speedBottomPad = statusBarWidget.getPrefHeight() + (ViewSettings.HUD_WIDGET_PAD * 2f);
        initTruckShop();
        initToolkitPanel(speedBottomPad);
        initSpeedWidget(speedBottomPad);
        initRightPanel(speedBottomPad);
        initMinimapWidget(gameCamera);
        initFeedbackWidget();
        installScrollFocusResetHandler();
    }

    /**
     * Returns the HUD stage that contains all UI actors.
     *
     * @return stage used for UI updates and rendering
     */
    public Stage getStage() { return stage; }

    /**
     * Registers an actor area that should block world tile selection when clicked.
     *
     * @param actor panel/button/widget actor to treat as a world-input blocker
     */
    public void addWorldInputBlocker(Actor actor) {
        if (actor == null) return;
        if (!worldInputBlockers.contains(actor, true)) {
            worldInputBlockers.add(actor);
        }
    }

    /**
     * Returns {@code true} if the given screen position hits any registered HUD blocker.
     *
     * @param screenX raw screen X from libGDX input (0 = left edge)
     * @param screenY raw screen Y from libGDX input (0 = top edge)
     */
    public boolean isUiHit(int screenX, int screenY) {
        stage.screenToStageCoordinates(tmpStageCoords.set(screenX, screenY));
        Actor hitActor = stage.hit(tmpStageCoords.x, tmpStageCoords.y, true);
        if (hitActor == null) {
            hitActor = stage.hit(tmpStageCoords.x, tmpStageCoords.y, false);
        }
        if (hitActor != null) {
            for (Actor blocker : worldInputBlockers) {
                if (blocker == null || !blocker.isVisible() || blocker.getStage() != stage) {
                    continue;
                }
                if (hitActor == blocker || hitActor.isDescendantOf(blocker)) {
                    return true;
                }
            }
        }
        for (Actor blocker : worldInputBlockers) {
            if (blocker == null || !blocker.isVisible() || blocker.getStage() != stage) {
                continue;
            }
            blocker.stageToLocalCoordinates(tmpLocalCoords.set(tmpStageCoords));
            if (tmpLocalCoords.x >= 0f
                && tmpLocalCoords.x <= blocker.getWidth()
                && tmpLocalCoords.y >= 0f
                && tmpLocalCoords.y <= blocker.getHeight()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Forwards the selected tile to the info panel.
     *
     * @param tile the tile to display; {@code null} resets to the default view
     */
    public void setSelectedTile(Tile tile) {
        infoBoxWidget.setSelectedObject(tile);
    }

    /**
     * Returns the currently selected tile.
     *
     * @return the selected tile, or {@code null} if none is selected
     */
    public Tile getSelectedTile() {
        return infoBoxWidget.getSelectedObject();
    }

    /**
     * Creates and displays a {@link GameOverDialog} on the stage.
     *
     * @param message  the reason message shown in the dialog
     * @param onReturn callback invoked when the user clicks "Back to Menu"
     */
    public void showGameOverDialog(String message, Runnable onReturn) {
        new GameOverDialog(message, onReturn).show(stage);
    }

    public void clearActiveBuildTool() { activeTool = defaultTool; }

    public void selectRoadBuildTool() {
        activeTool = activeTool == roadBuildTool ? defaultTool : roadBuildTool;
    }

    public void selectStationBuildTool() {
        activeTool = activeTool == stationBuildTool ? defaultTool : stationBuildTool;
    }

    public boolean isRoadBuildToolActive() {
        return activeTool == roadBuildTool;
    }

    public boolean isStationBuildToolActive() {
        return activeTool == stationBuildTool;
    }

    public boolean isAnyBuildToolActive() {
        return activeTool != defaultTool;
    }

    public TileTool getActiveTool() {
        return activeTool;
    }

    public void showCommandFailure(String reason) {
        feedbackWidget.showFailure(reason);
    }

    @Override
    public void dispose() {
        stage.dispose();
        buttonTexture.dispose();
        hudPixelTexture.dispose();
        speedWidget.dispose();
        audioSettingsWidget.dispose();
        infoBoxWidget.dispose();
        routeBoxWidget.dispose();
        dateWidget.dispose();
        statusBarWidget.dispose();
        minimapWidget.dispose();
        feedbackWidget.dispose();
        truckShopWidget.dispose();
    }

    private void initUiTop(Runnable onClose, AudioDriver audioDriver) {
        audioSettingsWidget = new AudioSettingsWidget(audioDriver);

        TextButton.TextButtonStyle style = createCloseButtonStyle();
        TextButton closeButton = new TextButton(ViewSettings.HUD_CLOSE_BUTTON_TEXT, style);
        closeButton.getLabelCell().expand().fill();
        closeButton.getLabel().setAlignment(Align.center);
        closeButton.pad(0);
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onClose.run();
            }
        });
        addWorldInputBlocker(closeButton);

        TextButton saveButton = new TextButton(UIStringLiterals.GAME_SAVE_BUTTON_TEXT, style);
        saveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (onSave != null) {
                    onSave.run();
                }
            }
        });
        addWorldInputBlocker(saveButton);

        Table table = new Table();
        table.setFillParent(true);
        table.top().left();
        table.add(closeButton).pad(ViewSettings.HUD_WIDGET_PAD).width(ViewSettings.HUD_CLOSE_BUTTON_SIZE).height(ViewSettings.HUD_CLOSE_BUTTON_SIZE);
        table.add(audioSettingsWidget).padTop(ViewSettings.HUD_WIDGET_PAD).padBottom(ViewSettings.HUD_WIDGET_PAD).padLeft(8f).padRight(ViewSettings.HUD_WIDGET_PAD).height(ViewSettings.HUD_CLOSE_BUTTON_SIZE);
        table.add(saveButton).padTop(ViewSettings.HUD_WIDGET_PAD).padBottom(ViewSettings.HUD_WIDGET_PAD).padRight(ViewSettings.HUD_WIDGET_PAD).height(ViewSettings.HUD_CLOSE_BUTTON_SIZE);
        stage.addActor(table);
        addWorldInputBlocker(audioSettingsWidget);
    }

    private void initStatusBar() {
        statusBarWidget = new StatusBarWidget(stateView);
        Table statusTable = new Table();
        statusTable.setFillParent(true);
        statusTable.bottom();
        statusTable.add(statusBarWidget).expandX().fillX().pad(ViewSettings.HUD_WIDGET_PAD);
        stage.addActor(statusTable);
        addWorldInputBlocker(statusBarWidget);
    }

    private void initTruckShop() {
        truckShopWidget = new TruckShopWidget(gateway, stateView, this::showCommandFailure);
        Table shopTable = new Table();
        shopTable.setFillParent(true);
        shopTable.center();
        shopTable.add(truckShopWidget);
        stage.addActor(shopTable);
        addWorldInputBlocker(truckShopWidget);
    }

    private void initToolkitPanel(float speedBottomPad) {
        toolkitPanelWidget = new ToolkitPanelWidget(new ToolkitPanelBindings(
            this::selectRoadBuildTool,
            this::selectStationBuildTool,
            () -> {
                clearActiveBuildTool();
                truckShopWidget.show();
            },
            this::isRoadBuildToolActive,
            this::isStationBuildToolActive
        ));
        Table toolkitTable = new Table();
        toolkitTable.setFillParent(true);
        toolkitTable.bottom();
        toolkitTable.add(toolkitPanelWidget).padBottom(speedBottomPad);
        stage.addActor(toolkitTable);
        addWorldInputBlocker(toolkitPanelWidget);
    }

    private void initSpeedWidget(float speedBottomPad) {
        speedWidget = new GameSpeedWidget(stateView, gateway);
        Table speedTable = new Table();
        speedTable.setFillParent(true);
        speedTable.bottom().left();
        speedTable.add(speedWidget).padLeft(ViewSettings.HUD_WIDGET_PAD).padBottom(speedBottomPad);
        stage.addActor(speedTable);
        addWorldInputBlocker(speedWidget);
    }

    private void initRightPanel(float speedBottomPad) {
        infoBoxWidget = new InfoBoxWidget(stateView, gateway, this::showCommandFailure);
        infoBoxWidget.setRouteAssignmentStarter(vehicle -> startRouteAssignment(vehicle));
        routeBoxWidget = new RouteBoxWidget();
        dateWidget = new GameDateWidget(stateView);
        Table rightPanel = new Table();
        rightPanel.setFillParent(true);
        rightPanel.bottom().right();
        rightPanel.add(dateWidget).right().padRight(ViewSettings.HUD_WIDGET_PAD).padBottom(8f).row();
        rightPanel.add(infoBoxWidget).right().padRight(ViewSettings.HUD_WIDGET_PAD).padBottom(speedBottomPad);
        stage.addActor(rightPanel);

        Table routeOverlay = new Table();
        routeOverlay.setFillParent(true);
        routeOverlay.bottom().left();
        routeOverlay.add(routeBoxWidget)
            .left()
            .padLeft(ViewSettings.HUD_WIDGET_PAD)
            .padBottom(speedBottomPad + speedWidget.getPrefHeight() + 8f);
        stage.addActor(routeOverlay);

        addWorldInputBlocker(dateWidget);
        addWorldInputBlocker(infoBoxWidget);
        addWorldInputBlocker(routeBoxWidget);
    }

    private void initMinimapWidget(GameCamera gameCamera) {
        minimapWidget = new MinimapWidget(stateView, gameCamera, new TextureRegion(hudPixelTexture));

        Table minimapTable = new Table();
        minimapTable.setFillParent(true);
        minimapTable.top().right();
        minimapTable.add(minimapWidget)
            .padTop(ViewSettings.MINIMAP_MARGIN)
            .padRight(ViewSettings.MINIMAP_MARGIN)
            .width(minimapWidget.getPrefWidth())
            .height(minimapWidget.getPrefHeight());

        stage.addActor(minimapTable);
        addWorldInputBlocker(minimapWidget);
    }

    /**
     * Builds the close-button style instance.
     *
     * @return configured text button style
     */
    private TextButton.TextButtonStyle createCloseButtonStyle() {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = FontLoader.getFont(ViewSettings.HUD_CLOSE_BUTTON_FONT_SIZE, Color.WHITE);
        style.up = new TextureRegionDrawable(new TextureRegion(buttonTexture));
        return style;
    }

    private void initFeedbackWidget() {
        feedbackWidget = new CommandFeedbackWidget();
        stage.addActor(feedbackWidget);
    }

    /**
     * Clears scroll focus whenever pointer interaction is outside the info box.
     */
    private void installScrollFocusResetHandler() {
        stage.addCaptureListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                Actor target = event.getTarget();
                if (button == Input.Buttons.LEFT && target != null && target.isDescendantOf(infoBoxWidget)) {
                    clearActiveBuildTool();
                } else if (button == Input.Buttons.LEFT) {
                    setSelectedTile(null);
                }
                if (target == null || !target.isDescendantOf(infoBoxWidget)) {
                    stage.setScrollFocus(null);
                }
                return false;
            }
        });
    }

    public boolean isRouteAssignmentActive() {
        return routeBoxWidget != null && routeBoxWidget.isEditing();
    }

    public boolean tryAddRouteStationFromTile(Tile tile) {
        if (!isRouteAssignmentActive() || tile == null) {
            return false;
        }
        if (!(tile.getStructure() instanceof Road road) || !road.hasStation()) {
            return false;
        }

        Station station = road.getStation();
        return routeBoxWidget.addStation(station);
    }

    public void cancelRouteAssignment() {
        Objects.requireNonNull(routeBoxWidget);

        if (!routeBoxWidget.isEditing()) {
            return;
        }

        routeBoxWidget.cancelEditing();
        infoBoxWidget.invalidateVehicleList();
    }

    private void startRouteAssignment(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        Objects.requireNonNull(routeBoxWidget);

        clearActiveBuildTool();
        routeBoxWidget.setOnFinish((targetVehicle, stations) -> {
            var result = gateway.dispatch(new AssignVehicleRouteCommand(targetVehicle, List.copyOf(stations)));
            if (result instanceof CommandResult.Failure f) {
                showCommandFailure(f.reason());
            }
            infoBoxWidget.invalidateVehicleList();
        });
        routeBoxWidget.setOnCancel(() -> infoBoxWidget.invalidateVehicleList());
        routeBoxWidget.startRouteEdit(vehicle);
    }
}
