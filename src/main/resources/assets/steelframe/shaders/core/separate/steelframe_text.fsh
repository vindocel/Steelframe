#version 330
#extension GL_ARB_separate_shader_objects : require

// Glyph coverage times the exact text color: no color modulator, no fog, no light map.
uniform sampler2D Sampler0;

layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 texCoord0;

layout(location = 0) out vec4 fragColor;

void main() {
    #ifdef IS_GRAYSCALE
    vec4 texColor = texture(Sampler0, texCoord0).rrrr;
    #else
    vec4 texColor = texture(Sampler0, texCoord0);
    #endif
    vec4 color = texColor * vertexColor;
    if (color.a < 0.1) {
        discard;
    }
    fragColor = color;
}
