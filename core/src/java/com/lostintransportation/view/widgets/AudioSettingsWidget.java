package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.view.audio.AudioDriver;
import com.lostintransportation.view.components.FontLoader;

public class AudioSettingsWidget extends Table implements Disposable {
  private final AudioDriver audioDriver;
  private final Label volumeLabel;
  private final Slider volumeSlider;
  private final Texture backgroundTexture;
  private final Texture sliderTrackTexture;
  private final Texture sliderKnobTexture;

  public AudioSettingsWidget(AudioDriver audioDriver) {
    this.audioDriver = audioDriver;

    Pixmap bg = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
    bg.setColor(Color.WHITE);
    bg.fill();
    bg.setColor(ViewSettings.SPEED_WIDGET_BACKGROUND);
    bg.fillRectangle(1, 1, 1, 1);
    backgroundTexture = new Texture(bg);
    bg.dispose();
    setBackground(new NinePatchDrawable(new NinePatch(backgroundTexture, 1, 1, 1, 1)));

    Pixmap sliderTrackPixmap = new Pixmap(3, 3, Pixmap.Format.RGBA8888);
    sliderTrackPixmap.setColor(Color.WHITE);
    sliderTrackPixmap.fill();
    sliderTrackPixmap.setColor(0.18f, 0.18f, 0.18f, 1f);
    sliderTrackPixmap.fillRectangle(1, 1, 1, 1);
    sliderTrackTexture = new Texture(sliderTrackPixmap);
    sliderTrackPixmap.dispose();

    Pixmap sliderKnobPixmap = new Pixmap(8, 16, Pixmap.Format.RGBA8888);
    sliderKnobPixmap.setColor(0.92f, 0.92f, 0.92f, 1f);
    sliderKnobPixmap.fillRectangle(0, 0, 8, 16);
    sliderKnobTexture = new Texture(sliderKnobPixmap);
    sliderKnobPixmap.dispose();

    Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
    sliderStyle.background = new NinePatchDrawable(new NinePatch(sliderTrackTexture, 1, 1, 1, 1));
    sliderStyle.knob = new TextureRegionDrawable(new TextureRegion(sliderKnobTexture));

    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = FontLoader.getFont(ViewSettings.DATE_WIDGET_FONT_SIZE, Color.WHITE);

    volumeSlider = new Slider(0f, 1f, 0.01f, false, sliderStyle);
    volumeSlider.setValue(audioDriver.getVolume());
    volumeLabel = new Label("", labelStyle);

    volumeSlider.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
            setVolume(volumeSlider.getValue());
          }
        });

    pad(6f);
    add(new Label("Music", labelStyle)).padRight(8f);
    add(volumeSlider).width(120f).padRight(8f);
    add(volumeLabel).width(42f);

    refreshVolumeLabel();
  }

  @Override
  public void dispose() {
    backgroundTexture.dispose();
    sliderTrackTexture.dispose();
    sliderKnobTexture.dispose();
  }

  private void setVolume(float value) {
    audioDriver.setVolume(value);
    volumeSlider.setValue(audioDriver.getVolume());
    refreshVolumeLabel();
  }

  private void refreshVolumeLabel() {
    int percent = Math.round(audioDriver.getVolume() * 100f);
    volumeLabel.setText(percent + "%");
  }
}
