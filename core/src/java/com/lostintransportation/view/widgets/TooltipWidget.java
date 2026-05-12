package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.view.components.FontLoader;

public class TooltipWidget extends Table implements Disposable {

  private final Texture bgTexture;
  private static final float offset = 8f;

  private TooltipWidget(String text) {
    Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
    bg.setColor(Color.WHITE);
    bg.fill();
    bg.setColor(0.15f, 0.15f, 0.15f, 1f);
    bg.fillRectangle(1, 1, 1, 1);
    bgTexture = new Texture(bg);
    bg.dispose();
    setBackground(new NinePatchDrawable(new NinePatch(bgTexture, 1, 1, 1, 1)));

    Label label =
        new Label(
            text,
            new Label.LabelStyle(
                FontLoader.getSecondaryFont(ViewSettings.TOOLKIT_FONT_SIZE + 4, Color.WHITE),
                null));
    add(label).pad(6f);
    pack();
  }

  private void showAbove(Actor target) {
    Vector2 pos = target.localToStageCoordinates(new Vector2(0, target.getHeight() + offset));
    setPosition(pos.x, pos.y);
    setVisible(true);
    toFront();
  }

  private void hide() {
    setVisible(false);
  }

  public static void attach(
      Actor target, String text, MoneyAmount cost, MoneyAmount maintenanceCost) {
    String fullText =
        "Cost: "
            + cost.toString()
            + "\nMaintenance cost: "
            + maintenanceCost.toString()
            + "\n"
            + text;
    target.addListener(
        new InputListener() {
          private TooltipWidget tooltip;

          @Override
          public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
            if (pointer != -1) return;
            if (tooltip == null) {
              tooltip = new TooltipWidget(fullText);
              target.getStage().addActor(tooltip);
            }
            tooltip.showAbove(target);
          }

          @Override
          public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
            if (tooltip != null) tooltip.hide();
          }
        });
  }

  @Override
  public void dispose() {
    bgTexture.dispose();
  }
}
