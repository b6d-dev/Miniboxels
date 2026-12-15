package org.miniboxels.client.world.tile;

import org.miniboxels.client.renderer.color.Color;
import org.miniboxels.client.world.World;

import java.util.concurrent.ThreadLocalRandom;

public class PowderTile extends Tile {
    public PowderTile(int id, Color color) {
        super(id, color);
    }

    public void onAdded(World world, int x, int y) {
        world.scheduleTick(x, y);
    }

    public void onRemoved(World world, int x, int y) {
        world.scheduleTick(x, y);
    }

    public void onNeighborChanged(World world, int x, int y, int type) {
        world.scheduleTick(x, y);
    }

    public void tick(World world, int x, int y) {
        if (world.isEmpty(x, y + 1)) {
            world.swap(x, y, x, y + 1);
            return;
        }

        int dir = ThreadLocalRandom.current().nextBoolean() ? -1 : 1;
        for (int i = 0; i < 2; i++) {
            int xd = i == 0 ? dir : -dir;
            if (world.isEmpty(x + xd, y) && world.isEmpty(x + xd, y + 1)) {
                world.swap(x, y, x + xd, y + 1);
                return;
            }
        }
    }
}
