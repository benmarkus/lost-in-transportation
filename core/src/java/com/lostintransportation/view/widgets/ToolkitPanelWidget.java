package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;

public class ToolkitPanelWidget extends Table implements Disposable{
    private final Texture bgTexture;
    private final Texture btnTexture;

    public ToolkitPanelWidget() {
        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.TOOLKIT_PANEL_COLOR);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        Pixmap btnPixmap = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        btnPixmap.setColor(Color.WHITE);
        btnPixmap.fill();
        btnPixmap.setColor(Color.BLACK);
        btnPixmap.fillRectangle(1, 1, 1, 1);
        btnTexture = new Texture(btnPixmap);
        btnPixmap.dispose();
    
        TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = FontLoader.getFont(ViewSettings.TOOLKIT_FONT_SIZE, Color.WHITE);
        style.up = new NinePatchDrawable(new NinePatch(btnTexture, 1, 1, 1, 1));

        add(new TextButton("BUILD", style)).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(new TextButton("DEMOLISH", style)).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
    }
}
