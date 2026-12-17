package org.miniboxels.client;

import org.miniboxels.client.world.World;

public class Player {
    private final World world;
    private final KeyboardHandler keyboardHandler;
    private float x, y;
    private float xo, yo;

    public Player(World world, KeyboardHandler keyboardHandler) {
        this.world = world;
        this.keyboardHandler = keyboardHandler;
        this.resetPos();
    }

    private void resetPos() {
        int x = this.world.getWidth() / 2;
        int y = (this.world.getHeight() / 2) - 128;
        this.setPosition(x, y);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        float xa = 0.0F;
        float ya = 0.0F;
        float speed = 1.0F;
        if (this.keyboardHandler.isKeyDown(Keyboard.KEY_W)) {
            --ya;
        }

        if (this.keyboardHandler.isKeyDown(Keyboard.KEY_S)) {
            ++ya;
        }

        if (this.keyboardHandler.isKeyDown(Keyboard.KEY_A)) {
            --xa;
        }

        if (this.keyboardHandler.isKeyDown(Keyboard.KEY_D)) {
            ++xa;
        }

        this.updateMove(xa, ya, speed);
    }

    private void updateMove(float xa, float ya, float speed) {
        this.x += xa * speed;
        this.y += ya * speed;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public float getXo() {
        return this.xo;
    }

    public float getYo() {
        return this.yo;
    }
}
