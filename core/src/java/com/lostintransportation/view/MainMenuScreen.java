package com.lostintransportation.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.lostintransportation.config.UIStringLiterals;

public class MainMenuScreen implements Screen
{
    private SpriteBatch batch;
    private BitmapFont font;
    private GlyphLayout layout;
    private Stage stage;
    private Texture buttonTexture;

    private final Runnable onPlay;

    public MainMenuScreen(Runnable onPlay) {
        this.onPlay = onPlay;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        initFonts();
        initButtons();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        drawTitle();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        stage.dispose();
        buttonTexture.dispose();
    }
 
    private void initFonts() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/04b_30__.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter titleParams = new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParams.size = 64;
        titleParams.color = Color.WHITE;
        font = generator.generateFont(titleParams);

        generator.dispose();

        layout = new GlyphLayout(font, UIStringLiterals.GAME_TITLE);
    }

    private void initButtons() {
        TextButton.TextButtonStyle style = createButtonStyle();

        TextButton playButton = new TextButton(UIStringLiterals.MAIN_MENU_PLAY_BUTTON_TEXT, style);
        playButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onPlay.run();
            }
        });

        TextButton exitButton = new TextButton(UIStringLiterals.MAIN_MENU_EXIT_BUTTON_TEXT, style);
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(playButton).padTop(200).width(200).height(60);
        table.row();
        table.add(exitButton).padTop(20).width(200).height(60);
        stage.addActor(table);
    }

    private TextButton.TextButtonStyle createButtonStyle() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/04b_30__.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter buttonParams = new FreeTypeFontGenerator.FreeTypeFontParameter();
        buttonParams.size = 24;
        buttonParams.color = Color.WHITE;
        BitmapFont buttonFont = generator.generateFont(buttonParams);
        generator.dispose();

        int border = 2;
        int size = 10;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixmap.setColor(0.2f, 0.2f, 0.2f, 1f);
        pixmap.fillRectangle(border, border, size - border * 2, size - border * 2);
        buttonTexture = new Texture(pixmap);
        pixmap.dispose();

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = buttonFont;
        style.up = new NinePatchDrawable(new NinePatch(buttonTexture, border, border, border, border));
        return style;
    }

    private void drawTitle() {
        float x = (Gdx.graphics.getWidth() - layout.width) / 2f;
        float y = Gdx.graphics.getHeight() * 0.85f;
        batch.begin();
        font.draw(batch, layout, x, y);
        batch.end();
    }

}
