package com.lostintransportation.view;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;

/**
 * Wraps a libGDX {@link OrthographicCamera} with mouse-driven pan and zoom controls.
 * <p>
 * Pan is activated by holding the right or middle mouse button and dragging.
 * Zoom is controlled by the scroll wheel, clamped to the range defined in
 * {@link com.lostintransportation.config.ViewSettings}.
 * The computed isometric grid origin is updated on every {@link #resize} call
 * and can be queried via {@link #getGridOriginX()} / {@link #getGridOriginY()}.
 * </p>
 */
public class GameCamera
{
    private final OrthographicCamera camera;
    private final InputAdapter       inputAdapter;

    private float   gridOriginX, gridOriginY;
    private float   lastDragX,   lastDragY;
    private boolean isPanning;

    /**
     * Creates the camera and registers the internal {@link InputAdapter}
     * that handles scroll-to-zoom and drag-to-pan events.
     */
    public GameCamera() {
        camera = new OrthographicCamera();

        inputAdapter = new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                camera.zoom = MathUtils.clamp(
                    camera.zoom * (1 + amountY * ViewSettings.ZOOM_STEP),
                    ViewSettings.ZOOM_MIN, ViewSettings.ZOOM_MAX);
                camera.update();
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button == Input.Buttons.RIGHT || button == Input.Buttons.MIDDLE) {
                    lastDragX = screenX;
                    lastDragY = screenY;
                    isPanning = true;
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (button == Input.Buttons.RIGHT || button == Input.Buttons.MIDDLE) {
                    isPanning = false;
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (!isPanning)
                    return false;
                float dx = screenX - lastDragX;
                float dy = screenY - lastDragY;
                camera.translate(-dx * camera.zoom, dy * camera.zoom);
                camera.update();
                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }
        };
    }

    /**
     * Recalculates the orthographic viewport and the isometric grid origin
     * to match the new screen dimensions.
     * <p>
     * Should be called whenever the window is resized. If {@code grid} is
     * {@code null} the grid origin is left unchanged.
     * </p>
     *
     * @param screenW new viewport width in pixels
     * @param screenH new viewport height in pixels
     * @param grid    the current game grid, used to centre the isometric origin;
     *                may be {@code null}
     */
    public void resize(int screenW, int screenH, Grid grid) {
        if (grid != null) {
            int halfW = ViewSettings.ISO_TILE_WIDTH / 2;
            gridOriginX = (screenW + (grid.getHeight() - grid.getWidth()) * halfW) / 2f;
            gridOriginY = screenH - ViewSettings.GRID_TOP_PADDING;
        }
        camera.setToOrtho(false, screenW, screenH);
        camera.update();
    }

    /**
     * Instantly moves the camera center to the specified grid tile center.
     *
     * @param row tile row index
     * @param col tile column index
     */
    public void centerOnTile(float row, float col) {
        float halfW = ViewSettings.ISO_TILE_WIDTH * 0.5f;
        float halfH = ViewSettings.ISO_TILE_H * 0.5f;
        float worldX = gridOriginX + (col - row) * halfW;
        float worldY = gridOriginY - (col + row) * halfH;
        camera.position.set(worldX, worldY, 0f);
        camera.update();
    }

    public OrthographicCamera getCamera()       { return camera; }
    public InputAdapter       getInputAdapter() { return inputAdapter; }
    public float              getGridOriginX()  { return gridOriginX; }
    public float              getGridOriginY()  { return gridOriginY; }
}
