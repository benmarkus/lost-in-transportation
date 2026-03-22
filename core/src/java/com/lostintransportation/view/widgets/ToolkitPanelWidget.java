package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.enums.ToolType;;

public class ToolkitPanelWidget extends Table implements Disposable{
    private final GameManager gameManager;

    private final Texture bgTexture;
    private final Texture btnTexture;

    private final TextButton buildRoadButton;
    private final TextButton buildStationButton;
    private final TextButton demolishStationButton;
    private final TextButton buyBusButton;
    private final TextButton buyTruckButton;

    private float buyBusHighlightTimer;
    private float buyTruckHighlightTimer;

    public ToolkitPanelWidget(GameManager gameManager) {
        this.gameManager = gameManager;

        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.TOOLKIT_PANEL_COLOR);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        Pixmap btnPixmap = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        btnPixmap.setColor(Color.WHITE);
        btnPixmap.fill();
        btnPixmap.setColor(Color.BLACK);
        btnPixmap.fillRectangle(1, 1, 1, 1);
        btnTexture = new Texture(btnPixmap);
        btnPixmap.dispose();
    
        TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = FontLoader.getFont(ViewSettings.TOOLKIT_FONT_SIZE, Color.WHITE);
        style.up = new NinePatchDrawable(new NinePatch(btnTexture, 1, 1, 1, 1));

        this.buildRoadButton = new TextButton("BUILD\nROAD", style);
        buildRoadButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                gameManager.setActiveTool(gameManager.getActiveTool() == ToolType.BUILD_ROAD ? ToolType.NONE : ToolType.BUILD_ROAD);
            }
        });

        this.buildStationButton = new TextButton("BUILD\nSTATION", style);
        buildStationButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                gameManager.setActiveTool(gameManager.getActiveTool() == ToolType.BUILD_STATION ? ToolType.NONE : ToolType.BUILD_STATION);
            }
        });

        this.demolishStationButton = new TextButton("DEMOLISH\nSTATION", style);
        demolishStationButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                gameManager.setActiveTool(gameManager.getActiveTool() == ToolType.DEMOLISH_STATION ? ToolType.NONE : ToolType.DEMOLISH_STATION);
            }
        });

        this.buyBusButton = new TextButton("BUY\nBUSES", style);
        buyBusButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                boolean selectingBuyBus = gameManager.getActiveTool() != ToolType.BUY_BUS;
                gameManager.setActiveTool(selectingBuyBus ? ToolType.BUY_BUS : ToolType.NONE);
                if (selectingBuyBus) {
                    buyBusHighlightTimer = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
                }
            }
        });

        this.buyTruckButton = new TextButton("BUY\nTRUCKS", style);
        buyTruckButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                boolean selectingBuyTruck = gameManager.getActiveTool() != ToolType.BUY_TRUCK;
                gameManager.setActiveTool(selectingBuyTruck ? ToolType.BUY_TRUCK : ToolType.NONE);
                if (selectingBuyTruck) {
                    buyTruckHighlightTimer = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
                }
            }
        });

        add(buildRoadButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buildStationButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(demolishStationButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buyBusButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buyTruckButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (Math.abs(getWidth() - getPrefWidth()) > 0.5f) {
            invalidateHierarchy();
        }

        buyBusHighlightTimer = Math.max(0f, buyBusHighlightTimer - delta);
        buyTruckHighlightTimer = Math.max(0f, buyTruckHighlightTimer - delta);

        ToolType active = gameManager.getActiveTool();
        buildRoadButton.setColor(active == ToolType.BUILD_ROAD ? Color.GREEN : Color.WHITE);
        buildStationButton.setColor(active == ToolType.BUILD_STATION ? Color.GREEN : Color.WHITE);
        demolishStationButton.setColor(active == ToolType.DEMOLISH_STATION ? Color.GREEN : Color.WHITE);
        buyBusButton.setColor((active == ToolType.BUY_BUS || buyBusHighlightTimer > 0f) ? Color.GREEN : Color.WHITE);
        buyTruckButton.setColor((active == ToolType.BUY_TRUCK || buyTruckHighlightTimer > 0f) ? Color.GREEN : Color.WHITE);

        if (active == ToolType.BUY_BUS || active == ToolType.BUY_TRUCK) {
            gameManager.executeActiveVehiclePurchase();
        }
    }

    @Override
    public float getPrefWidth() {
        float infoPanelWidth = Gdx.graphics.getWidth() * 0.23f;
        float sideInset = infoPanelWidth + (2f * 8f);
        return Math.max(0f, Gdx.graphics.getWidth() - (2f * sideInset));
    }

    @Override
    public float getPrefHeight() {
        return ViewSettings.TOOLKIT_PANEL_HEIGHT;
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
        btnTexture.dispose();
    }
}
