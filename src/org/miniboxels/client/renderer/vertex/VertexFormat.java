package org.miniboxels.client.renderer.vertex;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class VertexFormat {
    private static final int UNKNOWN_ELEMENT = -1;
    private final List<VertexFormatElement> elements = new ArrayList<>();
    private int vertexSize;
    private int elementsMask;
    private final int[] offsetsByElement = new int[VertexFormatElement.MAX_COUNT];

    public VertexFormat() {
        Arrays.fill(this.offsetsByElement, UNKNOWN_ELEMENT);
    }

    public VertexFormat build(VertexFormatElement element) {
        this.offsetsByElement[element.getId()] = this.vertexSize;
        this.elements.add(element);
        this.elementsMask |= element.getMask();
        this.vertexSize += element.getSize();
        return this;
    }

    public int getVertexSize() {
        return this.vertexSize;
    }

    public VertexFormatElement getElement(int index) {
        return this.elements.get(index);
    }

    public List<VertexFormatElement> getElements() {
        return Collections.unmodifiableList(this.elements);
    }

    public int[] getOffsetsByElement() {
        return this.offsetsByElement;
    }

    public int getOffset(VertexFormatElement element) {
        return this.offsetsByElement[element.getId()];
    }

    public boolean contains(VertexFormatElement element) {
        return (this.elementsMask & element.getMask()) != 0;
    }

    public int getElementsMask() {
        return this.elementsMask;
    }
}
