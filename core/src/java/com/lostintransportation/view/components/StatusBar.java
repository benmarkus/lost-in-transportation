package com.lostintransportation.view.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.lostintransportation.controller.GameManager;

/**
 * StatusBar component that displays player information.
 * Currently displays the player's capital.
 */
public class StatusBar extends Table {
    
    private Label statusLabel;
    private BitmapFont font;
    private GameManager gameManager;
    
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
        
        statusLabel = new Label(getStatusText(), labelStyle);
        statusLabel.setAlignment(Align.left);
        
        this.add(statusLabel).pad(10).left().expandX().fillX();
    }
    
    /**
     * Constructs a one-line status text from game state.
     */
    private String getStatusText() {
        String playerName = gameManager.getPlayer().getName();
        int capital = gameManager.getPlayer().getCapital();
        int assetsCount = gameManager.getPlayer().getAssets().size();
        return String.format("Player: %s | Capital: %d | Assets: %d ", playerName, capital, assetsCount);
    }

    /**
     * Update the status display with current game and player data.
     */
    public void updateStatus() {
        statusLabel.setText(getStatusText());
    }
    
    @Override
    public void act(float delta) {
        super.act(delta);
        updateStatus();
    }
    
    public void dispose() {
        font.dispose();
    }
}
