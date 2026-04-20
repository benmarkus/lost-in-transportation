package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.vehicles.Truck;
import com.lostintransportation.model.vehicles.Vehicle;

public class VehicleRenderer implements Disposable
{
    private final TextureRegion[] busFrames;
    private final TextureRegion[] truckFrames;
    private final Texture busSheet;
    private final Texture truckSheet;

    public VehicleRenderer() {
        busSheet    = new Texture(Gdx.files.internal(AssetPaths.VEHICLE_BUS_ISO_SHEET));
        truckSheet  = new Texture(Gdx.files.internal(AssetPaths.VEHICLE_TRUCK_ISO_SHEET));
        busFrames   = sliceSheet(busSheet);
        truckFrames = sliceSheet(truckSheet);
    }

    private static TextureRegion[] sliceSheet(Texture sheet) {
        int frameSize = sheet.getWidth() / ViewSettings.VEHICLE_DIRECTION_COUNT;
        TextureRegion[] frames = new TextureRegion[ViewSettings.VEHICLE_DIRECTION_COUNT];
        for (int i = 0; i < ViewSettings.VEHICLE_DIRECTION_COUNT; i++) {
            frames[i] = new TextureRegion(sheet, i * frameSize, 0, frameSize, frameSize);
        }
        return frames;
    }

    public void render(SpriteBatch batch, Vehicle vehicle, float cx, float cy, int directionFrame) {
        TextureRegion[] frames;
        int drawSize;
        if (vehicle instanceof Truck) {
            frames = truckFrames;
            drawSize = ViewSettings.VEHICLE_TRUCK_DRAW_SIZE;
        } else {
            frames = busFrames;
            drawSize = ViewSettings.VEHICLE_DRAW_SIZE;
        }
        float half = drawSize / 2f;
        batch.draw(frames[directionFrame], cx - half, cy - half, drawSize, drawSize);
    }

    @Override
    public void dispose() {
        busSheet.dispose();
        truckSheet.dispose();
    }
}
