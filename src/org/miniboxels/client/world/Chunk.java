package org.miniboxels.client.world;

import org.lwjgl.opengl.GL11;
import org.miniboxels.client.renderer.BufferBuilder;
import org.miniboxels.client.renderer.Tessellator;
import org.miniboxels.client.renderer.vertex.DefaultVertexFormat;
import org.miniboxels.client.renderer.vertex.VertexBuffer;
import org.miniboxels.client.world.tile.Tile;

import java.util.Arrays;

public class Chunk {
    private static final int LAYER_COUNT = 2;
    private final World world;
    private final int x, y;
    private final int width, height;
    private final VertexBuffer[] vertexBuffers;
    private boolean dirty = true;
    private static final Tessellator t = Tessellator.getInstance();
    private static int updates = 0;

    public Chunk(World world, int x, int y, int width, int height) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.vertexBuffers = new VertexBuffer[LAYER_COUNT];
        Arrays.setAll(this.vertexBuffers, i -> new VertexBuffer(DefaultVertexFormat.TILE));
    }

    public void rebuildChunk(int layer) {
        updates++;
        this.dirty = false;
        BufferBuilder b = t.begin(GL11.GL_TRIANGLES, DefaultVertexFormat.TILE);
        for (int x = this.x; x < this.x + this.width; x++) {
            for (int y = this.y; y < this.y + this.height; y++) {
                int tileId = this.world.getTile(x, y);
                if (tileId > 0) {
                    Tile tile = Tile.tiles[tileId];
                    if (tile != null) {
                        tile.render(t, this.world, layer, x ,y);
                    }
                }
            }
        }

        b.end();
        this.vertexBuffers[layer].bufferData(b.getBuffer());
    }

    public void render(int layer) {
        if (this.dirty) {
            for (int i = 0; i < this.vertexBuffers.length; i++) {
                this.rebuildChunk(i);
            }
        }
        this.vertexBuffers[layer].draw(GL11.GL_TRIANGLES);
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void dispose() {
        for (VertexBuffer vertexBuffer : this.getBuffers()) {
            vertexBuffer.delete();
        }
    }

    private VertexBuffer[] getBuffers() {
        return this.vertexBuffers;
    }

    public static int getUpdates() {
        return updates;
    }
}
