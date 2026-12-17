package org.miniboxels.client.world.tile;

import org.miniboxels.client.renderer.BufferBuilder;
import org.miniboxels.client.renderer.Tessellator;
import org.miniboxels.client.renderer.color.Color;
import org.miniboxels.client.renderer.color.DefaultColor;
import org.miniboxels.client.world.World;

public class Tile {
    private static final int MAX_TILES = 256;
    private static final int OPAQUE_LAYER = 0;
    private static final int LIT_LAYER = 1;
    public static final Tile[] tiles = new Tile[MAX_TILES];
    public static final Tile AIR = new AirTile(0, DefaultColor.AIR_COLOR);
    public static final Tile GRASS = new GrassTile(1, DefaultColor.GRASS_COLOR);
    public static final Tile DIRT = new DirtTile(2, DefaultColor.DIRT_COLOR);
    public static final Tile STONE = new StoneTile(3, DefaultColor.STONE_COLOR);
    private final int id;
    private final Color color;

    public Tile(int id, Color color) {
        tiles[id] = this;
        this.id = id;
        this.color = color;
    }

    public boolean render(Tessellator t, World world, int layer, int x, int y) {
        boolean shouldRender = false;
        if (this.shouldRender(world, x, y, layer)) {
            this.render(t, x, y);
            shouldRender = true;
        }
        return shouldRender;
    }

    public void render(Tessellator t, int x, int y) {
        BufferBuilder buffer = t.getBuffer();
        float shade = this.color.getVariation(x, y, this.id);
        float r = Math.clamp(this.color.getR() * shade, 0.0F, 1.0F);
        float g = Math.clamp(this.color.getG() * shade, 0.0F, 1.0F);
        float b = Math.clamp(this.color.getB() * shade, 0.0F, 1.0F);
        float a = this.color.getA();
        this.addQuad(buffer, x, y, r, g, b, a);
    }

    private void addQuad(BufferBuilder buffer, int x, int y, float r, float g, float b, float a) {
        float x0 = (float)x;
        float x1 = (float)x + 1.0F;
        float y0 = (float)y;
        float y1 = (float)y + 1.0F;
        buffer.addVertex(x0, y0, r, g, b, a);
        buffer.addVertex(x1, y0, r, g, b, a);
        buffer.addVertex(x1, y1, r, g, b, a);
        buffer.addVertex(x0, y0, r, g, b, a);
        buffer.addVertex(x1, y1, r, g, b, a);
        buffer.addVertex(x0, y1, r, g, b, a);
    }

    private boolean shouldRender(World world, int x, int y, int layer) {
        return world.isSolidTile(x, y) && world.isLit(x, y) != (layer == LIT_LAYER);
    }

    public int getId() {
        return this.id;
    }

    public Color getColor() {
        return this.color;
    }

    public void onAdded(World world, int x, int y) {
    }

    public void onRemoved(World world, int x, int y) {
    }

    public void onNeighborChanged(World world, int x, int y, int type) {
    }

    public void tick(World world, int x, int y) {
    }

    public boolean isSolid() {
        return true;
    }

    public boolean blocksLight() {
        return true;
    }
}
