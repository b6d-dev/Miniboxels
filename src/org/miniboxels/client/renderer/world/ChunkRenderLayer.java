package org.miniboxels.client.renderer.world;

public enum ChunkRenderLayer {
    OPAQUE_LAYER(0),
    LIT_LAYER(1);

    final int layer;

    ChunkRenderLayer(int layer) {
        this.layer = layer;
    }

    public int getLayer() {
        return this.layer;
    }
}
