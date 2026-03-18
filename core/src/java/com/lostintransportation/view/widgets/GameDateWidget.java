package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;

/**
 * HUD widget that displays the current in-game date and time, derived from
 * the game tick count via {@link com.lostintransportation.services.GameDateFormatter}.
 * <p>
 * The label is refreshed every {@link #act(float)} call so it stays in sync
 * with the tick scheduler without requiring external updates.
 * Must be {@link #dispose() disposed} to release the background texture and font.
 * </p>
 */
public class GameDateWidget extends Table implements Disposable
{
    private final GameManager gameManager;
    private final Label       dateLabel;
    private final Texture     bgTexture;
    private final BitmapFont  font;

    /**
     * Creates the widget and loads required resources.
     *
     * @param gameManager the game manager used to poll the current date string
     */
    public GameDateWidget(GameManager gameManager) {
        this.gameManager = gameManager;

        Pixmap bg = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        bg.fill();
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(AssetPaths.FONT_MAIN));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = ViewSettings.DATE_WIDGET_FONT_SIZE;
        params.color = Color.WHITE;
        font = generator.generateFont(params);
        generator.dispose();
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);
        dateLabel = new Label(gameManager.getCurrentDateInfo(), style);

        pad(8);
        add(dateLabel);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        dateLabel.setText(gameManager.getCurrentDateInfo());
    }

    /** Releases the background texture and font from GPU memory. */
    @Override
    public void dispose() {
        bgTexture.dispose();
        font.dispose();
    }
}
