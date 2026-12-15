package org.miniboxels.client.world;

import org.miniboxels.client.world.tile.Tile;

import java.util.ArrayList;
import java.util.List;

public class World {
    private final int width, height;
    private final byte[] tiles;
    private final int[] lightHeights;
    private final NextTickList tickList;
    private final List<WorldEventListener> eventListeners = new ArrayList<>();

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new byte[width * height];
        this.lightHeights = new int[width];
        this.tickList = new NextTickList(width * height);
        int h = this.height / 2;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int tileIndex = this.getTileIndex(x, y);
                int id;
                if (y == h) {
                    id = Tile.GRASS.getId();
                } else if (y >= h) {
                    id = Tile.DIRT.getId();
                } else {
                    id = Tile.AIR.getId();
                }

                this.tiles[tileIndex] = (byte)id;
            }
        }
        this.updateLighting(0, width);
    }

    public void addListener(WorldEventListener listener) {
        this.eventListeners.add(listener);
    }

    public void removeListener(WorldEventListener listener) {
        this.eventListeners.remove(listener);
    }

    private void updateLighting(int x0, int x1) {
        int xMin = Math.min(x0, x1);
        int xMax = Math.max(x0, x1);
        for (int x = xMin; x < xMax; x++) {
            int oldDepth = this.getLightHeights(x);
            int newDepth = this.computeLighting(x);
            this.setLightHeights(x, newDepth);
            if (oldDepth != newDepth) {
                int yl0 = Math.min(oldDepth, newDepth);
                int yl1 = Math.max(oldDepth, newDepth);
                for (WorldEventListener eventListeners : this.getEventListeners()) {
                    eventListeners.onLightingChanged(x, yl0, yl1);
                }
            }
        }
    }

    private int computeLighting(int x) {
        int y = this.height - 1;
        while (y >= 0 && !this.isLightBlocker(x, y)) {
            y--;
        }
        return 0;
    }

    public void scheduleTick(int x, int y) {
        if (this.inBounds(x, y)) {
            this.tickList.queue(this.getTileIndex(x, y));
        }
    }

    public void tick() {
        this.tickList.nextTick();
        while (this.tickList.hasNext()) {
            this.tickAt(this.tickList.next());
        }
    }

    private void tickAt(int index) {
        int x = index % this.width;
        int y = index / this.width;
        Tile tile = Tile.tiles[this.getTile(x, y)];
        if (tile != null) {
            tile.tick(this, x, y);
        }
    }

    public int getTile(int x, int y) {
        if (!this.inBounds(x, y)) {
            return Tile.AIR.getId();
        }

        int tileIndex = this.getTileIndex(x, y);
        return this.tiles[tileIndex];
    }

    public void swap(int x0, int y0, int x1, int y1) {
        int a = this.getTile(x0, y0);
        int b = this.getTile(x1, y1);
        this.setTileNoNeighborChange(x0, y0, b);
        this.setTileNoNeighborChange(x1, y1, a);
        this.updateNeighborAt(x0, y0, b);
        this.updateNeighborAt(x1, y1, a);
        this.scheduleTick(x0, y0);
        this.scheduleTick(x1, y1);
    }

    public void setTile(int x, int y, int type) {
        if (this.setTileNoNeighborChange(x, y, type)) {
            this.updateNeighborAt(x, y, type);
        }
    }

    public void setTile(int x0, int y0, int x1, int y1, int count, int type) {
        int x = Math.abs(x1 - x0);
        int y = Math.abs(y1 - y0);
        int xStep = x0 < x1 ? 1 : -1;
        int yStep = y0 < y1 ? 1 : -1;
        int e = x - y;

        while (true) {
            this.fillTile(x0, y0, count, type);
            if (x0 == x1 && y0 == y1) {
                break;
            }

            int d = 2 * e;
            if (d > -y) {
                e -= y;
                x0 += xStep;
            } else {
                e += x;
                y0 += yStep;
            }
        }
    }

    private void fillTile(int x0, int y0, int size, int type) {
        float radius = size / 2.0F;
        float radiusSq = radius * radius;
        int r = (int)Math.ceil(radius);
        boolean erase = type == Tile.AIR.getId();
        for (int xx = -r; xx <= r; xx++) {
            for (int yy = -r; yy <= r; yy++) {
                if (xx * xx + yy * yy > radiusSq) {
                    continue;
                }

                int x = x0 + xx;
                int y = y0 + yy;
                if (erase || this.isEmpty(x, y)) {
                    this.setTile(x, y, type);
                }
            }
        }
    }

    public boolean setTileNoNeighborChange(int x, int y, int type) {
        if (!this.inBounds(x, y)) {
            return false;
        }

        int tileIndex = this.getTileIndex(x, y);
        int tile = this.tiles[tileIndex];
        this.tiles[tileIndex] = (byte)type;
        if (tile != 0) {
            Tile.tiles[tile].onRemoved(this, x, y);
        }

        if (type != 0) {
            Tile.tiles[type].onAdded(this, x, y);
        }

        this.updateLighting(x, x + 1);
        for (WorldEventListener eventListeners : this.getEventListeners()) {
            eventListeners.onTileChanged(x, y);
        }
        return true;
    }

    public void updateNeighborAt(int x, int y, int type) {
        this.updateTile(x - 1, y, type);
        this.updateTile(x + 1, y, type);
        this.updateTile(x, y - 1, type);
        this.updateTile(x, y + 1, type);
        this.updateTile(x - 1, y - 1, type);
        this.updateTile(x + 1, y - 1, type);
        this.updateTile(x - 1, y + 1, type);
        this.updateTile(x + 1, y + 1, type);
    }

    public void updateTile(int x, int y, int type) {
        Tile tile =  Tile.tiles[this.getTile(x, y)];
        if (tile != null) {
            tile.onNeighborChanged(this, x, y, type);
        }
    }

    public float getBrightness(int x, int y) {
        return inBounds(x, y) && y < this.getLightHeights(x) ? 0.8F : 1.0F;
    }

    public boolean isSolidTile(int x, int y) {
        Tile tile = Tile.tiles[this.getTile(x, y)];
        return tile != null && tile.isSolid();
    }

    private boolean isLightBlocker(int x, int y) {
        Tile tile = Tile.tiles[this.getTile(x, y)];
        return tile != null && tile.blocksLight();
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < this.width && y < this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    private int getTileIndex(int x, int y) {
        return y * this.width + x;
    }

    public void setLightHeights(int x, int value) {
        this.lightHeights[x] = value;
    }

    public int getLightHeights(int x) {
        return this.lightHeights[x];
    }

    public boolean isEmpty(int x, int y) {
        return this.inBounds(x, y) && this.getTile(x, y) == Tile.AIR.getId();
    }

    public List<WorldEventListener> getEventListeners() {
        return this.eventListeners;
    }
}
