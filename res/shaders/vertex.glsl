#version 330 core
layout (location = 0) in vec2 aPos;
layout (location = 1) in vec4 aColor;

out vec4 color;

uniform mat4 projectionMatrix;
uniform mat4 viewMatrix;
uniform mat4 modelMatrix;

void main() {
    vec4 viewPos = viewMatrix * modelMatrix * vec4(aPos, 0.0, 1.0);
    gl_Position = projectionMatrix * viewPos;
    color = aColor;
}