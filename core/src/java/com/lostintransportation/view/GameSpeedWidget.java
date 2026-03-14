package com.lostintransportation.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.controller.GameManager;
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
    private static final Color ACTIVE_TINT   = Color.WHITE.cpy();
    private static final Color INACTIVE_TINT = new Color(0.3f, 0.3f, 0.3f, 1f);
    private static final Color BACKGROUND    = new Color(0.15f, 0.15f, 0.17f, 0.85f);

    private static final int   BUTTON_SIZE = 36;
    private static final float BUTTON_PAD  = 4f;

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
     * that update the game speed via the supplied {@link GameManager}.
     *
     * @param gameManager the game manager used to read and write the current speed
     */
    public GameSpeedWidget(GameManager gameManager) {
        textures = new Texture[SPEEDS.length];
        buttons  = new ImageButton[SPEEDS.length];

        Pixmap bg = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bg.setColor(BACKGROUND);
        bg.fill();
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));

        for (int i = 0; i < SPEEDS.length; i++) {
            textures[i] = new Texture(Gdx.files.internal(ICON_PATHS[i]));

            ImageButton btn = new ImageButton(
                new TextureRegionDrawable(new TextureRegion(textures[i])));

            final GameSpeed speed = SPEEDS[i];
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    gameManager.setGameSpeed(speed);
                    updateTints(speed);
                }
            });

            buttons[i] = btn;
            add(btn).pad(BUTTON_PAD).size(BUTTON_SIZE);
        }

        updateTints(gameManager.getGameSpeed());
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
            buttons[i].getImage().setColor(SPEEDS[i] == current ? ACTIVE_TINT : INACTIVE_TINT);
        }
    }
}
