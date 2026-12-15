package org.miniboxels.client;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;
import org.miniboxels.client.renderer.color.DefaultColor;

import java.nio.ByteBuffer;

import static org.lwjgl.system.MemoryUtil.NULL;

public class Cursor {
    private static final int CURSOR_SIZE = 8;
    private static final int CURSOR_COLOR = 255;
    private static final float SCALE = 8.0F;
    private final Window window;
    private int size;
    private long cursor;

    public Cursor(Window handle) {
        this.window = handle;
        this.createCursor(CURSOR_SIZE);
    }

    private void createCursor(int size) {
        ByteBuffer buffer = MemoryUtil.memAlloc(size * size * (CURSOR_SIZE / 2));
        GLFWImage image = GLFWImage.malloc();
        try {
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    buffer.put((byte) CURSOR_COLOR);
                    buffer.put((byte) CURSOR_COLOR);
                    buffer.put((byte) CURSOR_COLOR);
                    buffer.put((byte) (x == 0 || y == 0 || x == size - 1 || y == size - 1 ? CURSOR_COLOR : 0));
                }
            }

            buffer.flip();
            image.set(size, size, buffer);
            long newCursor = GLFW.glfwCreateCursor(image, 0, 0);

            if (newCursor != NULL) {
                if (this.cursor != NULL) {
                    GLFW.glfwDestroyCursor(this.cursor);
                }

                this.cursor = newCursor;
                GLFW.glfwSetCursor(this.window.handle(), this.cursor);
            }
        } finally {
            image.free();
            MemoryUtil.memFree(buffer);
        }
    }

    public void resize(int cursorSize) {
        this.size = Math.max(cursorSize, 1);
        int pixels = Math.max(1, Math.round(this.size * SCALE));
        if (this.size != pixels) {
            this.createCursor(pixels);
        }
    }

    public int getSize() {
        return this.size;
    }

    public void destroy() {
        if (this.cursor != NULL) {
            GLFW.glfwDestroyCursor(this.cursor);
            this.cursor = NULL;
        }
    }
}
