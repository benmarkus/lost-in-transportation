package com.lostintransportation.view.widgets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.components.FontLoader;

/**
 * Overlay widget that displays floating red error messages when player commands fail.
 * Labels animate upward and fade out automatically.
 */
public class CommandFeedbackWidget extends Group implements Disposable {
    private final BitmapFont font;
    private final Label.LabelStyle labelStyle;

    public CommandFeedbackWidget() {
        font = FontLoader.getSecondaryFont(ViewSettings.FEEDBACK_FONT_SIZE, Color.RED);
        labelStyle = new Label.LabelStyle(font, Color.RED);
    }

    public void showFailure(String reason) {
        Label label = new Label(reason, labelStyle);
        label.pack();

        float stageW = getStage() != null ? getStage().getWidth() : Gdx.graphics.getWidth();
        float stageH = getStage() != null ? getStage().getHeight() : Gdx.graphics.getHeight();
        label.setPosition(
            (stageW - label.getWidth()) / 2f,
            stageH * ViewSettings.FEEDBACK_LABEL_Y_FACTOR
        );

        addActor(label);
        label.addAction(Actions.sequence(
            Actions.parallel(
                Actions.moveBy(0, ViewSettings.FEEDBACK_FLOAT_DISTANCE, ViewSettings.FEEDBACK_DURATION),
                Actions.fadeOut(ViewSettings.FEEDBACK_DURATION)
            ),
            Actions.removeActor()
        ));
    }

    @Override
    public void dispose() {
        font.dispose();
    }
}
