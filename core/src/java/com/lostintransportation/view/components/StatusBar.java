package com.lostintransportation.view.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.lostintransportation.controller.GameManager;

/**
 * StatusBar component that displays player information.
 * Currently displays the player's capital.
 */
public class StatusBar extends Table {
    
    private Label playerLabel;
    private Label capitalLabel;
    private Label assetsLabel;
    private Label incomeLabel;
    private BitmapFont font;
    private GameManager gameManager;
    private Texture moneyIconTexture;
    private Texture assetsIconTexture;
    private Texture playerIconTexture;
    private Texture incomeIconTexture;
    private Texture statusBarBackgroundTexture;
    
    public StatusBar(GameManager gameManager) {
        this.gameManager = gameManager;
        
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/04b_30__.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = 18;
        params.color = Color.WHITE;
        font = generator.generateFont(params);
        generator.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;

        Pixmap backgroundPixmap = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        backgroundPixmap.setColor(Color.WHITE);
        backgroundPixmap.fill();
        backgroundPixmap.setColor(Color.BLACK);
        backgroundPixmap.fillRectangle(1, 1, 1, 1);
        statusBarBackgroundTexture = new Texture(backgroundPixmap);
        backgroundPixmap.dispose();
        this.setBackground(new NinePatchDrawable(new NinePatch(statusBarBackgroundTexture, 1, 1, 1, 1)));

        moneyIconTexture = new Texture(Gdx.files.internal("icons/LIT_icons_money.png"));
        Image moneyIcon = new Image(moneyIconTexture);
        playerIconTexture = new Texture(Gdx.files.internal("icons/LIT_icons_player.png"));
        Image playerIcon = new Image(playerIconTexture);
        assetsIconTexture = new Texture(Gdx.files.internal("icons/LIT_icons_assets.png"));
        Image assetsIcon = new Image(assetsIconTexture);
        incomeIconTexture = new Texture(Gdx.files.internal("icons/LIT_icons_income.png"));
        Image incomeIcon = new Image(incomeIconTexture);

        moneyIcon.setScaling(Scaling.fit);
        playerIcon.setScaling(Scaling.fit);
        assetsIcon.setScaling(Scaling.fit);
        incomeIcon.setScaling(Scaling.fit);

        playerLabel = new Label(getPlayerText(), labelStyle);
        playerLabel.setAlignment(Align.left);

        capitalLabel = new Label(getCapitalText(), labelStyle);
        capitalLabel.setAlignment(Align.left);

        assetsLabel = new Label(getAssetsText(), labelStyle);
        assetsLabel.setAlignment(Align.left);

        incomeLabel = new Label(getIncomeText(), labelStyle);
        incomeLabel.setAlignment(Align.left);

        this.add(playerIcon).size(24, 24).pad(10, 10, 10, 4).left();
        this.add(playerLabel).pad(10, 10, 10, 4).left().expandX().fillX();
        this.add(moneyIcon).size(24, 24).pad(10, 0, 10, 4).left();
        this.add(capitalLabel).pad(10, 0, 10, 10).left().expandX().fillX();
        this.add(assetsIcon).size(24, 24).pad(10, 0, 10, 4).left();
        this.add(assetsLabel).pad(10, 0, 10, 10).left().expandX().fillX();
        this.add(incomeIcon).size(24, 24).pad(10, 0, 10, 4).left();
        this.add(incomeLabel).pad(10, 0, 10, 10).left().expandX().fillX();
    }
    
    private String getPlayerText() {
        String playerName = gameManager.getPlayer().getName();
        return String.format("Player: %s ", playerName);
    }

    private String getCapitalText() {
        int capital = gameManager.getPlayer().getCapital();
        return String.format("Capital: %d ", capital);
    }

    private String getAssetsText() {
        int assetsCount = gameManager.getPlayer().getAssets().size();
        return String.format("Assets: %d", assetsCount);
    }

    private String getIncomeText() {
        //int incomeAmount = gameManager.getCurrentIncome();
        return String.format("Income: ??");
    }

    /**
     * Update the status display with current game and player data.
     */
    public void updateStatus() {
        playerLabel.setText(getPlayerText());
        capitalLabel.setText(getCapitalText());
        assetsLabel.setText(getAssetsText());
        incomeLabel.setText(getIncomeText());
    }
    
    @Override
    public void act(float delta) {
        super.act(delta);
        updateStatus();
    }
    
    public void dispose() {
        font.dispose();
        moneyIconTexture.dispose();
        assetsIconTexture.dispose();
        playerIconTexture.dispose();
        incomeIconTexture.dispose();
        statusBarBackgroundTexture.dispose();
    }
}
