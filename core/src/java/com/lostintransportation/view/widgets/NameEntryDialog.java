package com.lostintransportation.view.widgets;

import java.util.function.Consumer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.UIStringLiterals;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;

/**
 * Modal overlay prompting the player to enter their name before starting a new game.
 * Must be {@link #dispose() disposed} to release textures and fonts.
 */
public class NameEntryDialog extends Table implements Disposable {
    private final Texture    overlayTexture;
    private final Texture    panelTexture;
    private final Texture    buttonTexture;
    private final Texture    fieldTexture;
    private final Texture    cursorTexture;
    private final BitmapFont titleFont;
    private final BitmapFont bodyFont;
    private final TextField  nameField;

    /**
     * Constructs the dialog.
     *
     * @param onConfirm callback invoked with the trimmed name when the player confirms
     */
    public NameEntryDialog(Consumer<String> onConfirm) {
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

        Pixmap field = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        field.setColor(new Color(0.2f, 0.2f, 0.22f, 1f));
        field.fill();
        fieldTexture = new Texture(field);
        field.dispose();

        Pixmap cursor = new Pixmap(2, ViewSettings.GAME_OVER_BODY_FONT_SIZE, Pixmap.Format.RGBA8888);
        cursor.setColor(Color.WHITE);
        cursor.fill();
        cursorTexture = new Texture(cursor);
        cursor.dispose();

        titleFont = FontLoader.getFont(ViewSettings.GAME_OVER_TITLE_FONT_SIZE, Color.WHITE);
        bodyFont  = FontLoader.getFont(ViewSettings.GAME_OVER_BODY_FONT_SIZE, Color.WHITE);

        TextField.TextFieldStyle fieldStyle = new TextField.TextFieldStyle();
        fieldStyle.font       = bodyFont;
        fieldStyle.fontColor  = Color.WHITE;
        fieldStyle.background = new TextureRegionDrawable(new TextureRegion(fieldTexture));
        fieldStyle.cursor     = new TextureRegionDrawable(new TextureRegion(cursorTexture));

        nameField = new TextField("", fieldStyle);
        nameField.setTextFieldListener((f, c) -> {
            if ((c == '\n' || c == '\r') && !f.getText().trim().isEmpty()) {
                onConfirm.accept(f.getText().trim());
            }
        });

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = bodyFont;
        btnStyle.up   = new TextureRegionDrawable(new TextureRegion(buttonTexture));

        TextButton startButton = new TextButton(UIStringLiterals.NAME_ENTRY_START_BUTTON, btnStyle);
        startButton.pad(ViewSettings.GAME_OVER_BUTTON_PAD_V, ViewSettings.GAME_OVER_BUTTON_PAD_H,
                        ViewSettings.GAME_OVER_BUTTON_PAD_V, ViewSettings.GAME_OVER_BUTTON_PAD_H);
        startButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    onConfirm.accept(name);
                }
            }
        });

        Table panel2 = new Table();
        panel2.setBackground(new TextureRegionDrawable(new TextureRegion(panelTexture)));
        panel2.pad(ViewSettings.GAME_OVER_PANEL_PAD);

        panel2.add(new Label(UIStringLiterals.NAME_ENTRY_TITLE, new Label.LabelStyle(titleFont, Color.WHITE)))
              .padBottom(ViewSettings.GAME_OVER_TITLE_PAD_BOTTOM).row();
        panel2.add(nameField).width(200).height(44).padBottom(ViewSettings.GAME_OVER_MESSAGE_PAD_BOTTOM).row();
        panel2.add(startButton);

        center();
        add(panel2);
    }

    /**
     * Adds this dialog to the stage and focuses the name field for immediate typing.
     *
     * @param stage the stage to display the dialog on
     */
    public void show(Stage stage) {
        stage.addActor(this);
        stage.setKeyboardFocus(nameField);
    }

    @Override
    public void dispose() {
        overlayTexture.dispose();
        panelTexture.dispose();
        buttonTexture.dispose();
        fieldTexture.dispose();
        cursorTexture.dispose();
        titleFont.dispose();
        bodyFont.dispose();
    }
}
