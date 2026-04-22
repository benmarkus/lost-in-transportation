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

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.UIStringLiterals;
import com.lostintransportation.commands.BuyBusCommand;
import com.lostintransportation.commands.BuyTruckCommand;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.model.interfaces.CommandResult;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ToolkitPanelWidget extends Table implements Disposable
{
    @SuppressWarnings("unused") // used inside anonymous ChangeListener instances
    private final CommandInterfaceProvider gateway;
    private final Supplier<ToolType> getActiveTool;
    @SuppressWarnings("unused") // used inside anonymous ChangeListener instances
    private final Consumer<ToolType> setActiveTool;
    @SuppressWarnings("unused") // used inside anonymous ChangeListener instances
    private final Consumer<String> onFailure;
    private final Texture bgTexture;
    private final Texture btnTexture;
    private final TextButton buildRoadButton;
    private final TextButton buildStationButton;
    private final TextButton buyBusButton;
    private final TextButton buyTruckButton;
    private float buyBusHighlightTimer = 0f;
    private float buyTruckHighlightTimer = 0f;
    private final Color tmpColor = new Color();

    public ToolkitPanelWidget(CommandInterfaceProvider gateway, Supplier<ToolType> getActiveTool, Consumer<ToolType> setActiveTool, Consumer<String> onFailure) {
        this.gateway = gateway;
        this.getActiveTool = getActiveTool;
        this.setActiveTool = setActiveTool;
        this.onFailure = onFailure;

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
                setActiveTool.accept(getActiveTool.get() == ToolType.BUILD_ROAD ? ToolType.NONE : ToolType.BUILD_ROAD);
            }
        });
        TooltipWidget.attach(buildRoadButton, UIStringLiterals.BUILD_ROAD_TOOLTIP_TEXT, GameSettings.ROAD_PURCHASE_PRICE, GameSettings.ROAD_MAINTENANCE_COST);

        this.buildStationButton = new TextButton("BUILD\nSTATION", style);
        buildStationButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                setActiveTool.accept(getActiveTool.get() == ToolType.BUILD_STATION ? ToolType.NONE : ToolType.BUILD_STATION);
            }
        });
        TooltipWidget.attach(buildStationButton, UIStringLiterals.BUILD_STATION_TOOLTIP_TEXT, GameSettings.STATION_PURCHASE_PRICE, GameSettings.STATION_MAINTENANCE_COST);

        this.buyBusButton = new TextButton("BUY\nBUSES", style);
        buyBusButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                CommandResult result = gateway.dispatch(new BuyBusCommand());
                setActiveTool.accept(ToolType.NONE);
                if (result instanceof CommandResult.Failure f) onFailure.accept(f.reason());
                buyBusHighlightTimer = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
            }
        });

        this.buyTruckButton = new TextButton("BUY\nTRUCKS", style);
        buyTruckButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor){
                CommandResult result = gateway.dispatch(new BuyTruckCommand());
                setActiveTool.accept(ToolType.NONE);
                if (result instanceof CommandResult.Failure f) onFailure.accept(f.reason());
                buyTruckHighlightTimer = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
            }
        });

        add(buildRoadButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buildStationButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buyBusButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buyTruckButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (Math.abs(getWidth() - getPrefWidth()) > 0.5f) {
            invalidateHierarchy();
        }

        ToolType active = getActiveTool.get();
        buildRoadButton.setColor(active == ToolType.BUILD_ROAD ? Color.GREEN : Color.WHITE);
        buildStationButton.setColor(active == ToolType.BUILD_STATION ? Color.GREEN : Color.WHITE);

        buyBusHighlightTimer = Math.max(0f, buyBusHighlightTimer - delta);
        buyTruckHighlightTimer = Math.max(0f, buyTruckHighlightTimer - delta);
        float highlightDuration = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
        float busMix = highlightDuration > 0f ? (buyBusHighlightTimer / highlightDuration) : 0f;
        float truckMix = highlightDuration > 0f ? (buyTruckHighlightTimer / highlightDuration) : 0f;

        buyBusButton.setColor(tmpColor.set(Color.WHITE).lerp(Color.GREEN, busMix));
        buyTruckButton.setColor(tmpColor.set(Color.WHITE).lerp(Color.GREEN, truckMix));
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
