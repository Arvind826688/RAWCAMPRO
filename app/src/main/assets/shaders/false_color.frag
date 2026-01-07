#version 310 es
precision mediump float;

uniform sampler2D inputImage; // Linear or sRGB
in vec2 texCoord;
out vec4 fragColor;

// IRE Levels approximated for sRGB (0.0 - 1.0)
// 100% IRE = 1.0 (Clip) -> Red
// 70% IRE = 0.7 (Skin highlight) -> Grey/Pink
// 40% IRE = 0.4 (Skin shadow) -> Green
// 0% IRE = 0.0 (Crushed) -> Purple

void main() {
    vec4 color = texture(inputImage, texCoord);
    
    // Calculate Luminance (Rec.709)
    float luma = dot(color.rgb, vec3(0.2126, 0.7152, 0.0722));
    
    vec3 outColor = color.rgb; // Default: Pass-through (or grayscale?)
    
    // False Color Map
    if (luma >= 0.95) {
        // Clipping (Red)
        outColor = vec3(1.0, 0.0, 0.0);
    } else if (luma >= 0.75 && luma < 0.95) {
        // High Mids (Yellow)
        outColor = vec3(1.0, 1.0, 0.0);
    } else if (luma >= 0.55 && luma < 0.60) {
        // Middle Grey / Skin Highlight (Pink)
        outColor = vec3(1.0, 0.5, 0.5);
    } else if (luma >= 0.40 && luma < 0.45) {
        // Skin Shadow (Green)
        outColor = vec3(0.0, 1.0, 0.0); 
    } else if (luma >= 0.05 && luma < 0.10) {
        // Shadow Detail (Blue)
        outColor = vec3(0.0, 0.0, 1.0);
    } else if (luma < 0.02) {
        // Crushed Blacks (Purple)
        outColor = vec3(0.5, 0.0, 0.5);
    } else {
        // Everything else: Grayscale for contrast
        outColor = vec3(luma);
    }
    
    fragColor = vec4(outColor, 1.0);
}
