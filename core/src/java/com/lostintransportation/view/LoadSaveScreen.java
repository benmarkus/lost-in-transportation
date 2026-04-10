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
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.lostintransportation.config.UIStringLiterals;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.services.persistence.PersistenceService;
import com.lostintransportation.services.persistence.SaveMetadata;
import com.lostintransportation.view.components.FontLoader;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public class LoadSaveScreen implements Screen
{
    private final Consumer<Path> onLoad;
    private final Runnable onBack;

    private List<SaveMetadata> saves;
    private int currentPage;

    private Stage stage;
    private Table entriesTable;
    private TextButton prevButton;
    private TextButton nextButton;

    private SpriteBatch batch;
    private BitmapFont titleFont;
    private BitmapFont uiFont;
    private BitmapFont detailFont;
    private GlyphLayout titleLayout;
    private Texture buttonTexture;
    private Texture thumbnailPlaceholderTexture;
    private Label pageLabel;

    private TextButton.TextButtonStyle navButtonStyle;
    private Button.ButtonStyle entryButtonStyle;
    private NinePatchDrawable entryBackground;
    private Label.LabelStyle nameLabelStyle;
    private Label.LabelStyle detailLabelStyle;
    private Label.LabelStyle outdatedLabelStyle;

    public LoadSaveScreen(Consumer<Path> onLoad, Runnable onBack) {
        this.onLoad = onLoad;
        this.onBack = onBack;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        titleFont  = FontLoader.getFont(ViewSettings.LOAD_SAVE_TITLE_FONT_SIZE,  Color.WHITE);
        uiFont     = FontLoader.getFont(ViewSettings.LOAD_SAVE_BUTTON_FONT_SIZE, Color.WHITE);
        detailFont = FontLoader.getSecondaryFont(ViewSettings.LOAD_SAVE_DETAIL_FONT_SIZE, Color.LIGHT_GRAY);
        titleLayout = new GlyphLayout(titleFont, UIStringLiterals.LOAD_SAVE_TITLE);

        initStyles();

        saves = PersistenceService.listSaveMetadata();
        currentPage = 0;

        buildLayout();
        populatePage();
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

    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        uiFont.dispose();
        detailFont.dispose();
        stage.dispose();
        buttonTexture.dispose();
        thumbnailPlaceholderTexture.dispose();
    }

    private void initStyles() {
        int border = 2, size = 10;
        Pixmap btnPixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        btnPixmap.setColor(Color.WHITE);
        btnPixmap.fill();
        btnPixmap.setColor(0.2f, 0.2f, 0.2f, 1f);
        btnPixmap.fillRectangle(border, border, size - border * 2, size - border * 2);
        buttonTexture = new Texture(btnPixmap);
        btnPixmap.dispose();

        entryBackground = new NinePatchDrawable(new NinePatch(buttonTexture, border, border, border, border));

        navButtonStyle      = new TextButton.TextButtonStyle();
        navButtonStyle.font = uiFont;
        navButtonStyle.up   = entryBackground;

        entryButtonStyle    = new Button.ButtonStyle();
        entryButtonStyle.up = entryBackground;

        nameLabelStyle    = new Label.LabelStyle(uiFont,     Color.WHITE);
        detailLabelStyle  = new Label.LabelStyle(detailFont, Color.WHITE);
        outdatedLabelStyle = new Label.LabelStyle(uiFont,    Color.RED);

        Pixmap thumbPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        thumbPixmap.setColor(0.3f, 0.3f, 0.3f, 1f);
        thumbPixmap.fill();
        thumbnailPlaceholderTexture = new Texture(thumbPixmap);
        thumbPixmap.dispose();
    }

    private void buildLayout() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();

        entriesTable = new Table();
        root.add(entriesTable).padTop(120).width(560);
        root.row();

        Table navRow = new Table();

        prevButton = new TextButton(UIStringLiterals.LOAD_SAVE_PREV_BUTTON, navButtonStyle);
        prevButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                currentPage--;
                populatePage();
            }
        });

        pageLabel = new Label("", nameLabelStyle);

        nextButton = new TextButton(UIStringLiterals.LOAD_SAVE_NEXT_BUTTON, navButtonStyle);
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

        TextButton backButton = new TextButton(UIStringLiterals.LOAD_SAVE_BACK_BUTTON, navButtonStyle);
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
            entriesTable.add(new Label(UIStringLiterals.LOAD_SAVE_EMPTY_TEXT, detailLabelStyle));
        } else {
            int start = currentPage * ViewSettings.LOAD_SAVE_PAGE_SIZE;
            int end   = Math.min(start + ViewSettings.LOAD_SAVE_PAGE_SIZE, saves.size());
            for (int i = start; i < end; i++) {
                entriesTable.add(buildSaveEntry(saves.get(i)))
                    .width(560).height(ViewSettings.LOAD_SAVE_ENTRY_HEIGHT).padBottom(10);
                entriesTable.row();
            }
        }

        pageLabel.setText("Page " + (currentPage + 1) + " / " + totalPages);
        prevButton.setVisible(currentPage > 0);
        nextButton.setVisible(currentPage < totalPages - 1);
    }

    private Actor buildSaveEntry(SaveMetadata meta) {
        Button entry = new Button(entryButtonStyle);

        // Left: thumbnail + player name, centred vertically as a unit
        Table leftPanel = new Table();
        leftPanel.center();
        leftPanel.add(new Image(thumbnailPlaceholderTexture)).size(ViewSettings.LOAD_SAVE_THUMBNAIL_SIZE).pad(10);
        leftPanel.add(new Label(meta.playerName, nameLabelStyle)).padLeft(8);

        // Right: three detail rows distributed across the full entry height
        Table rightPanel = new Table();
        rightPanel.right().padRight(12);
        rightPanel.add(new Label(UIStringLiterals.LOAD_SAVE_DATE_PREFIX    + meta.inGameDate, detailLabelStyle)).right().expandY().bottom();
        rightPanel.row();
        rightPanel.add(new Label(UIStringLiterals.LOAD_SAVE_CAPITAL_PREFIX + meta.capital,    detailLabelStyle)).right().expandY();
        rightPanel.row();
        rightPanel.add(new Label(UIStringLiterals.LOAD_SAVE_ASSETS_PREFIX  + meta.assetCount, detailLabelStyle)).right().expandY().top();

        entry.add(leftPanel).expandY().fillY().left();
        entry.add(rightPanel).expandX().fillX().fillY();

        if (!meta.compatible) {
            entry.setColor(1f, 1f, 1f, 0.35f);

            Label warning = new Label(UIStringLiterals.LOAD_SAVE_OUTDATED_TEXT, outdatedLabelStyle);
            warning.setWrap(true);
            warning.setAlignment(Align.center);

            Table overlay = new Table();
            overlay.center();
            overlay.add(warning).center().width(480);

            Stack stack = new Stack();
            stack.add(entry);
            stack.add(overlay);
            return stack;
        }

        entry.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onLoad.accept(meta.path);
            }
        });

        return entry;
    }
}
