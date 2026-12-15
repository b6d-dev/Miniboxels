package org.miniboxels.client.renderer.vertex;

public class DefaultVertexFormat {
    public static final VertexFormat POSITION = new VertexFormat().build(VertexFormatElement.POSITION);
    public static final VertexFormat TILE = new VertexFormat().build(VertexFormatElement.POSITION).build(VertexFormatElement.COLOR);
}
