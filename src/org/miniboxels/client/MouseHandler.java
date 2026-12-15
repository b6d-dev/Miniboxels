package org.miniboxels.client;

import org.lwjgl.glfw.GLFW;

public class MouseHandler {
    private static final int MAX_BUTTONS = 8;
    private final Miniboxels miniboxels;
    private double x, y;
    private int xCursor, yCursor;
    private int xLastCursor, yLastCursor;
    private double dWheel = 0;
    private final boolean[] buttons = new boolean[MAX_BUTTONS];
    private final boolean[] lastButtons = new boolean[MAX_BUTTONS];

    public MouseHandler(Miniboxels miniboxels) {
        this.miniboxels = miniboxels;
    }

    public void init(Window window) {
        GLFW.glfwSetCursorPosCallback(window.handle(), this::onMove);
        GLFW.glfwSetMouseButtonCallback(window.handle(), this::onClick);
        GLFW.glfwSetScrollCallback(window.handle(), this::onScroll);
    }

    public void tick() {
        this.xLastCursor = this.xCursor;
        this.yLastCursor = this.yCursor;
        this.dWheel = 0;
        System.arraycopy(this.buttons, 0, this.lastButtons, 0, this.buttons.length);
    }

    public void updateCursor(float xo, float yo, float scale) {
        this.xCursor = (int)Math.floor(this.x / scale - xo);
        this.yCursor = (int)Math.floor(this.y / scale - yo);
    }

    private void onMove(long window, double x, double y) {
        this.x = x;
        this.y = y;
    }

    private void onClick(long window, int button, int action, int mods) {
        if (button >= 0 && button < this.buttons.length) {
            if (action == GLFW.GLFW_PRESS) {
                this.buttons[button] = true;
            } else if (action == GLFW.GLFW_RELEASE) {
                this.buttons[button] = false;
            }
        }
    }

    private void onScroll(long window, double x, double y) {
        this.dWheel += y;
    }

    public boolean isButtonDown(int button) {
        return this.buttons[button];
    }

    public boolean isButtonPressed(int button) {
        return this.buttons[button] && !lastButtons[button];
    }

    public boolean isButtonReleased(int button) {
        return !this.buttons[button] && lastButtons[button];
    }

    public int getCursorX() {
        return this.xCursor;
    }

    public int getCursorY() {
        return this.yCursor;
    }

    public int getLastCursorX() {
        return this.xLastCursor;
    }

    public int getLastCursorY() {
        return this.yLastCursor;
    }

    public double getDWheel() {
        return this.dWheel;
    }

    public boolean hasMoved() {
        return this.xCursor != this.xLastCursor || this.yCursor != this.yLastCursor;
    }
}
