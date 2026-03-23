package com.lostintransportation.view.widgets;

import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.view.components.FontLoader;

/**
 * HUD widget that displays information about the selected object or game state.
 * Takes up approximately 45% of the game window height and is positioned above
 * the date widget.
 * <p>
 * Must be {@link #dispose() disposed} to release the background texture and
 * font.
 * </p>
 */
public class InfoBoxWidget extends Table implements Disposable {
    private final GameManager gameManager;
    private final Texture bgTexture;
    private final Texture scrollBarTexture;
    private final Texture scrollKnobTexture;
    private final Label infoLabel;
    private final Table contentTable;
    private final ScrollPane infoScrollPane;
    private Tile selectedTile;
    private boolean scrollResetRequested;

    private float prefWidth;
    private float prefHeight;

    /**
     * Creates the info box widget with 45% of window height.
     *
     * @param gameManager the game manager used to poll game state
     */
    public InfoBoxWidget(GameManager gameManager) {
        this.gameManager = gameManager;
        this.prefWidth = Gdx.graphics.getWidth() * 0.30f;
        this.prefHeight = Gdx.graphics.getHeight() * 0.45f;

        Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        bg.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        bg.fill();
        bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
        bg.fillRectangle(1, 1, 1, 1);
        bgTexture = new Texture(bg);
        bg.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

        Pixmap scrollBarPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        scrollBarPixmap.setColor(1f, 1f, 1f, 0.18f);
        scrollBarPixmap.fill();
        scrollBarTexture = new Texture(scrollBarPixmap);
        scrollBarPixmap.dispose();

        Pixmap scrollKnobPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        scrollKnobPixmap.setColor(1f, 1f, 1f, 0.55f);
        scrollKnobPixmap.fill();
        scrollKnobTexture = new Texture(scrollKnobPixmap);
        scrollKnobPixmap.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);
        infoLabel = new Label("", labelStyle);
        infoLabel.setAlignment(Align.topLeft);
        infoLabel.setWrap(false);

