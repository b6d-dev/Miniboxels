package org.miniboxels.client;

public class WindowManager {
    private final Miniboxels miniboxels;

    public WindowManager(Miniboxels miniboxels) {
        this.miniboxels = miniboxels;
    }

    public Window createWindow(int width, int height, String title) {
        return new Window(this.miniboxels, width, height, title);
    }
}
