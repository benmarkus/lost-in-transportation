package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;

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
    private final QueryInterfaceProvider stateView;
    private final Label       dateLabel;
    private final Texture     bgTexture;

    /**
     * Creates the widget and loads required resources.
     *
     * @param stateView the game manager used to poll the current date string
     */
    public GameDateWidget(QueryInterfaceProvider stateView) {
        this.stateView = stateView;

        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        Label.LabelStyle style = new Label.LabelStyle();
        style.font = FontLoader.getFont(ViewSettings.DATE_WIDGET_FONT_SIZE, Color.WHITE);
        dateLabel = new Label(stateView.getCurrentDateInfo(), style);

        pad(8);
        add(dateLabel);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        dateLabel.setText(stateView.getCurrentDateInfo());
    }

    /** Releases the background texture and font from GPU memory. */
    @Override
    public void dispose() {
        bgTexture.dispose();
    }
}
