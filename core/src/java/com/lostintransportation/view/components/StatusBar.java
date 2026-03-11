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
    
    private Label capitalLabel;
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
        
        capitalLabel = new Label("Capital: " + gameManager.getPlayer().getCapital(), labelStyle);
        capitalLabel.setAlignment(Align.left);
        
        this.add(capitalLabel).pad(10).left();
    }
    
    /**
     * Update the capital display with current player capital.
     */
    public void updateCapital() {
        capitalLabel.setText("Capital: " + gameManager.getPlayer().getCapital());
    }
    
    @Override
    public void act(float delta) {
        super.act(delta);
        updateCapital();
    }
    
    public void dispose() {
        font.dispose();
    }
}
