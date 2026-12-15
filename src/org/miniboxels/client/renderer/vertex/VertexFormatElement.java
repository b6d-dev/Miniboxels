package org.miniboxels.client.renderer.vertex;

import org.lwjgl.opengl.GL11;

public class VertexFormatElement {
    public static final int MAX_COUNT = 32;
    private static final VertexFormatElement[] BY_ID = new VertexFormatElement[MAX_COUNT];
    public static final VertexFormatElement POSITION = register(0, EnumType.FLOAT, EnumUsage.POSITION, 2);
    public static final VertexFormatElement COLOR = register(1, EnumType.FLOAT, EnumUsage.COLOR, 4);

    public enum EnumType {
        FLOAT(Float.BYTES, GL11.GL_FLOAT);

        private final int size;
        private final int glConstants;

        EnumType(int size, int glConstants) {
            this.size = size;
            this.glConstants = glConstants;
        }

        public int getSize() {
            return this.size;
        }

        public int getGlConstants() {
            return this.glConstants;
        }
    }

    public enum EnumUsage {
        POSITION, COLOR
    }

    private final EnumType type;
    private final EnumUsage usage;
    private final int elementCount;
    private final int id;

    public VertexFormatElement(int id, EnumType type, EnumUsage usage, int elementCount) {
        if (id < 0 || id >= BY_ID.length) {
            throw new IllegalArgumentException("Element id must be in range " + "[0; " + BY_ID.length + "]");
        }
        this.id = id;
        this.type = type;
        this.usage = usage;
        this.elementCount = elementCount;
    }

    private static VertexFormatElement register(int id, EnumType type, EnumUsage usage, int elementCount) {
        VertexFormatElement element = new VertexFormatElement(id, type, usage, elementCount);
        if (BY_ID[id] != null) {
            throw new IllegalArgumentException("Duplicate element registration for: " + id);
        }
        BY_ID[id] = element;
        return element;
    }

    public static VertexFormatElement byId(int id) {
        return BY_ID[id];
    }

    public int getId() {
        return this.id;
    }

    public int getMask() {
        return 1 << this.id;
    }

    public EnumType getType() {
        return this.type;
    }

    public EnumUsage getUsage() {
        return this.usage;
    }

    public int getElementCount() {
        return this.elementCount;
    }

    public int getSize() {
        return this.type.size * this.elementCount;
    }
}
