package org.miniboxels.client.renderer.world;

import org.miniboxels.client.Player;
import org.miniboxels.client.renderer.Tessellator;
import org.miniboxels.client.renderer.ViewportCuller;
import org.miniboxels.client.world.Chunk;
import org.miniboxels.client.world.DirtyChunkSorter;
import org.miniboxels.client.world.World;
import org.miniboxels.client.world.WorldEventListener;

import java.util.*;

public class WorldRenderer implements WorldEventListener {
    private static final int CHUNK_SIZE = 16;
    private final World world;
    private final List<Chunk> chunks;
    private final int xChunks, yChunks;

    public WorldRenderer(World world) {
        this.world = world;
        world.addListener(this);
        this.xChunks = (this.world.getWidth() + CHUNK_SIZE - 1) / CHUNK_SIZE;
        this.yChunks = (this.world.getHeight() + CHUNK_SIZE - 1) / CHUNK_SIZE;
        this.chunks = new ArrayList<>(this.xChunks * this.yChunks);
        for (int x =  0; x < this.xChunks; x++) {
            for (int y =  0; y < this.yChunks; y++) {
                int x0 = x * CHUNK_SIZE;
                int y0 = y * CHUNK_SIZE;
                int x1 = Math.min(x0 + CHUNK_SIZE, this.world.getWidth());
                int y1 = Math.min(y0 + CHUNK_SIZE, this.world.getHeight());
                this.addChunk(world, x0, y0, x1 - x0, y1 - y0);
            }
        }
    }

    private void addChunk(World world, int x, int y, int width, int height) {
        Chunk chunk = new Chunk(world, x, y, width, height);
        this.chunks.add(chunk);
    }

    public void render(int layer) {
        ViewportCuller viewport = ViewportCuller.getInstance();
        for (Chunk chunk : this.getChunks()) {
            chunk.clip(viewport);
            if (chunk.isVisible()) {
                chunk.render(layer);
            }
        }
    }

    public List<Chunk> getAllDirtyChunks() {
        ArrayList<Chunk> dirty = null;
        for(Chunk chunk : this.getChunks()) {
            if (chunk.isDirty()) {
                if (dirty == null) {
                    dirty = new ArrayList<>();
                }
                dirty.add(chunk);
            }
        }
        return dirty;
    }

    public void updateDirtyChunks(Player player) {
        List<Chunk> dirty = this.getAllDirtyChunks();
        if (dirty != null) {
            dirty.sort(new DirtyChunkSorter(player));
            for (Chunk chunk : dirty) {
                chunk.rebuild();
            }
        }
    }

    public void markDirty(int x0, int y0, int x1, int y1) {
        int xChunks = this.getXChunks();
        int yChunks = this.getYChunks();
        int xt0 = Math.max(x0 / CHUNK_SIZE, 0);
        int yt0 = Math.max(y0 / CHUNK_SIZE, 0);
        int xt1 = Math.min(x1 / CHUNK_SIZE, xChunks - 1);
        int yt1 = Math.min(y1 / CHUNK_SIZE, yChunks - 1);
        for (int x = xt0; x <= xt1; x++) {
            for (int y = yt0; y <= yt1; y++) {
                Chunk chunk = this.chunks.get(this.getChunkIndex(x, y));
                if (chunk != null) {
                    chunk.markDirty();
                }
            }
        }
    }

    public void destroy() {
        this.world.removeListener(this);
        for (Chunk chunk : this.getChunks()) {
            chunk.dispose();
        }
    }

    public void onTileChanged(int x, int y) {
        this.markDirty(x - 1, y - 1, x + 1, y + 1);
    }

    public void onLightingChanged(int x, int y0, int y1) {
        this.markDirty(x - 1, y0 - 1, x + 1, y1 + 1);
    }

    public void allChanged() {
        this.markDirty(0, 0, this.world.getWidth(), this.world.getHeight());
    }

    public int getChunkIndex(int x, int y) {
        return x * this.yChunks + y;
    }

    private List<Chunk> getChunks() {
        return this.chunks;
    }

    public int getXChunks() {
        return this.xChunks;
    }

    public int getYChunks() {
        return this.yChunks;
    }
}
