package org.miniboxels.client.renderer.shader;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;
import org.miniboxels.client.math.Matrix4f;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;

public class Shader {
    private final int programId;
    private final String vertexShader, fragmentShader;
    private final Map<String, Integer> uniformLocationCache = new HashMap<>();

    public Shader(String vertexShader, String fragmentShader) {
        this.vertexShader = vertexShader;
        this.fragmentShader = fragmentShader;
        this.programId = GL20.glCreateProgram();
        if (this.programId == GL20.GL_FALSE) {
            throw new RuntimeException("Failed to create the shader program!");
        }

        int programId = this.getProgramId();
        int vertexId = this.createShader(vertexShader, GL20.GL_VERTEX_SHADER);
        int fragmentId = this.createShader(fragmentShader, GL20.GL_FRAGMENT_SHADER);
        GL20.glAttachShader(programId, vertexId);
        GL20.glAttachShader(programId, fragmentId);
        GL20.glLinkProgram(programId);
        if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Failed to link the shader program:\n" + GL20.glGetProgramInfoLog(programId));
        }

        GL20.glDetachShader(programId, vertexId);
        GL20.glDetachShader(programId, fragmentId);
        GL20.glDeleteShader(vertexId);
        GL20.glDeleteShader(fragmentId);
    }

    private int createShader(String Source, int type) {
        String src = ShaderLoader.load(Source);
        int shaderId = GL20.glCreateShader(type);
        GL20.glShaderSource(shaderId, src);
        GL20.glCompileShader(shaderId);
        if (GL20.glGetShaderi(shaderId, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            String typeName = (type == GL20.GL_VERTEX_SHADER) ? "vertex" : "fragment";
            throw new RuntimeException("Failed to compile " + typeName + " shader:\n" + GL20.glGetShaderInfoLog(shaderId));
        }
        return shaderId;
    }

    public int getUniformLocation(String name) {
        if (this.uniformLocationCache.containsKey(name)) {
            return this.uniformLocationCache.get(name);
        }

        int programId = this.getProgramId();
        int location = GL20.glGetUniformLocation(programId, name);
        if (location == -1) {
           System.err.println("Warning: Uniform'" + name + "' not found or optimized out by the driver!");
        }

        this.uniformLocationCache.put(name, location);
        return location;
    }

    public void setUniform(String name, float value) {
        int location = this.getUniformLocation(name);
        if (location != -1) {
            GL20.glUniform1f(location, value);
        }
    }

    public void setUniform(String name, Matrix4f matrix) {
        int location = this.getUniformLocation(name);
        if (location != -1) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                FloatBuffer buffer = stack.mallocFloat(16);
                matrix.store(buffer);
                GL20.glUniformMatrix4fv(location, false, buffer);
            }
        }
    }

    public void bind() {
        GL20.glUseProgram(this.programId);
    }

    public void unbind() {
        GL20.glUseProgram(0);
    }

    public void destroy() {
        this.unbind();
        if (this.programId != GL20.GL_FALSE) {
            GL20.glDeleteProgram(this.programId);
        }
    }

    private int getProgramId() {
        return this.programId;
    }

    public String getVertexShader() {
        return this.vertexShader;
    }

    public String getFragmentShader() {
        return this.fragmentShader;
    }
}
