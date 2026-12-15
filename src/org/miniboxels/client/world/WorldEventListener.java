package org.miniboxels.client.world;

public interface WorldEventListener {
    void onTileChanged(int paramInt1, int paramInt2);
    void onLightingChanged(int paramInt1, int paramInt2, int paramInt3);
    void allChanged();
}
