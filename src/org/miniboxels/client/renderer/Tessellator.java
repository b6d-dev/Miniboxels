package org.miniboxels.client.renderer;

import org.miniboxels.client.renderer.vertex.VertexFormat;

public class Tessellator implements AutoCloseable {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final Tessellator INSTANCE = new Tessellator();
    private final BufferBuilder bufferBuilder;

    public Tessellator() {
        this.bufferBuilder = new BufferBuilder(MAX_BYTES);
    }

    public BufferBuilder begin(int mode, VertexFormat format) {
        this.bufferBuilder.begin(mode, format);
        return this.bufferBuilder;
    }

    public void close() {
        this.bufferBuilder.close();
    }

    public BufferBuilder getBuffer() {
        return this.bufferBuilder;
    }

    public static Tessellator getInstance() {
        return INSTANCE;
    }
}
