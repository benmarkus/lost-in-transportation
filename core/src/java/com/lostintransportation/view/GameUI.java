package com.lostintransportation.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.view.widgets.GameDateWidget;
import com.lostintransportation.view.widgets.GameOverDialog;
import com.lostintransportation.view.widgets.GameSpeedWidget;
import com.lostintransportation.view.widgets.InfoBoxWidget;
import com.lostintransportation.view.widgets.StatusBarWidget;
import com.lostintransportation.view.components.FontLoader;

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
    private final Texture         buttonTexture;
    private final GameSpeedWidget speedWidget;
    private final InfoBoxWidget   infoBoxWidget;
    private final GameDateWidget  dateWidget;
    private final StatusBarWidget statusBarWidget;

    /**
     * Constructs the UI and adds all widgets to the provided stage.
     *
     * @param stage       the Scene2D stage used for rendering UI elements
     * @param onClose     callback invoked when the user clicks the close button
     * @param gameManager the game manager used by the speed widget
     */
    public GameUI(Stage stage, Runnable onClose, GameManager gameManager) {
        this.stage = stage;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(ViewSettings.HUD_CLOSE_BUTTON_COLOR);
        pixmap.fill();
        buttonTexture = new Texture(pixmap);
        pixmap.dispose();

        initCloseButton(onClose);

        statusBarWidget = new StatusBarWidget(gameManager);
        Table statusTable = new Table();
        statusTable.setFillParent(true);
        statusTable.bottom();
        statusTable.add(statusBarWidget).expandX().fillX().pad(ViewSettings.HUD_WIDGET_PAD);
        stage.addActor(statusTable);

        float speedBottomPad = statusBarWidget.getPrefHeight() + (ViewSettings.HUD_WIDGET_PAD * 2f);

        speedWidget = new GameSpeedWidget(gameManager);
        Table speedTable = new Table();
        speedTable.setFillParent(true);
        speedTable.bottom().left();
        speedTable.add(speedWidget).padLeft(ViewSettings.HUD_WIDGET_PAD).padBottom(speedBottomPad);
        stage.addActor(speedTable);

        infoBoxWidget = new InfoBoxWidget(gameManager);
        Table infoTable = new Table();
        infoTable.setFillParent(true);
        infoTable.right().bottom();
        infoTable.add(infoBoxWidget).padRight(ViewSettings.HUD_WIDGET_PAD).padBottom(speedBottomPad);
        stage.addActor(infoTable);

        dateWidget = new GameDateWidget(gameManager);
        Table dateTable = new Table();
        dateTable.setFillParent(true);
        dateTable.bottom().right();
        dateTable.add(dateWidget).padRight(ViewSettings.HUD_WIDGET_PAD).padBottom(speedBottomPad + 8 + infoBoxWidget.getPrefHeight());
        stage.addActor(dateTable);

        installScrollFocusResetHandler();

        // Set a default selected tile for the info box to display something on game start
        infoBoxWidget.setSelectedObject(gameManager.getGrid().getTileAt(4, 6));
    }

    public Stage getStage() { return stage; }

    /**
     * Creates and displays a {@link GameOverDialog} on the stage.
     *
     * @param message  the reason message shown in the dialog
     * @param onReturn callback invoked when the user clicks "Back to Menu"
     */
    public void showGameOverDialog(String message, Runnable onReturn) {
        new GameOverDialog(message, onReturn).show(stage);
    }

    @Override
    public void dispose() {
        stage.dispose();
        buttonTexture.dispose();
        speedWidget.dispose();
        infoBoxWidget.dispose();
        dateWidget.dispose();
        statusBarWidget.dispose();
    }

    private void initCloseButton(Runnable onClose) {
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

        Table table = new Table();
        table.setFillParent(true);
        table.top().left();
        table.add(closeButton).pad(ViewSettings.HUD_WIDGET_PAD).width(ViewSettings.HUD_CLOSE_BUTTON_SIZE).height(ViewSettings.HUD_CLOSE_BUTTON_SIZE);
        stage.addActor(table);
    }

    private TextButton.TextButtonStyle createCloseButtonStyle() {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = FontLoader.getFont(ViewSettings.HUD_CLOSE_BUTTON_FONT_SIZE, Color.WHITE);
        style.up = new TextureRegionDrawable(new TextureRegion(buttonTexture));
        return style;
    }

    private void installScrollFocusResetHandler() {
        stage.addCaptureListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                Actor target = event.getTarget();
                if (target == null || !target.isDescendantOf(infoBoxWidget)) {
                    stage.setScrollFocus(null);
                }
                return false;
            }
        });
    }
}
