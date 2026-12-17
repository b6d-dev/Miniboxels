package org.miniboxels.client;

import org.lwjgl.opengl.GL11;
import org.miniboxels.client.renderer.Camera;
import org.miniboxels.client.renderer.ViewportCuller;
import org.miniboxels.client.renderer.shader.ShaderManager;
import org.miniboxels.client.renderer.world.ChunkRenderLayer;
import org.miniboxels.client.renderer.world.WorldRenderer;
import org.miniboxels.client.world.tile.Tile;
import org.miniboxels.client.world.World;

public class Miniboxels implements Runnable, WindowEventHandler {
    private static final String WINDOW_TITLE = "Miniboxels";
    private static final int WINDOW_WIDTH = 1024;
    private static final int WINDOW_HEIGHT = 768;
    private static final int WORLD_WIDTH = 2048;
    private static final int WORLD_HEIGHT = 2048;
    private static final float SCALE = 8.0F;
    private static final float MAX_TICKS = 60.0F;
    private static final boolean ENABLE_VSYNC = false;
    private static final int HIT_TIME = 4;
    private final float R = 0.9333f;
    private final float G = 0.8941f;
    private final float B = 0.8863f;
    private final float A = 1.0F;
    private Window window;
    private int width, height;
    private WindowManager windowManager;
    private final Timer timer = new Timer(MAX_TICKS);
    private ShaderManager shaderManager;
    private KeyboardHandler keyboardHandler;
    private MouseHandler mouseHandler;
    private Camera camera;
    private World world;
    private WorldRenderer worldRenderer;
    private Player player;
    private Cursor cursor;
    private int hitTime = 0;

    public Miniboxels(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void run() {
        try {
            this.init();
            this.runGameLoop();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.destroy();
        }
    }

    public void init() {
        this.windowManager = new WindowManager(this);
        this.window = this.windowManager.createWindow(this.width, this.height, WINDOW_TITLE);
        this.width = this.window.getWidth();
        this.height = this.window.getHeight();
        this.window.updateVsync(ENABLE_VSYNC);
        this.shaderManager = new ShaderManager();
        this.camera = new Camera();
        this.keyboardHandler = new KeyboardHandler(this);
        this.keyboardHandler.init(this.window);
        this.mouseHandler = new MouseHandler(this);
        this.mouseHandler.init(this.window);
        this.world = new World(WORLD_WIDTH, WORLD_HEIGHT);
        this.worldRenderer = new WorldRenderer(this.world);
        this.player = new Player(this.world, this.keyboardHandler);
        this.cursor = new Cursor(this.window);
        GL11.glClearColor(this.R, this.G, this.B, this.A);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_FILL);
    }

    public void runGameLoop() {
        long lastTime = System.currentTimeMillis();
        int frames = 0;

        while (!this.window.shouldClose()) {
            this.timer.updateTimer();

            int ticks = this.timer.getTicks();
            for (int i = 0; i < ticks; i++) {
                this.tick();
            }

            float partialTicks = this.timer.getPartialTicks();
            this.render(partialTicks);
            frames++;
            this.window.update();

            if (System.currentTimeMillis() >= lastTime + 1000L) {
                System.out.println(frames + " fps");
                lastTime += 1000L;
                frames = 0;
            }
        }
    }

    public void destroy() {
        if (this.cursor != null) {
            this.cursor.destroy();
        }

        if (this.window != null) {
            try {
                this.shaderManager.destroy();
                this.worldRenderer.destroy();
                this.window.destroy();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void resizeDisplay() {
        int width = this.window.getScreenWidth();
        int height = this.window.getScreenHeight();
        this.updateToScreen(width, height);
    }

    private void updateToScreen(int width, int height) {
        this.width = width;
        this.height = height;
        GL11.glViewport(0, 0, width, height);
    }

    public void tick() {
        this.keyboardHandler.tick();
        int x = this.mouseHandler.getCursorX();
        int y = this.mouseHandler.getCursorY();
        int xLast = this.mouseHandler.getLastCursorX();
        int yLast = this.mouseHandler.getLastCursorY();
        int size = this.cursor.getSize();
        double dWheel = this.mouseHandler.getDWheel();
        if (dWheel != 0) {
            this.cursor.resize(size + (dWheel > 0 ? 1 : -1));
        }

        this.hitTime = Math.max(0, this.hitTime - 1);
        boolean canHit = this.mouseHandler.hasMoved() || this.hitTime == 0;
        if ((this.mouseHandler.isButtonDown(Mouse.BUTTON_1)) && canHit) {
            this.world.setTile(xLast, yLast, x, y, size, Tile.GRASS.getId());
            this.hitTime = HIT_TIME;
        }

        if ((this.mouseHandler.isButtonDown(Mouse.BUTTON_2)) && canHit) {
            this.world.setTile(xLast, yLast, x, y, size, Tile.AIR.getId());
            this.hitTime = HIT_TIME;
        }

        this.mouseHandler.tick();
        this.world.tick();
        this.player.tick();
    }

    public void setupCamera(float partialTicks) {
        float xo = this.player.getXo() + (this.player.getX() - this.player.getXo()) * partialTicks;
        float yo = this.player.getYo() + (this.player.getY() - this.player.getYo()) * partialTicks;
        float scale = SCALE;
        this.camera.setOrtho(0, this.width, this.height, 0, -1, 1);
        this.camera.update(-xo, -yo, scale);
        this.mouseHandler.updateCursor(-xo, -yo, scale);
        if (this.shaderManager != null) {
            this.shaderManager.setUniforms(this.camera);
        }
    }

    public void render(float partialTicks) {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
        this.shaderManager.bind();
        this.setupCamera(partialTicks);
        this.worldRenderer.updateDirtyChunks(this.player);
        ViewportCuller viewportCuller = ViewportCuller.getInstance();
        viewportCuller.update(this.camera.getProjectionMatrix(), this.camera.getViewMatrix());
        this.worldRenderer.render(ChunkRenderLayer.OPAQUE_LAYER.getLayer());
        this.worldRenderer.render(ChunkRenderLayer.LIT_LAYER.getLayer());
        this.shaderManager.unbind();
    }

    public static void main(String[] args) {
        Thread thread = new Thread(new Miniboxels(WINDOW_WIDTH, WINDOW_HEIGHT));
        thread.start();
    }
}
