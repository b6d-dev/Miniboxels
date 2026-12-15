package org.miniboxels.client.renderer;

import org.lwjgl.system.MemoryUtil;
import org.miniboxels.client.renderer.vertex.VertexConsumer;
import org.miniboxels.client.renderer.vertex.VertexFormat;
import org.miniboxels.client.renderer.vertex.VertexFormatElement;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class BufferBuilder implements VertexConsumer {
    private static final int MAX_VERTEX_COUNT = 16777215;
    private static final int MAX_CAPACITY = 1 << 30;
    private static final int MAX_GROWTH = 2 * 1024 * 1024;
    private static final int NOT_BUILDING = -1;
    private static final int UNKNOWN_ELEMENT = -1;
    private ByteBuffer buffer;
    private int vertexPointer = NOT_BUILDING;
    private int vertices;
    private VertexFormat format;
    private int mode;
    private int writeOffset;
    private int vertexSize;
    private int initialElementToFill;
    private int[] offsetsByElement;
    private int elementsToFill;
    private boolean isDrawing;
    private boolean closed;

    public BufferBuilder(int bufferSize) {
        this.buffer = MemoryUtil.memAlloc(bufferSize).order(ByteOrder.nativeOrder());
    }

    public void begin(int mode, VertexFormat format) {
        if (!format.contains(VertexFormatElement.POSITION)) {
            throw new IllegalArgumentException("Cannot build with no position element!");
        } else {
            this.isDrawing = true;
            this.mode = mode;
            this.vertexSize = format.getVertexSize();
            this.format = format;
            this.initialElementToFill = format.getElementsMask() & ~VertexFormatElement.POSITION.getMask();
            this.offsetsByElement = format.getOffsetsByElement();
            this.reset();
        }
    }

    private void reset() {
        this.vertices = 0;
        this.vertexPointer = NOT_BUILDING;
        this.writeOffset = 0;
        this.elementsToFill = 0;
        this.buffer.clear();
    }

    public int reserve(int size) {
        this.checkOpen();
        int offset = this.writeOffset;
        int nextOffset = Math.addExact(offset, size);
        this.ensureCapacity(nextOffset);
        this.writeOffset = nextOffset;
        this.buffer.position(nextOffset);
        return offset;
    }

    private void ensureCapacity(int requiredCapacity) {
        int capacity = this.buffer.capacity();
        if (requiredCapacity > capacity) {
            if (requiredCapacity > MAX_CAPACITY) {
                throw new IllegalArgumentException("Maximum capacity of BufferBuilder (" + MAX_CAPACITY + ") exceeded" + requiredCapacity);
            }

            long preferredGrowth = Math.min(capacity, MAX_GROWTH);
            long newCapacity = Math.clamp(capacity + preferredGrowth, requiredCapacity, MAX_CAPACITY);
            this.resize((int)newCapacity);
        }
    }

    private void resize(int newCapacity) {
        int position = this.buffer.position();
        ByteBuffer newBuffer = MemoryUtil.memRealloc(this.buffer, newCapacity).order(ByteOrder.nativeOrder());
        newBuffer.limit(newCapacity);
        newBuffer.position(position);
        this.buffer = newBuffer;
    }

    public int beginVertex() {
        this.checkOpen();
        this.endLastVertex();
        if (this.vertices >= MAX_VERTEX_COUNT) {
            throw new IllegalStateException("Trying to write too many vertices (>16777215) into BufferBuilder");
        } else {
            this.vertices++;
            int pointer = this.reserve(this.vertexSize);
            this.vertexPointer = pointer;
            return pointer;
        }
    }

    public int beginElement(VertexFormatElement element) {
        this.checkOpen();
        int oldElements = this.elementsToFill;
        int newElements = oldElements & ~element.getMask();
        if (newElements == oldElements) {
            return UNKNOWN_ELEMENT;
        } else {
            this.elementsToFill = newElements;
            if (this.vertexPointer == NOT_BUILDING) {
                throw new IllegalArgumentException("Not currently building vertex!");
            } else {
                return this.vertexPointer + this.offsetsByElement[element.getId()];
            }
        }
    }

    public void endLastVertex() {
        if (this.vertices != 0) {
            if (this.elementsToFill != 0) {
                throw new IllegalArgumentException("Missing elements in vertex!");
            }
        }
        this.vertexPointer = NOT_BUILDING;
    }

    public VertexConsumer addVertex(float x, float y) {
        int pointer = this.beginVertex() + this.offsetsByElement[VertexFormatElement.POSITION.getId()];
        this.elementsToFill = this.initialElementToFill;
        this.buffer.putFloat(pointer, x);
        this.buffer.putFloat(pointer + Float.BYTES, y);
        return this;
    }

    public VertexConsumer setColor(float r, float g, float b, float a) {
        int pointer = this.beginElement(VertexFormatElement.COLOR);
        if (pointer != UNKNOWN_ELEMENT) {
            this.buffer.putFloat(pointer, r);
            this.buffer.putFloat(pointer + Float.BYTES, g);
            this.buffer.putFloat(pointer + Float.BYTES * 2, b);
            this.buffer.putFloat(pointer + Float.BYTES * 3, a);
        }
        return this;
    }

    public void end() {
        if (!this.isDrawing) {
            throw new IllegalStateException("Not building!");
        } else {
            this.endLastVertex();
            this.isDrawing = false;
            this.buffer.flip();
        }
    }

    public void checkOpen() {
        if (this.closed) {
            throw new IllegalStateException("BufferBuilder has been freed!");
        }
    }

    public void close() {
        if (!this.closed) {
            MemoryUtil.memFree(this.buffer);
            this.buffer = null;
            this.vertexPointer = NOT_BUILDING;
            this.closed = true;
        }
    }

    public ByteBuffer getBuffer() {
        return this.buffer;
    }

    public VertexFormat getFormat() {
        return this.format;
    }
}
