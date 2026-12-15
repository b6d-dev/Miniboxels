package org.miniboxels.client.renderer.vertex;

public interface VertexConsumer {
    VertexConsumer addVertex(float x, float y);
    VertexConsumer setColor(float r, float g, float b, float a);

    default void addVertex(float x, float y, float r, float g, float b, float a) {
        this.addVertex(x, y).setColor(r, g, b, a).endLastVertex();
    }

    default void endLastVertex() {
    }
}
