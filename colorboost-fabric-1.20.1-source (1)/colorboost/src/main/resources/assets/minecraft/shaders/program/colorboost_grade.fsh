#version 150

uniform sampler2D DiffuseSampler;

uniform float Saturation;
uniform float Contrast;
uniform float Brightness;
uniform float Hue;

in vec2 texCoord;
out vec4 fragColor;

// rotate colour around the grey axis (1,1,1)
vec3 hueRotate(vec3 c, float angle) {
    const vec3 k = vec3(0.57735026);
    float cosA = cos(angle);
    float sinA = sin(angle);
    return c * cosA + cross(k, c) * sinA + k * dot(k, c) * (1.0 - cosA);
}

void main() {
    vec3 rgb = texture(DiffuseSampler, texCoord).rgb;

    rgb = hueRotate(rgb, radians(Hue));

    float luma = dot(rgb, vec3(0.2126, 0.7152, 0.0722));
    rgb = mix(vec3(luma), rgb, Saturation);

    rgb = (rgb - 0.5) * Contrast + 0.5;
    rgb += Brightness;

    fragColor = vec4(clamp(rgb, 0.0, 1.0), 1.0);
}
