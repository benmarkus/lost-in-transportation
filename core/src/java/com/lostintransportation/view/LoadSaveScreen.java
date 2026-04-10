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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.UIStringLiterals;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.services.PersistenceService;
import com.lostintransportation.view.components.FontLoader;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class LoadSaveScreen implements Screen {

    private static final DateTimeFormatter DISPLAY_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private SpriteBatch batch;
    private BitmapFont titleFont;
    private BitmapFont uiFont;
    private GlyphLayout titleLayout;
    private Stage stage;
    private Texture buttonTexture;

    private List<Path> saves;
    private int currentPage;

    private Table entriesTable;
    private Label pageLabel;
    private TextButton prevButton;
    private TextButton nextButton;

    private TextButton.TextButtonStyle buttonStyle;
    private Label.LabelStyle labelStyle;

    private final Consumer<Path> onLoad;
    private final Runnable onBack;

    public LoadSaveScreen(Consumer<Path> onLoad, Runnable onBack) {
        this.onLoad = onLoad;
        this.onBack = onBack;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        titleFont = FontLoader.getFont(ViewSettings.LOAD_SAVE_TITLE_FONT_SIZE, Color.WHITE);
        uiFont = FontLoader.getFont(ViewSettings.LOAD_SAVE_BUTTON_FONT_SIZE, Color.WHITE);
        titleLayout = new GlyphLayout(titleFont, UIStringLiterals.LOAD_SAVE_TITLE);

        initStyles();

        saves = PersistenceService.listSaves();
        currentPage = 0;

        buildLayout();
        populatePage();
    }

    private void initStyles() {
        int border = 2, size = 10;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixmap.setColor(0.2f, 0.2f, 0.2f, 1f);
        pixmap.fillRectangle(border, border, size - border * 2, size - border * 2);
        buttonTexture = new Texture(pixmap);
        pixmap.dispose();

        buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = uiFont;
        buttonStyle.up = new NinePatchDrawable(new NinePatch(buttonTexture, border, border, border, border));

        labelStyle = new Label.LabelStyle(uiFont, Color.WHITE);
    }

    private void buildLayout() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();

        entriesTable = new Table();
        root.add(entriesTable).padTop(120).width(520);
        root.row();

        Table navRow = new Table();

        prevButton = new TextButton(UIStringLiterals.LOAD_SAVE_PREV_BUTTON, buttonStyle);
        prevButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                currentPage--;
                populatePage();
            }
        });

        pageLabel = new Label("", labelStyle);

        nextButton = new TextButton(UIStringLiterals.LOAD_SAVE_NEXT_BUTTON, buttonStyle);
        nextButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                currentPage++;
                populatePage();
            }
        });

        navRow.add(prevButton).width(100).height(40).padRight(20);
        navRow.add(pageLabel).width(160);
        navRow.add(nextButton).width(100).height(40).padLeft(20);

        root.add(navRow).padTop(20);
        root.row();

        TextButton backButton = new TextButton(UIStringLiterals.LOAD_SAVE_BACK_BUTTON, buttonStyle);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onBack.run();
            }
        });
        root.add(backButton).padTop(20).width(200).height(50);

        stage.addActor(root);
    }

    private void populatePage() {
        entriesTable.clear();

        int totalPages = Math.max(1, (int) Math.ceil((double) saves.size() / ViewSettings.LOAD_SAVE_PAGE_SIZE));
        currentPage = Math.max(0, Math.min(currentPage, totalPages - 1));

        if (saves.isEmpty()) {
            Label emptyLabel = new Label(UIStringLiterals.LOAD_SAVE_EMPTY_TEXT,
                new Label.LabelStyle(uiFont, Color.GRAY));
            entriesTable.add(emptyLabel);
        } else {
            int start = currentPage * ViewSettings.LOAD_SAVE_PAGE_SIZE;
            int end = Math.min(start + ViewSettings.LOAD_SAVE_PAGE_SIZE, saves.size());
            for (int i = start; i < end; i++) {
                final Path savePath = saves.get(i);
                TextButton entry = new TextButton(formatSaveName(savePath), buttonStyle);
                entry.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        onLoad.accept(savePath);
                    }
                });
                entriesTable.add(entry).width(520).height(50).padBottom(10);
                entriesTable.row();
            }
        }

        int totalPagesDisplay = Math.max(1, (int) Math.ceil((double) saves.size() / ViewSettings.LOAD_SAVE_PAGE_SIZE));
        pageLabel.setText("Page " + (currentPage + 1) + " / " + totalPagesDisplay);

        prevButton.setVisible(currentPage > 0);
        nextButton.setVisible(currentPage < totalPagesDisplay - 1);
    }

    private static String formatSaveName(Path path) {
        String name = path.getFileName().toString();
        String ext = AssetPaths.SAVE_EXTENSION;
        if (name.startsWith("LIT_") && name.endsWith(ext)) {
            String ts = name.substring("LIT_".length(), name.length() - ext.length());
            try {
                return LocalDateTime.parse(ts, GameSettings.FILE_TS_FORMAT).format(DISPLAY_FORMAT);
            } catch (Exception ignored) {
                return ts;
            }
        }
        return name;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float x = (Gdx.graphics.getWidth() - titleLayout.width) / 2f;
        float y = Gdx.graphics.getHeight() * 0.88f;
        batch.begin();
        titleFont.draw(batch, titleLayout, x, y);
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        uiFont.dispose();
        stage.dispose();
        buttonTexture.dispose();
    }
}
