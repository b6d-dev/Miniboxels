package org.miniboxels.client.renderer.vertex;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VertexBuffer {
    private static final Map<VertexFormat, VertexArray> cache = new HashMap<>();
    private final int glBufferId;
    private final VertexFormat format;
    private int count;

    public VertexBuffer(VertexFormat format) {
        this.format = format;
        this.glBufferId = GL15.glGenBuffers();
    }

    public void bindVertexArray(VertexFormat format) {
        VertexArray vertexArray = cache.get(this.format);
        if (vertexArray == null) {
            int id = GL30.glGenVertexArrays();
            GL30.glBindVertexArray(id);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, this.glBufferId);
            this.setupAttributes(format, true);
            cache.put(this.format, new VertexArray(id, this.format, this));
        } else {
            GL30.glBindVertexArray(vertexArray.getId());
            VertexBuffer buffer = vertexArray.getBuffer();
            if (buffer != this) {
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, this.glBufferId);
                vertexArray.buffer = this;
                this.setupAttributes(format, false);
            }
        }
    }

    private void setupAttributes(VertexFormat format, boolean enable) {
        int vertexSize = format.getVertexSize();
        List<VertexFormatElement> elements = format.getElements();

        for (int i = 0; i < elements.size(); i++) {
            VertexFormatElement element = elements.get(i);
            if (enable) {
                GL20.glEnableVertexAttribArray(i);
            }

            switch (element.getUsage()) {
                case POSITION :
                    GL20.glVertexAttribPointer(i, element.getElementCount(), element.getType().getGlConstants(), false, vertexSize, format.getOffset(element));
                    break;
                case COLOR :
                    GL20.glVertexAttribPointer(i, element.getElementCount(), element.getType().getGlConstants(), true, vertexSize, format.getOffset(element));
                    break;
            }
        }
    }

    public void bindBuffer() {
        this.bindVertexArray(this.format);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, this.glBufferId);
    }

    public void bufferData(ByteBuffer data) {
        this.bindBuffer();
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, data, GL15.GL_DYNAMIC_DRAW);
        this.count = data.remaining() / this.format.getVertexSize();
    }

    public void draw(int mode) {
        this.bindBuffer();
        GL11.glDrawArrays(mode, 0, this.count);
        this.unbindBuffer();
    }

    private void unbindBuffer() {
        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }

    public void delete() {
        GL15.glDeleteBuffers(this.glBufferId);
    }

    public static class VertexArray {
        private final int id;
        private final VertexFormat format;
        private VertexBuffer buffer;

        public VertexArray(int id, VertexFormat format, VertexBuffer buffer) {
            this.id = id;
            this.format = format;
            this.buffer = buffer;
        }

        public int getId() {
            return this.id;
        }

        public VertexFormat getFormat() {
            return this.format;
        }

        public VertexBuffer getBuffer() {
            return this.buffer;
        }
    }
}
