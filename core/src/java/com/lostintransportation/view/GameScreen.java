package com.lostintransportation.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.view.components.StatusBar;

public class GameScreen implements Screen
{
    private Stage stage;
    private Texture buttonTexture;
    private GameManager gameManager;
    private StatusBar statusBar;

    private final Runnable onClose;

    public GameScreen(Runnable onClose) {
        this.onClose = onClose;
    }

    @Override
    public void show() {
        gameManager = new GameManager();
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        initCloseButton();
        initStatusBar();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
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
        stage.dispose();
        buttonTexture.dispose();
        statusBar.dispose();
    }

    private void initCloseButton() {
        TextButton.TextButtonStyle style = createCloseButtonStyle();

        TextButton closeButton = new TextButton("X", style);
        closeButton.getLabelCell().expand().fill();
        closeButton.getLabel().setAlignment(Align.center);
        closeButton.pad(0);
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onClose.run();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.top().left();
        table.add(closeButton).pad(10).width(40).height(40);
        stage.addActor(table);
    }

    private void initStatusBar() {
        statusBar = new StatusBar(gameManager);
        Table container = new Table();
        container.setFillParent(true);
        container.bottom();
        container.add(statusBar).expandX().fillX().pad(10);
        stage.addActor(container);
    }

    private TextButton.TextButtonStyle createCloseButtonStyle() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/04b_30__.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = 20;
        params.color = Color.WHITE;
        BitmapFont buttonFont = generator.generateFont(params);
        generator.dispose();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.RED);
        pixmap.fill();
        buttonTexture = new Texture(pixmap);
        pixmap.dispose();

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = buttonFont;
        style.up = new TextureRegionDrawable(new TextureRegion(buttonTexture));
        return style;
    }
}
