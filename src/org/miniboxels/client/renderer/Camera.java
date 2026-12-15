package org.miniboxels.client.renderer;

import org.miniboxels.client.math.Matrix4f;

public class Camera {
    private final Matrix4f projectionMatrix, viewMatrix, modelMatrix;

    public Camera() {
        this.projectionMatrix = new Matrix4f();
        this.viewMatrix = new Matrix4f();
        this.modelMatrix = new Matrix4f().identity();
    }

    public void setOrtho(float left, float right, float bottom, float top, float zNear, float zFar) {
        this.projectionMatrix.setOrtho(left, right, bottom, top, zNear, zFar);
    }

    public void update(float xo, float yo, float scale) {
        this.viewMatrix.identity().setScale(scale).translate(xo, yo);
        this.modelMatrix.identity();
    }

    public Matrix4f getProjectionMatrix() {
        return this.projectionMatrix;
    }

    public Matrix4f getViewMatrix() {
        return this.viewMatrix;
    }

    public Matrix4f getModelMatrix() {
        return this.modelMatrix;
    }
}
