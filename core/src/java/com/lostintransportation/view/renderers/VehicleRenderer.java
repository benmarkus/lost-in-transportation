package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;

/**
 * Renders a vehicle sprite at a given isometric screen position.
 * <p>
 * Loads the 16-direction bus sprite sheet and slices it into per-direction frames.
 * Frame 0 faces south; frames increase clockwise in 22.5° steps.
 * </p>
 */
public class VehicleRenderer implements Disposable
{
    private final Texture spriteSheet;
    private final TextureRegion[] frames;

    public VehicleRenderer() {
        spriteSheet = new Texture(Gdx.files.internal(AssetPaths.VEHICLE_BUS_ISO_SHEET));
        frames = new TextureRegion[ViewSettings.VEHICLE_DIRECTION_COUNT];
        int frameSize = ViewSettings.VEHICLE_FRAME_SIZE;
        for (int i = 0; i < ViewSettings.VEHICLE_DIRECTION_COUNT; i++) {
            frames[i] = new TextureRegion(spriteSheet, i * frameSize, 0, frameSize, frameSize);
        }
    }

    /**
     * Draws the vehicle centered on the given isometric screen coordinates.
     *
     * @param batch          open {@link SpriteBatch} to draw into
     * @param cx             isometric centre x in screen pixels
     * @param cy             isometric centre y in screen pixels
     * @param directionFrame sprite-sheet frame index (0–15) matching the vehicle's heading
     */
    public void render(SpriteBatch batch, float cx, float cy, int directionFrame) {
        TextureRegion frame = frames[directionFrame];
        float half = ViewSettings.VEHICLE_DRAW_SIZE / 2f;
        batch.draw(frame, cx - half, cy - half, ViewSettings.VEHICLE_DRAW_SIZE, ViewSettings.VEHICLE_DRAW_SIZE);
    }

    @Override
    public void dispose() {
        spriteSheet.dispose();
    }
}
