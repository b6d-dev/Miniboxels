package org.miniboxels.client.renderer.shader;

import org.miniboxels.client.renderer.Camera;
import org.miniboxels.client.math.Matrix4f;

public class ShaderManager {
    private final Shader shader;

    public ShaderManager() {
        this.shader = new Shader("/shaders/vertex.glsl", "/shaders/fragment.glsl");
    }

    public void setUniforms(Camera camera) {
        if (camera == null) {
            return;
        }

        Matrix4f projectionMatrix = camera.getProjectionMatrix();
        Matrix4f viewMatrix = camera.getViewMatrix();
        Matrix4f modelMatrix = new Matrix4f();
        this.setUniform("projectionMatrix", projectionMatrix);
        this.setUniform("viewMatrix", viewMatrix);
        this.setUniform("modelMatrix", modelMatrix);
    }

    public void setUniform(String name, Matrix4f value) {
        this.shader.setUniform(name, value);
    }

    public void setUniform(String name, float value) {
        this.shader.setUniform(name, value);
    }

    public void bind() {
        this.shader.bind();
    }

    public void unbind() {
        this.shader.unbind();
    }

    public void destroy() {
        this.shader.destroy();
    }
}
