package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;

/**
 * Renders isometric tile grid lines as smooth, anti-aliased diamond outlines.
 * <p>
 * Uses a {@link ShapeRenderer} rather than a {@link com.badlogic.gdx.graphics.g2d.SpriteBatch}
 * so that lines are drawn at sub-pixel float coordinates with blending enabled.
 * Must be called between a paired {@code SpriteBatch.end()} / {@code SpriteBatch.begin()}.
 * </p>
 */
public class GridlineRenderer implements Disposable
{
    private final ShapeRenderer shapeRenderer;

    public GridlineRenderer() {
        shapeRenderer = new ShapeRenderer();
    }

    /**
     * Draws diamond outlines for every tile in the grid.
     *
     * @param grid    the grid whose extents define how many diamonds to draw
     * @param originX x-coordinate of the top-most isometric vertex in screen pixels
     * @param originY y-coordinate of the top-most isometric vertex in screen pixels
     * @param camera  the camera whose projection matrix is applied to the renderer
     */
    public void render(Grid grid, float originX, float originY, OrthographicCamera camera) {
        if (grid == null) return;

        int rows  = grid.getHeight();
        int cols  = grid.getWidth();
        int halfW = ViewSettings.ISO_TILE_WIDTH / 2;
        int halfH = ViewSettings.ISO_TILE_H / 2;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(ViewSettings.GRIDLINE_COLOR);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                float cx = originX + (col - row) * halfW;
                float cy = originY - (col + row) * halfH;

                // Vertices are shifted +1 in y so the top and equator match the
                // grass sprite diamond (91x46, bottom anchored at cy-halfH).
                // The tile sprites are 1px taller than the tile step (ISO_TILE_H=45
                // vs step=2*halfH=44), so the visible diamond top sits at cy+halfH+1.
                float lx = cx - halfW;  float ly = cy + 1;           // left  vertex
                float tx = cx;          float ty = cy + halfH + 1;   // top   vertex
                float rx = cx + halfW;  float ry = cy + 1;           // right vertex
                float bx = cx;          float by = cy - halfH + 1;   // bottom vertex

                shapeRenderer.line(lx, ly, tx, ty);
                shapeRenderer.line(tx, ty, rx, ry);
                shapeRenderer.line(rx, ry, bx, by);
                shapeRenderer.line(bx, by, lx, ly);
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}
