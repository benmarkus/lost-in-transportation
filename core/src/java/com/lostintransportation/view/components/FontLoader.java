package com.lostintransportation.view.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.lostintransportation.config.AssetPaths;
import com.badlogic.gdx.graphics.Color;

/**
 * Utility for creating bitmap fonts from configured TTF assets.
 */
public class FontLoader {
    /**
     * Loads the primary UI font.
     *
     * @param size target font size in pixels
     * @param color desired glyph color
     * @return generated bitmap font instance
     */
    public static BitmapFont getFont(int size, Color color) {
        return loadFont(AssetPaths.FONT_MAIN, size, color);
    }

    /**
     * Loads the secondary UI font.
     *
     * @param size target font size in pixels
     * @param color desired glyph color
     * @return generated bitmap font instance
     */
    public static BitmapFont getSecondaryFont(int size, Color color) {
        return loadFont(AssetPaths.FONT_SECONDARY, size, color);
    }

    /**
     * Generates a bitmap font from the given font file path.
     *
     * @param fontPath internal asset path to a TTF font
     * @param size target font size in pixels
     * @param color desired glyph color
     * @return generated bitmap font instance
     */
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
