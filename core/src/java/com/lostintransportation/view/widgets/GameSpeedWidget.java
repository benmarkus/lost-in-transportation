package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.gateway.CommandGateway;
import com.lostintransportation.gateway.commands.SetGameSpeedCommand;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.GameSpeed;

/**
 * HUD widget that displays four icon buttons — pause, normal, double, and quad
 * speed — and reflects the currently active speed by brightening the matching
 * button while dimming the rest.
 * <p>
 * The widget is a {@link Table} and can be added directly to a Scene2D stage.
 * Must be {@link #dispose() disposed} to release the loaded icon textures.
 * </p>
 */
public class GameSpeedWidget extends Table implements Disposable
{
    private static final GameSpeed[] SPEEDS = {
        GameSpeed.PAUSED, GameSpeed.NORMAL, GameSpeed.FAST, GameSpeed.ULTRAFAST
    };

    private static final String[] ICON_PATHS = {
        AssetPaths.ICON_PAUSE,
        AssetPaths.ICON_NORMAL_SPEED,
        AssetPaths.ICON_DOUBLE_SPEED,
        AssetPaths.ICON_QUAD_SPEED
    };

    private final Texture[]     textures;
    private final ImageButton[] buttons;
    private final Texture       bgTexture;

    /**
     * Creates the widget, loads all icon textures, and registers click listeners
     * that update the game speed via the supplied {@link CommandGateway}.
     *
     * @param stateView read-only game state used to read the current speed
     * @param gateway   command gateway used to dispatch speed-change commands
     */
    public GameSpeedWidget(QueryInterfaceProvider stateView, CommandInterfaceProvider gateway) {
        textures = new Texture[SPEEDS.length];
        buttons  = new ImageButton[SPEEDS.length];

        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        for (int i = 0; i < SPEEDS.length; i++) {
            textures[i] = new Texture(Gdx.files.internal(ICON_PATHS[i]));

            ImageButton btn = new ImageButton(
                new TextureRegionDrawable(new TextureRegion(textures[i])));

            final GameSpeed speed = SPEEDS[i];
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    gateway.dispatch(new SetGameSpeedCommand(speed));
                    updateTints(speed);
                }
            });

            buttons[i] = btn;
            add(btn).pad(ViewSettings.SPEED_WIDGET_BUTTON_PAD).size(ViewSettings.SPEED_WIDGET_BUTTON_SIZE);
        }

        updateTints(stateView.getGameSpeed());
    }

    /**
     * Refreshes button tints to match {@code current}.
     * Call this if the game speed may have been changed outside the widget.
     *
     * @param current the speed that should appear active
     */
    public void refresh(GameSpeed current) {
        updateTints(current);
    }

    /** Releases all icon {@link Texture}s and the background texture from GPU memory. */
    @Override
    public void dispose() {
        for (Texture t : textures) t.dispose();
        bgTexture.dispose();
    }

    private void updateTints(GameSpeed current) {
        for (int i = 0; i < SPEEDS.length; i++) {
            buttons[i].getImage().setColor(
                SPEEDS[i] == current
                    ? ViewSettings.SPEED_WIDGET_ACTIVE_TINT
                    : ViewSettings.SPEED_WIDGET_INACTIVE_TINT);
        }
    }
}
