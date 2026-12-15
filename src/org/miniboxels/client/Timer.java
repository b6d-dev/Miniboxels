package org.miniboxels.client;

public class Timer {
    private static final long MAX_NS_PER_SECOND = 1000000000L;
    private static final int MAX_TICKS_PER_UPDATE = 100;
    private final float tps;
    private long lastTime;
    private int ticks;
    private float elapsedTicks;
    private float partialTicks;

    public Timer(float tps) {
        this.tps = tps;
        this.lastTime = System.nanoTime();
    }

    public void updateTimer() {
        long now = System.nanoTime();
        long passedNs = now - this.lastTime;
        this.lastTime = now;
        if (passedNs >= MAX_NS_PER_SECOND) {
            passedNs = MAX_NS_PER_SECOND;
        }

        this.elapsedTicks += (float)passedNs * this.tps / MAX_NS_PER_SECOND;
        this.ticks = (int)this.elapsedTicks;
        if (this.ticks >= MAX_TICKS_PER_UPDATE) {
            this.ticks = MAX_TICKS_PER_UPDATE;
        }

        this.elapsedTicks -= (float)this.ticks;
        this.partialTicks = this.elapsedTicks;
    }

    public int getTicks() {
        return this.ticks;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }
}
