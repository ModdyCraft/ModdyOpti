#version 330 core

in vec2 texcoord;
out vec4 fragColor;

uniform sampler2D colortex0;
uniform vec2 viewResolution;
uniform float uFilterStrength;

void main() {
    vec2 texel = 1.0 / max(viewResolution, vec2(1.0));
    vec3 center = texture(colortex0, texcoord).rgb;
    vec3 n = texture(colortex0, texcoord + vec2(0.0, texel.y)).rgb;
    vec3 s = texture(colortex0, texcoord - vec2(0.0, texel.y)).rgb;
    vec3 e = texture(colortex0, texcoord + vec2(texel.x, 0.0)).rgb;
    vec3 w = texture(colortex0, texcoord - vec2(texel.x, 0.0)).rgb;

    // Subtle unsharp-mask micro-sharpening to crisp up block textures
    vec3 blur = (n + s + e + w) * 0.25;
    vec3 sharpened = clamp(center + (center - blur) * (0.45 * uFilterStrength), 0.0, 1.0);

    // Gentle S-curve contrast + vibrance boost so textures look modern and clean
    float luma = dot(sharpened, vec3(0.2126, 0.7152, 0.0722));
    vec3 vibrant = mix(vec3(luma), sharpened, 1.0 + 0.14 * uFilterStrength);
    vec3 contrasted = clamp((vibrant - 0.5) * (1.0 + 0.08 * uFilterStrength) + 0.5, 0.0, 1.0);

    fragColor = vec4(contrasted, 1.0);
}
