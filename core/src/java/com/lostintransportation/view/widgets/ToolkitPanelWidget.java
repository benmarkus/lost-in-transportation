package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
<<<<<<< core/src/java/com/lostintransportation/view/widgets/ToolkitPanelWidget.java

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.UIStringLiterals;
import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.commands.BuyBusCommand;
import com.lostintransportation.commands.BuyTruckCommand;
import com.lostintransportation.commands.interfaces.CommandInterfaceProvider;
import com.lostintransportation.view.components.FontLoader;
import com.lostintransportation.model.enums.ToolType;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ToolkitPanelWidget extends Table implements Disposable
{
    private final Supplier<ToolType>  getActiveTool;
    @SuppressWarnings("unused")
    private final Consumer<ToolType>  setActiveTool;
    private final Texture             bgTexture;
    private final Texture             btnTexture;
    private final Texture             vehicleIconTexture;
    private final TextButton          buildRoadButton;
    private final TextButton          buildStationButton;
    private final ImageButton         buyVehiclesButton;

    public ToolkitPanelWidget(Supplier<ToolType> getActiveTool, Consumer<ToolType> setActiveTool, Runnable openVehicleShop) {
        this.getActiveTool = getActiveTool;
        this.setActiveTool = setActiveTool;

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
        style.up   = new NinePatchDrawable(new NinePatch(btnTexture, 1, 1, 1, 1));

        this.buildRoadButton = new TextButton("BUILD\nROAD", style);
        buildRoadButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setActiveTool.accept(getActiveTool.get() == ToolType.BUILD_ROAD ? ToolType.NONE : ToolType.BUILD_ROAD);
            }
        });
        TooltipWidget.attach(buildRoadButton, UIStringLiterals.BUILD_ROAD_TOOLTIP_TEXT, GameSettings.ROAD_PURCHASE_PRICE, GameSettings.ROAD_MAINTENANCE_COST);

        this.buildStationButton = new TextButton("BUILD\nSTATION", style);
        buildStationButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setActiveTool.accept(getActiveTool.get() == ToolType.BUILD_STATION ? ToolType.NONE : ToolType.BUILD_STATION);
            }
        });
        TooltipWidget.attach(buildStationButton, UIStringLiterals.BUILD_STATION_TOOLTIP_TEXT, GameSettings.STATION_PURCHASE_PRICE, GameSettings.STATION_MAINTENANCE_COST);

        vehicleIconTexture = new Texture(Gdx.files.internal(AssetPaths.WINDOW_ICON_WHITE));
        TextureRegionDrawable iconDrawable = new TextureRegionDrawable(new TextureRegion(vehicleIconTexture));

        ImageButton.ImageButtonStyle vehicleShopStyle = new ImageButton.ImageButtonStyle();
        vehicleShopStyle.up       = new NinePatchDrawable(new NinePatch(btnTexture, 1, 1, 1, 1));
        vehicleShopStyle.imageUp  = iconDrawable;

        this.buyVehiclesButton = new ImageButton(vehicleShopStyle);
        buyVehiclesButton.getImage().setColor(Color.WHITE);
        buyVehiclesButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setActiveTool.accept(ToolType.NONE);
                openVehicleShop.run();
            }
        });

        add(buildRoadButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buildStationButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
        add(buyVehiclesButton).pad(ViewSettings.TOOLKIT_BUTTON_PAD).size(ViewSettings.TOOLKIT_BUTTON_SIZE);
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
        vehicleIconTexture.dispose();
    }
}
