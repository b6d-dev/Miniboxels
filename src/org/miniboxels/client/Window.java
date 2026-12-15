package org.miniboxels.client;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;

import javax.swing.*;

import static org.lwjgl.system.MemoryUtil.NULL;

public class Window {
    private final long handle;
    private final WindowEventHandler eventHandler;
    private int x, y;
    private int width, height;
    private int framebufferWidth, framebufferHeight;

    public Window(WindowEventHandler eventHandler, int width, int height, String title) {
        this.eventHandler = eventHandler;
        this.setBootErrorCallback();
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW!");
        } else {
            long monitor = GLFW.glfwGetPrimaryMonitor();
            this.width = width;
            this.height = height;
            GLFW.glfwDefaultWindowHints();
            GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
            this.handle = GLFW.glfwCreateWindow(width, height, title, NULL, NULL);
            GLFW.glfwMakeContextCurrent(this.handle);
            if (monitor != NULL) {
                GLFWVidMode mode = GLFW.glfwGetVideoMode(monitor);
                assert (mode != null);
                this.x = (mode.width() - width) / 2;
                this.y = (mode.height() - height) / 2;
                GLFW.glfwSetWindowPos(this.handle, this.x, this.y);
            } else {
                int[] actualX = new int[1];
                int[] actualY = new int[1];
                GLFW.glfwGetWindowPos(this.handle, actualX, actualY);
                this.x = actualX[0];
                this.y = actualY[0];
            }

            this.refreshFramebufferSize();
            GLFW.glfwSetFramebufferSizeCallback(this.handle, this::onFramebufferResize);
            GLFW.glfwSetWindowPosCallback(this.handle, this::onMove);
            GLFW.glfwSetWindowSizeCallback(this.handle, this::onResize);
            GL.createCapabilities();
        }
    }

    private void setBootErrorCallback() {
        GLFW.glfwSetErrorCallback(Window::bootCrash);
    }

    private static void bootCrash(int error, long description) {
        String message = "GLFW error " + error + " : " + " description " + MemoryUtil.memUTF8(description);
        JOptionPane.showMessageDialog(null, message + "\n\nFailed to boot Miniboxels", "Miniboxels", JOptionPane.ERROR_MESSAGE);
        throw new WindowInitFailed(message);
    }

    private void onMove(long handle, int x, int y) {
        this.x = x;
        this.y = y;
    }

    private void onFramebufferResize(long handle, int newWidth, int newHeight) {
        if (this.handle != NULL) {
            int oldWidth = this.getScreenWidth();
            int oldHeight = this.getScreenHeight();
            if (newWidth != 0 && newHeight != 0) {
                this.framebufferWidth = newWidth;
                this.framebufferHeight = newHeight;
                if (this.getScreenWidth() != oldWidth || this.getScreenHeight() != oldHeight) {
                    this.eventHandler.resizeDisplay();
                }
            }
        }
    }

    private void onResize(long handle, int newWidth, int newHeight) {
        this.width = newWidth;
        this.height = newHeight;
    }

    private void refreshFramebufferSize() {
        int[] outWidth = new int[1];
        int[] outHeight = new int[1];
        GLFW.glfwGetFramebufferSize(this.handle, outWidth, outHeight);
        this.framebufferWidth = outWidth[0] > 0 ? outWidth[0] : 1;
        this.framebufferHeight = outHeight[0] > 0 ? outHeight[0] : 1;
    }

    public void update() {
        GLFW.glfwSwapBuffers(this.handle);
        GLFW.glfwPollEvents();
    }

    public void updateVsync(boolean enableVsync) {
        GLFW.glfwSwapInterval(enableVsync ? 1 : 0);
    }

    public boolean shouldClose() {
        return GLFW.glfwWindowShouldClose(this.handle);
    }

    public void destroy() {
        if (this.handle != NULL) {
            GLFW.glfwDestroyWindow(this.handle);
        }
        GLFW.glfwTerminate();
    }

    public long handle() {
        return this.handle;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getScreenWidth() {
        return this.framebufferWidth;
    }

    public int getScreenHeight() {
        return this.framebufferHeight;
    }

    public static class WindowInitFailed extends RuntimeException {
        public WindowInitFailed(String message) {
            super(message);
        }
    }
}
