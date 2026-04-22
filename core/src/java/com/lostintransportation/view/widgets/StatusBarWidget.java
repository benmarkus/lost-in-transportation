package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;

/**
 * Bottom HUD widget for player status values.
 */
public class StatusBarWidget extends Table implements Disposable
{
    private final QueryInterfaceProvider stateView;

    private final Texture moneyIconTexture;
    private final Texture assetsIconTexture;
    private final Texture playerIconTexture;
    private final Texture statusBarBackgroundTexture;

    private Texture incomeIconTexture;
    private Image incomeIcon;
    private String currentIncomeIconPath;

    private Label playerLabel;
    private Label capitalLabel;
    private Label assetsLabel;
    private Label incomeLabel;

    public StatusBarWidget(QueryInterfaceProvider stateView) {
        this.stateView = stateView;

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = FontLoader.getFont(ViewSettings.STATUS_BAR_FONT_SIZE, Color.WHITE);

        Pixmap backgroundPixmap = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
        backgroundPixmap.setColor(Color.WHITE);
        backgroundPixmap.fill();
        backgroundPixmap.setColor(ViewSettings.STATUS_BAR_COLOR);
        backgroundPixmap.fillRectangle(1, 1, 1, 1);
        statusBarBackgroundTexture = new Texture(backgroundPixmap);
        backgroundPixmap.dispose();
        setBackground(new NinePatchDrawable(new NinePatch(statusBarBackgroundTexture, 1, 1, 1, 1)));

        moneyIconTexture = new Texture(Gdx.files.internal(AssetPaths.MONEY_ICON));
        assetsIconTexture = new Texture(Gdx.files.internal(AssetPaths.ASSETS_ICON));
        playerIconTexture = new Texture(Gdx.files.internal(AssetPaths.PLAYER_ICON));

        Image moneyIcon = new Image(moneyIconTexture);
        Image assetsIcon = new Image(assetsIconTexture);
        Image playerIcon = new Image(playerIconTexture);
        moneyIcon.setScaling(Scaling.fit);
        assetsIcon.setScaling(Scaling.fit);
        playerIcon.setScaling(Scaling.fit);

        playerLabel = new Label("", labelStyle);
        playerLabel.setAlignment(Align.left);
        capitalLabel = new Label("", labelStyle);
        capitalLabel.setAlignment(Align.left);
        assetsLabel = new Label("", labelStyle);
        assetsLabel.setAlignment(Align.left);
        incomeLabel = new Label("", labelStyle);
        incomeLabel.setAlignment(Align.left);

        add(playerIcon).size(24, 24).pad(10, 10, 10, 4).left();
        add(playerLabel).pad(10, 10, 10, 4).left().expandX().fillX();
        add(moneyIcon).size(24, 24).pad(10, 0, 10, 4).left();
        add(capitalLabel).pad(10, 0, 10, 10).left().expandX().fillX();
        add(assetsIcon).size(24, 24).pad(10, 0, 10, 4).left();
        add(assetsLabel).pad(10, 0, 10, 10).left().expandX().fillX();

        incomeIconTexture = new Texture(Gdx.files.internal(AssetPaths.INCOME_ICON_NEUTRAL));
        currentIncomeIconPath = AssetPaths.INCOME_ICON_NEUTRAL;
        incomeIcon = new Image(incomeIconTexture);
        incomeIcon.setScaling(Scaling.fit);
        add(incomeIcon).size(24, 24).pad(10, 0, 10, 4).left();
        add(incomeLabel).pad(10, 0, 10, 10).left().expandX().fillX();

        updateStatus();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        updateStatus();
    }

    @Override
    public void dispose() {
        moneyIconTexture.dispose();
        assetsIconTexture.dispose();
        playerIconTexture.dispose();
        incomeIconTexture.dispose();
        statusBarBackgroundTexture.dispose();
    }

    private void updateStatus() {
        MoneyAmount incomeAmount = getIncomeAmount();

        playerLabel.setText("Player: " + stateView.getPlayerName());
        capitalLabel.setText("Capital: " + stateView.getPlayerCapital());
        assetsLabel.setText("Assets: " + stateView.getOwnedAssetCount());
        incomeLabel.setText("Income: " + incomeAmount);

        String incomeIconPath = resolveIncomeIconPath(incomeAmount);
        if (!incomeIconPath.equals(currentIncomeIconPath)) {
            incomeIconTexture.dispose();
            incomeIconTexture = new Texture(Gdx.files.internal(incomeIconPath));
            currentIncomeIconPath = incomeIconPath;
            incomeIcon.setDrawable(new TextureRegionDrawable(new TextureRegion(incomeIconTexture)));
        }
    }

    private MoneyAmount getIncomeAmount() {
        return stateView.getTickIncome();
    }

    private String resolveIncomeIconPath(MoneyAmount incomeAmount) {
        if (incomeAmount.isNegative()) {
            return AssetPaths.INCOME_ICON_NEGATIVE;
        }
        if (incomeAmount.isZero()) {
            return AssetPaths.INCOME_ICON_NEUTRAL;
        }
        return AssetPaths.INCOME_ICON_POSITIVE;
    }
}