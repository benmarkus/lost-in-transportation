package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.gateway.commands.BuyBreadTruckCommand;
import com.lostintransportation.gateway.commands.BuyBusCommand;
import com.lostintransportation.gateway.commands.BuyCrudeOilTruckCommand;
import com.lostintransportation.gateway.commands.BuyGrainTruckCommand;
import com.lostintransportation.gateway.commands.BuyLivestockTruckCommand;
import com.lostintransportation.gateway.commands.BuyMeatTruckCommand;
import com.lostintransportation.gateway.commands.BuyMetalTruckCommand;
import com.lostintransportation.gateway.commands.BuyOreTruckCommand;
import com.lostintransportation.gateway.commands.BuyPetrolTruckCommand;
import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.gateway.interfaces.CommandInterfaceProvider;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.view.components.FontLoader;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class TruckShopWidget extends Table implements Disposable
{
    private record VehicleEntry(MoneyAmount price, String iconPath, String spritePath, int spriteSize, Supplier<Command> command) {}

    private static final List<VehicleEntry> ENTRIES = List.of(
        new VehicleEntry(GameSettings.BUS_PURCHASE_PRICE,             AssetPaths.PLAYER_ICON,          AssetPaths.VEHICLE_BUS_ISO_SHEET,   ViewSettings.TRUCK_SHOP_BUS_SPRITE_SIZE,  BuyBusCommand::new),
        new VehicleEntry(GameSettings.TRUCK_PURCHASE_PRICE,           AssetPaths.ICON_GOODS_ORE,       AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyOreTruckCommand::new),
        new VehicleEntry(GameSettings.CRUDE_OIL_TRUCK_PURCHASE_PRICE, AssetPaths.ICON_GOODS_CRUDE_OIL, AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyCrudeOilTruckCommand::new),
        new VehicleEntry(GameSettings.METAL_TRUCK_PURCHASE_PRICE,     AssetPaths.ICON_GOODS_METAL,     AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyMetalTruckCommand::new),
        new VehicleEntry(GameSettings.PETROL_TRUCK_PURCHASE_PRICE,    AssetPaths.ICON_GOODS_PETROL,    AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyPetrolTruckCommand::new),
        new VehicleEntry(GameSettings.LIVESTOCK_TRUCK_PURCHASE_PRICE, AssetPaths.ICON_GOODS_LIVESTOCK, AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyLivestockTruckCommand::new),
        new VehicleEntry(GameSettings.GRAIN_TRUCK_PURCHASE_PRICE,     AssetPaths.ICON_GOODS_GRAIN,     AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyGrainTruckCommand::new),
        new VehicleEntry(GameSettings.BREAD_TRUCK_PURCHASE_PRICE,     AssetPaths.ICON_GOODS_BREAD,     AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyBreadTruckCommand::new),
        new VehicleEntry(GameSettings.MEAT_TRUCK_PURCHASE_PRICE,      AssetPaths.ICON_GOODS_MEAT,      AssetPaths.VEHICLE_TRUCK_ISO_SHEET, ViewSettings.TRUCK_SHOP_SPRITE_SIZE,      BuyMeatTruckCommand::new)
    );

    private final CommandInterfaceProvider gateway;
    private final Consumer<String>         onFailure;
    private final Texture                  bgTexture;
    private final Texture                  cardTexture;
    private final Texture                  buyBtnTexture;
    private final Texture                  buyBtnDownTexture;
    private final List<Texture>            spriteSheets  = new ArrayList<>();
    private final TextureRegion[]          spritePreviews;
    private final List<Texture>            iconTextures  = new ArrayList<>();
    private final List<TextButton>         buyButtons    = new ArrayList<>();
    private final float[]                  highlightTimers;
    private final Color                    tmpColor      = new Color();

    public TruckShopWidget(CommandInterfaceProvider gateway, QueryInterfaceProvider stateView, Consumer<String> onFailure) {
        this.gateway         = gateway;
        this.onFailure       = onFailure;
        this.highlightTimers = new float[ENTRIES.size()];
        this.spritePreviews  = new TextureRegion[ENTRIES.size()];

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0.08f, 0.08f, 0.10f, 0.96f));
        pm.fill();
        bgTexture = new Texture(pm);

        pm.setColor(new Color(0.18f, 0.18f, 0.22f, 1f));
        pm.fill();
        cardTexture = new Texture(pm);

        pm.setColor(new Color(0.15f, 0.55f, 0.15f, 1f));
        pm.fill();
        buyBtnTexture = new Texture(pm);

        pm.setColor(new Color(0.08f, 0.35f, 0.08f, 1f));
        pm.fill();
        buyBtnDownTexture = new Texture(pm);
        pm.dispose();

        setBackground(new TextureRegionDrawable(bgTexture));

        Map<String, Texture> sheetCache = new LinkedHashMap<>();
        for (int i = 0; i < ENTRIES.size(); i++) {
            String path   = ENTRIES.get(i).spritePath();
            Texture sheet = sheetCache.computeIfAbsent(path, p -> new Texture(Gdx.files.internal(p)));
            int frameW    = sheet.getWidth() / ViewSettings.VEHICLE_DIRECTION_COUNT;
            spritePreviews[i] = new TextureRegion(sheet, frameW * 2, 0, frameW, frameW);
            iconTextures.add(new Texture(Gdx.files.internal(ENTRIES.get(i).iconPath())));
        }
        spriteSheets.addAll(sheetCache.values());

        buildLayout();
        setVisible(false);
    }

    public void show() { setVisible(true); }
    public void hide() { setVisible(false); }

    @Override
    public void act(float delta) {
        super.act(delta);
        float duration = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
        for (int i = 0; i < buyButtons.size(); i++) {
            highlightTimers[i] = Math.max(0f, highlightTimers[i] - delta);
            float mix = duration > 0f ? highlightTimers[i] / duration : 0f;
            buyButtons.get(i).setColor(tmpColor.set(Color.WHITE).lerp(Color.YELLOW, mix));
        }
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
        cardTexture.dispose();
        buyBtnTexture.dispose();
        buyBtnDownTexture.dispose();
        for (Texture t : spriteSheets) t.dispose();
        for (Texture t : iconTextures)  t.dispose();
    }

    private void buildLayout() {
        pad(ViewSettings.TRUCK_SHOP_PAD);

        TextButton.TextButtonStyle closeStyle = new TextButton.TextButtonStyle();
        closeStyle.font = FontLoader.getFont(ViewSettings.HUD_CLOSE_BUTTON_FONT_SIZE, Color.WHITE);
        closeStyle.up   = new TextureRegionDrawable(bgTexture);
        TextButton closeButton = new TextButton(ViewSettings.HUD_CLOSE_BUTTON_TEXT, closeStyle);
        closeButton.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { hide(); }
        });

        Label.LabelStyle titleStyle = new Label.LabelStyle();
        titleStyle.font = FontLoader.getFont(ViewSettings.TRUCK_SHOP_TITLE_FONT_SIZE, Color.WHITE);
        Label titleLabel = new Label("VEHICLE SHOP", titleStyle);

        Table header = new Table();
        header.add(titleLabel).expandX().center();
        header.add(closeButton).size(ViewSettings.HUD_CLOSE_BUTTON_SIZE);
        add(header).expandX().fillX().row();

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = FontLoader.getFont(ViewSettings.TRUCK_SHOP_FONT_SIZE, Color.WHITE);
        btnStyle.up   = new TextureRegionDrawable(buyBtnTexture);
        btnStyle.down = new TextureRegionDrawable(buyBtnDownTexture);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = FontLoader.getFont(ViewSettings.TRUCK_SHOP_FONT_SIZE, Color.WHITE);

        Table cardRow = new Table();
        cardRow.pad(4f);

        for (int i = 0; i < ENTRIES.size(); i++) {
            VehicleEntry entry = ENTRIES.get(i);
            Texture      icon  = iconTextures.get(i);
            final int    idx   = i;

            int drawSize = entry.spriteSize();
            int cellSize = ViewSettings.TRUCK_SHOP_SPRITE_SIZE;
            float spriteOffset = (cellSize - drawSize) / 2f;

            Image spriteImg = new Image(spritePreviews[i]);
            spriteImg.setSize(drawSize, drawSize);
            spriteImg.setPosition(spriteOffset, spriteOffset);

            Group spriteGroup = new Group();
            spriteGroup.setSize(cellSize, cellSize);
            spriteGroup.addActor(spriteImg);

            TextButton buyButton = new TextButton("BUY", btnStyle);
            buyButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    CommandResult result = gateway.dispatch(entry.command().get());
                    if (result instanceof CommandResult.Failure f) {
                        onFailure.accept(f.reason());
                    } else {
                        highlightTimers[idx] = ViewSettings.PURCHASE_BUTTON_HIGHLIGHT_SECONDS;
                    }
                }
            });
            buyButtons.add(buyButton);

            Table infoRow = new Table();
            infoRow.add(new Image(new TextureRegion(icon))).size(ViewSettings.TRUCK_SHOP_CARD_ICON_SIZE).padRight(4f);
            infoRow.add(new Label(entry.price().toString(), labelStyle));

            Table cardContent = new Table();
            cardContent.top();
            cardContent.setBackground(new TextureRegionDrawable(cardTexture));
            cardContent.pad(6f);
            cardContent.add(spriteGroup).size(cellSize).row();
            cardContent.add(buyButton).padTop(4f).expandX().fillX().row();
            cardContent.add(infoRow).padTop(4f).row();

            cardRow.add(cardContent)
                .pad(ViewSettings.TRUCK_SHOP_CARD_PAD)
                .width(ViewSettings.TRUCK_SHOP_CARD_WIDTH)
                .height(ViewSettings.TRUCK_SHOP_CARD_HEIGHT)
                .fillY();
        }

        ScrollPane scroll = new ScrollPane(cardRow);
        scroll.setScrollingDisabled(false, true);
        scroll.setFadeScrollBars(false);
        add(scroll).width(ViewSettings.TRUCK_SHOP_SCROLL_WIDTH).row();
    }
}
