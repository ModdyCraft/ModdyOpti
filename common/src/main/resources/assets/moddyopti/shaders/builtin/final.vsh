#version 330 core

out vec2 texcoord;

void main() {
    // Fullscreen triangle without VBO allocations
    vec2 pos = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    texcoord = pos;
    gl_Position = vec4(pos * 2.0 - 1.0, 0.0, 1.0);
}
