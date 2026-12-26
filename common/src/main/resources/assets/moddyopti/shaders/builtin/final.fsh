#version 330 core

in vec2 texcoord;
out vec4 fragColor;

uniform sampler2D colortex0;
uniform float uExposure;
uniform float uSaturation;

void main() {
    vec3 color = texture(colortex0, texcoord).rgb * uExposure;
    float luma = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(luma), color, uSaturation);
    fragColor = vec4(color, 1.0);
}
