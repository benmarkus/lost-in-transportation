package com.lostintransportation.view.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.lostintransportation.config.AssetPaths;
import com.badlogic.gdx.graphics.Color;

public class FontLoader {
    public static BitmapFont getFont(int size, Color color) {
        return loadFont(AssetPaths.FONT_MAIN, size, color);
    }

    public static BitmapFont getSecondaryFont(int size, Color color) {
        return loadFont(AssetPaths.FONT_SECONDARY, size, color);
    }

    private static BitmapFont loadFont(String fontPath, int size, Color color) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(fontPath));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = size;
        params.color = color;
        BitmapFont font = generator.generateFont(params);
        generator.dispose();
        return font;
    }
}
