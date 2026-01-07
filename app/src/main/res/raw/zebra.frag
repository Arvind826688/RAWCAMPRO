precision mediump float;

uniform sampler2D uTexture;
uniform float uThreshold; // e.g. 0.95 for 95% white
uniform float uTime; // For animation (optional)
uniform vec3 uZebraColor; // e.g. vec3(1.0, 0.0, 0.0)

varying vec2 vTexCoord;

void main() {
    vec4 color = texture2D(uTexture, vTexCoord);
    
    // Grayscale
    float luma = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    
    if (luma > uThreshold) {
        // Stripe Pattern
        // Diagonal stripes: x + y
        // Scale factor controls frequency
        float stripe = sin((gl_FragCoord.x + gl_FragCoord.y) * 0.1 + uTime * 5.0);
        
        if (stripe > 0.0) {
            gl_FragColor = vec4(uZebraColor, 1.0);
        } else {
            // Transparent or original color
            // Usually we overlay on top, so preserving original color for gaps is good
            gl_FragColor = color;
        }
    } else {
        gl_FragColor = color;
    }
}
