package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;

/**
 * A modal overlay displayed when the game can no longer continue.
 * <p>
 * Covers the full screen with a semi-transparent dimming layer and centres a
 * panel containing a title, a message, and a "Back to Menu" button.
 * Must be {@link #dispose() disposed} to release textures and fonts.
 * </p>
 */
public class GameOverDialog extends Table implements Disposable
{
    private final Texture    overlayTexture;
    private final Texture    panelTexture;
    private final Texture    buttonTexture;
    private final BitmapFont titleFont;
    private final BitmapFont bodyFont;

    /**
     * Constructs the dialog.
     *
     * @param message  the reason message shown below the title
     * @param onReturn callback invoked when the user clicks "Back to Menu"
     */
    public GameOverDialog(String message, Runnable onReturn) {
        Pixmap overlay = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        overlay.setColor(ViewSettings.GAME_OVER_OVERLAY_COLOR);
        overlay.fill();
        overlayTexture = new Texture(overlay);
        overlay.dispose();
        setFillParent(true);
        setBackground(new TextureRegionDrawable(new TextureRegion(overlayTexture)));

        Pixmap panel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        panel.setColor(ViewSettings.GAME_OVER_PANEL_COLOR);
        panel.fill();
        panelTexture = new Texture(panel);
        panel.dispose();

        Pixmap btn = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        btn.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        btn.fill();
        buttonTexture = new Texture(btn);
        btn.dispose();

        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(AssetPaths.FONT_MAIN));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();

        params.size  = ViewSettings.GAME_OVER_TITLE_FONT_SIZE;
        params.color = Color.WHITE;
        titleFont    = gen.generateFont(params);

        params.size  = ViewSettings.GAME_OVER_BODY_FONT_SIZE;
        bodyFont     = gen.generateFont(params);
        gen.dispose();

        Table panel2 = new Table();
        panel2.setBackground(new TextureRegionDrawable(new TextureRegion(panelTexture)));
        panel2.pad(ViewSettings.GAME_OVER_PANEL_PAD);

        panel2.add(new Label(ViewSettings.GAME_OVER_TITLE_TEXT, new Label.LabelStyle(titleFont, Color.WHITE)))
              .padBottom(ViewSettings.GAME_OVER_TITLE_PAD_BOTTOM).row();
        panel2.add(new Label(message, new Label.LabelStyle(bodyFont, Color.LIGHT_GRAY)))
              .padBottom(ViewSettings.GAME_OVER_MESSAGE_PAD_BOTTOM).row();

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = bodyFont;
        btnStyle.up   = new TextureRegionDrawable(new TextureRegion(buttonTexture));

        TextButton returnButton = new TextButton(ViewSettings.GAME_OVER_RETURN_BUTTON_TEXT, btnStyle);
        returnButton.pad(ViewSettings.GAME_OVER_BUTTON_PAD_V, ViewSettings.GAME_OVER_BUTTON_PAD_H,
                         ViewSettings.GAME_OVER_BUTTON_PAD_V, ViewSettings.GAME_OVER_BUTTON_PAD_H);
        returnButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onReturn.run();
            }
        });
        panel2.add(returnButton);

        center();
        add(panel2);
    }

    /**
     * Adds this dialog to the stage, placing it on top of all other actors.
     *
     * @param stage the stage to display the dialog on
     */
    public void show(Stage stage) {
        stage.addActor(this);
    }

    @Override
    public void dispose() {
        overlayTexture.dispose();
        panelTexture.dispose();
        buttonTexture.dispose();
        titleFont.dispose();
        bodyFont.dispose();
    }
}
