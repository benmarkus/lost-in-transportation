package com.lostintransportation.view.widgets;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.gateway.interfaces.QueryInterfaceProvider;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Describable;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.view.components.FontLoader;

/**
 * Sub-panel of {@link InfoBoxWidget} that displays tile and structure information.
 */
class InfoPanel extends Table implements Disposable {

    private final QueryInterfaceProvider stateView;
    private final Texture scrollBarTexture;
    private final Texture scrollKnobTexture;
    private final Label infoLabel;
    private final Table contentTable;
    private final ScrollPane infoScrollPane;
    private Tile selectedTile;
    private boolean scrollResetRequested;

    InfoPanel(QueryInterfaceProvider stateView) {
        this.stateView = stateView;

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

        ScrollPane.ScrollPaneStyle scrollPaneStyle = new ScrollPane.ScrollPaneStyle();
        scrollPaneStyle.hScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.hScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));
        scrollPaneStyle.vScroll = new TextureRegionDrawable(new TextureRegion(scrollBarTexture));
        scrollPaneStyle.vScrollKnob = new TextureRegionDrawable(new TextureRegion(scrollKnobTexture));

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = FontLoader.getSecondaryFont(ViewSettings.INFO_BOX_FONT_SIZE, Color.WHITE);
        infoLabel = new Label("", labelStyle);
        infoLabel.setAlignment(Align.topLeft);
        infoLabel.setWrap(false);

        contentTable = new Table();
        contentTable.top().left();
        contentTable.add(infoLabel).left().top();

        infoScrollPane = new ScrollPane(contentTable, scrollPaneStyle);
        infoScrollPane.setFadeScrollBars(false);
        infoScrollPane.setOverscroll(false, false);
        infoScrollPane.setFlickScroll(true);
        infoScrollPane.setScrollingDisabled(false, false);

        add(infoScrollPane).grow();
    }

    void setSelectedTile(Tile tile) {
        if (this.selectedTile != tile) {
            this.selectedTile = tile;
            scrollResetRequested = true;
        }
    }

    Tile getSelectedTile() {
        return selectedTile;
    }

    void update() {
        if (selectedTile == null) {
            showDefaultInfo();
        } else {
            switch (selectedTile.getStructure()) {
            case Barren b      -> showInfoBarren();
            case Road r        -> showInfoRoad(r);
            case EconomySite e -> showInfoEconomySite(e);
            case Forest f      -> showInfoForest(f);
            default            -> showDefaultInfo();
            }
        }

        if (scrollResetRequested) {
            resetScrollPosition();
            scrollResetRequested = false;
        }
    }

    private void showDefaultInfo() {
        infoLabel.setText(renderAttributes(List.<Describable.Attribute>of(
            new Describable.Attribute("Monthly income", stateView.getTotalIncome().toString()),
            new Describable.Attribute("Monthly maintenance", stateView.getTotalMaintenanceCost().toString()),
            new Describable.Attribute("Tick income", stateView.getTickIncome().toString()),
            new Describable.Attribute("Tick maintenance", stateView.getTickMaintenanceCost().toString())
        )));
    }

    private void showInfoBarren() {
        infoLabel.setText("Barren land with no structures.");
    }

    private void showInfoForest(Forest selected) {
        infoLabel.setText("Forest\nLevel " + selected.getLevel() + "\n\nA natural forest area that can spread and grow over time.");
    }

    private void showInfoRoad(Road selected) {
        infoLabel.setText(renderAttributes(selected.describe()));

        if (selected.hasStation()) {
            showInfoStation(selected.getStation());
        } else {
            appendInfoText("\n\nRoad with no station.");
        }

        if (selected.getLeftVehicle() != null) {
            appendInfoText("\n\nLeft lane:");
            showInfoVehicle(selected.getLeftVehicle());
        } else {
            appendInfoText("\n\nLeft lane is empty.");
        }

        if (selected.getRightVehicle() != null) {
            appendInfoText("\n\nRight lane:");
            showInfoVehicle(selected.getRightVehicle());
        } else {
            appendInfoText("\n\nRight lane is empty.");
        }

        appendInfoText("\n\n" + selected.getVehiclesWaitingCount() + " vehicle(s) waiting to enter the road.");
    }

    private void showInfoEconomySite(EconomySite selected) {
        infoLabel.setText(renderAttributes(stateView.getEconomySiteAttributes(selected)));
    }

    private void showInfoStation(Station selected) {
        appendInfoText("\n\n" + renderAttributes(selected.describe()));

        if (selected.getCurrentVehicle() != null) {
            appendInfoText("\n\nVehicle currently at the station:");
            showInfoVehicle(selected.getCurrentVehicle());
        } else {
            appendInfoText("\n\nNo vehicle currently at the station.");
        }
    }

    private void showInfoVehicle(Vehicle selected) {
        appendInfoText("\n" + renderAttributes(selected.describe()));
    }

    private void appendInfoText(String s) {
        infoLabel.setText(infoLabel.getText().toString() + s);
    }

    private String renderAttributes(List<Describable.Attribute> attributes) {
        StringBuilder sb = new StringBuilder();
        for (Describable.Attribute attr : attributes) {
            sb.append(attr.name()).append(": ").append(attr.value()).append("\n");
        }
        return sb.toString().stripTrailing();
    }

    private void resetScrollPosition() {
        contentTable.invalidateHierarchy();
        infoScrollPane.invalidateHierarchy();
        infoScrollPane.layout();
        infoScrollPane.setScrollPercentX(0f);
        infoScrollPane.setScrollPercentY(0f);
        infoScrollPane.updateVisualScroll();
    }

    @Override
    public void dispose() {
        scrollBarTexture.dispose();
        scrollKnobTexture.dispose();
    }
}