        ScrollPane.ScrollPaneStyle scrollPaneStyle = new ScrollPane.ScrollPaneStyle();
        scrollPaneStyle.hScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.hScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));
        scrollPaneStyle.vScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.vScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));

        contentTable = new Table();
        contentTable.top().left();
        contentTable.add(infoLabel).left().top();

        infoScrollPane = new ScrollPane(contentTable, scrollPaneStyle);
        infoScrollPane.setFadeScrollBars(false);
        infoScrollPane.setOverscroll(false, false);
        infoScrollPane.setFlickScroll(true);
        infoScrollPane.setScrollingDisabled(false, false);

        top().left();
        add(infoScrollPane).grow().pad(12f).left().top();
    }

    public void setSelectedObject(Tile selectedTile) {
        if (this.selectedTile != selectedTile) {
            this.selectedTile = selectedTile;
            scrollResetRequested = true;
        }
    }

    public Tile getSelectedObject() {
        return selectedTile;
    }

    @Override
    public float getPrefWidth() {
        prefWidth = Gdx.graphics.getWidth() * 0.23f;
        return prefWidth;
    }

    @Override
    public float getPrefHeight() {
        prefHeight = Gdx.graphics.getHeight() * 0.45f;
        return prefHeight;
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        // Update size dynamically based on window size changes
        setSize(getPrefWidth(), getPrefHeight());

        // Update the info display based on the selected object
        if (selectedTile == null) {
            showDefaultInfo();
        } else {
            switch (selectedTile.getStructure()) {
            case Barren b         -> showInfoBarren(selectedTile.getSurfaceType());
            case Road r           -> showInfoRoad(r);
            case EconomySite e    -> showInfoEconomySite(e);
            case Forest f         -> showInfoForest(f);
            default               -> showDefaultInfo();
            }
        }

        if (scrollResetRequested) {
            resetScrollPosition();
            scrollResetRequested = false;
        }
    }

    private void showDefaultInfo() {
        int totalIncome = gameManager.getPlayerController().getTotalIncome();
        int totalMaintenanceCost = gameManager.getPlayerController().getTotalMaintenanceCost();
        double tickIncome = totalIncome / (double) GameSettings.TICKS_PER_MONTH;
        double tickMaintenanceCost = totalMaintenanceCost / (double) GameSettings.TICKS_PER_MONTH;
        infoLabel.setText(String.format(
            "Monthly income: %d\n\n" +
            "Monthly maintenance cost: %d\n\n" +
            "Current income: %.2f\n\n" +
            "Current maintenance cost: %.2f",
            totalIncome,
            totalMaintenanceCost,
            tickIncome,
            tickMaintenanceCost
        ));
    }

    private void showInfoBarren(SurfaceType surfaceType) {
        infoLabel.setText("Barren land with no structures.\n\nSurface type: " + surfaceType);
    }
    
    private void showInfoForest(Forest selected) {
        infoLabel.setText("Forest\nLevel " + selected.getLevel() + ")\n\nA natural forest area that can spread and grow over time.");
    }

    private void showInfoRoad(Road selected) {
        infoLabel.setText("Road maintanenance cost: " + selected.getMaintenanceCost());

        if (selected.hasStation()) {
            showInfoStation(selected.getStation());
        } else {
            appendInfoText("\n\nRoad with no station.");
        }

        if (selected.getLeftVehicle() != null) {
            appendInfoText("\n\nLeft lane:");
            showInfoVehicle(selected.getLeftVehicle());
        }
        else {
            appendInfoText("\n\nLeft lane is empty.");
        }

        if (selected.getRightVehicle() != null) {
            appendInfoText("\n\nRight lane:");
            showInfoVehicle(selected.getRightVehicle());
        }
        else {
            appendInfoText("\n\nRight lane is empty.");
        }

        appendInfoText("\n\n" + selected.getVehiclesWaitingCount() + " vehicle(s) waiting to enter the road.");
    }
    
    private void showInfoEconomySite(EconomySite selected) {
        infoLabel.setText(selected.getType() + ": " + selected.getName());

        ArrayList<Tile> relatedSites = gameManager.getSitesByName(selected.getName());

        Set<GoodsType> inputAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> inputTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> outputAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Integer> outputTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> productionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> productionTotals = new EnumMap<>(GoodsType.class);
        Set<GoodsType> consumptionAllowed = EnumSet.noneOf(GoodsType.class);
        Map<GoodsType, Float> consumptionTotals = new EnumMap<>(GoodsType.class);
        int totalPopulation = 0;

        for (Tile siteTile : relatedSites) {
            EconomySite economySite = (EconomySite) siteTile.getStructure();
            inputAllowed.addAll(economySite.getInputAllowed());
            sumGoodsAmounts(inputTotals, economySite.getInputView(), economySite.getInputAllowed());
            outputAllowed.addAll(economySite.getOutputAllowed());
            sumGoodsAmounts(outputTotals, economySite.getOutputView(), economySite.getOutputAllowed());
            productionAllowed.addAll(economySite.getProductionAllowed());
            sumRates(productionTotals, economySite.getProductionView(), economySite.getProductionAllowed());
            consumptionAllowed.addAll(economySite.getConsumptionAllowed());
            sumRates(consumptionTotals, economySite.getConsumptionView(), economySite.getConsumptionAllowed());
            if (economySite instanceof City city) {
                totalPopulation += city.getPopulation();
            }
        }

        if (selected instanceof City) {
            appendInfoText("\n\nPopulation: " + totalPopulation);
        }
        appendInfoText("\n\nInput storage:");
        showStorageTotals(inputAllowed, inputTotals);
        appendInfoText("\n\nOutput storage:");
        showStorageTotals(outputAllowed, outputTotals);
        appendInfoText("\n\nProduction component:");
        showComponent(productionAllowed, productionTotals);
        appendInfoText("\n\nConsumption component:");
        showComponent(consumptionAllowed, consumptionTotals);
    }

    private void sumGoodsAmounts(Map<GoodsType, Integer> totals, Map<GoodsType, Goods> view, Set<GoodsType> allowedTypes) {
        allowedTypes.forEach(type -> {
            Goods goods = view.get(type);
            int amount = goods != null ? goods.getAmount() : 0;
            totals.merge(type, amount, Integer::sum);
        });
    }

    private void sumRates(Map<GoodsType, Float> totals, Map<GoodsType, Float> view, Set<GoodsType> allowedTypes) {
        allowedTypes.forEach(type -> {
            float rate = view.getOrDefault(type, 0f);
            totals.merge(type, rate, Float::sum);
        });
    }

    private void showStorageTotals(Set<GoodsType> allowedTypes, Map<GoodsType, Integer> totals) {
        if (allowedTypes.isEmpty()) {
            appendInfoText("\n  - none");
            return;
        }

        allowedTypes.stream().sorted().forEach(type -> {
            int amount = totals.getOrDefault(type, 0);
            appendInfoText(String.format("\n  - %s: amount=%d", type, amount));
        });
    }

    private void showComponent(Set<GoodsType> allowedTypes, Map<GoodsType, Float> view) {
        if (allowedTypes.isEmpty()) {
            appendInfoText("\n  - none");
            return;
        }

        allowedTypes.stream().sorted().forEach(type -> {
            float rate = view.getOrDefault(type, 0f);
            appendInfoText(String.format("\n  - %s: rate=%.2f", type, rate));
        });
    }

    private void appendInfoText(String s) {
        infoLabel.setText(infoLabel.getText().toString() + s);
    }

    private void resetScrollPosition() {
        contentTable.invalidateHierarchy();
        infoScrollPane.invalidateHierarchy();
        infoScrollPane.layout();
        infoScrollPane.setScrollPercentX(0f);
        infoScrollPane.setScrollPercentY(0f);
        infoScrollPane.updateVisualScroll();
    }

    private void showInfoStation(Station selected) {
        appendInfoText("\n\nStation maintanenance cost: " + selected.getMaintenanceCost());

        if (selected.getCurrentVehicle() != null) {
            appendInfoText("\n\nVehicle currently at the station:");
            showInfoVehicle(selected.getCurrentVehicle());
        }
        else {
            appendInfoText("\n\nNo vehicle currently at the station.");
        }
    }

    private void showInfoVehicle(Vehicle selected) {
        appendInfoText("\n" + selected.getType() + "-" + selected.getId() + ":\n speed: " + selected.getSpeed() + "\n maintanance cost: " + selected.getMaintananceCost() + "\n level: " + selected.getLevel() + "\n state: " + selected.getState());
    }

    @Override
    public void dispose() {
        bgTexture.dispose();
        scrollBarTexture.dispose();
        scrollKnobTexture.dispose();
    }
}
