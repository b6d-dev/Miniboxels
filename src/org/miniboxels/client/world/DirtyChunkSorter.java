package org.miniboxels.client.world;

import org.miniboxels.client.Player;

import java.util.Comparator;

public class DirtyChunkSorter implements Comparator<Chunk> {
    private final Player player;

    public DirtyChunkSorter(Player player) {
        this.player = player;
    }

    @Override
    public int compare(Chunk c1, Chunk c2) {
        return Float.compare(c1.distanceSquared(this.player), c2.distanceSquared(this.player));
    }
}
