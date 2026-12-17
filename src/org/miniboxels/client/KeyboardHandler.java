package org.miniboxels.client;

import org.lwjgl.glfw.GLFW;

public class KeyboardHandler {
    private static final int MAX_KEYS = 256;
    private final Miniboxels miniboxels;
    private final boolean[] keys = new boolean[MAX_KEYS];
    private final boolean[] lasKeys = new boolean[MAX_KEYS];

    public KeyboardHandler(Miniboxels miniboxels) {
        this.miniboxels = miniboxels;
    }

    public void init(Window window) {
        GLFW.glfwSetKeyCallback(window.handle(), this::onKey);
    }

    public void tick() {
        System.arraycopy(this.keys, 0, this.lasKeys, 0, this.keys.length);
    }

    private void onKey(long window, int key, int code, int action, int mods) {
        if (key >= 0 && key < this.keys.length) {
            if (action == GLFW.GLFW_PRESS) {
                this.keys[key] = true;
            } else if (action == GLFW.GLFW_RELEASE) {
                this.keys[key] = false;
            }
        }
    }

    public boolean isKeyDown(int key) {
        return this.keys[key];
    }

    public boolean isKeyPressed(int key) {
        return this.keys[key] && !this.lasKeys[key];
    }

    public boolean isKeyReleased(int key) {
        return !this.keys[key] && this.lasKeys[key];
    }
}
