package com.lostintransportation.view.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.lostintransportation.config.AssetPaths;
import com.badlogic.gdx.graphics.Color;

public class FontLoader {
    public static BitmapFont getFont(int size, Color color) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(AssetPaths.FONT_MAIN));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = size;
        params.color = color;
        BitmapFont font = generator.generateFont(params);
        generator.dispose();
        return font;
    }

    public static BitmapFont getSecondaryFont(int size, Color color) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(AssetPaths.FONT_SECONDARY));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = size;
        params.color = color;
        BitmapFont font = generator.generateFont(params);
        generator.dispose();
        return font;
    }
}
