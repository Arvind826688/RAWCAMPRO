precision mediump float;

uniform sampler2D uTexture;
uniform vec2 uStepSize; // 1.0 / resolution
uniform float uThreshold; // Sensitivity
uniform vec3 uPeakColor; // e.g. vec3(0.0, 1.0, 0.0)

varying vec2 vTexCoord;

void main() {
    vec4 color = texture2D(uTexture, vTexCoord);
    
    // Sobel Edge Detection
    // Grayscale conversion
    float gray = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    
    // Neighbors
    float topLeft = dot(texture2D(uTexture, vTexCoord + vec2(-uStepSize.x, -uStepSize.y)).rgb, vec3(0.299, 0.587, 0.114));
    float top = dot(texture2D(uTexture, vTexCoord + vec2(0.0, -uStepSize.y)).rgb, vec3(0.299, 0.587, 0.114));
    float topRight = dot(texture2D(uTexture, vTexCoord + vec2(uStepSize.x, -uStepSize.y)).rgb, vec3(0.299, 0.587, 0.114));
    
    float left = dot(texture2D(uTexture, vTexCoord + vec2(-uStepSize.x, 0.0)).rgb, vec3(0.299, 0.587, 0.114));
    float right = dot(texture2D(uTexture, vTexCoord + vec2(uStepSize.x, 0.0)).rgb, vec3(0.299, 0.587, 0.114));
    
    float bottomLeft = dot(texture2D(uTexture, vTexCoord + vec2(-uStepSize.x, uStepSize.y)).rgb, vec3(0.299, 0.587, 0.114));
    float bottom = dot(texture2D(uTexture, vTexCoord + vec2(0.0, uStepSize.y)).rgb, vec3(0.299, 0.587, 0.114));
    float bottomRight = dot(texture2D(uTexture, vTexCoord + vec2(uStepSize.x, uStepSize.y)).rgb, vec3(0.299, 0.587, 0.114));

    // Sobel Kernels
    float x = topLeft + 2.0 * left + bottomLeft - topRight - 2.0 * right - bottomRight;
    float y = -topLeft - 2.0 * top - topRight + bottomLeft + 2.0 * bottom + bottomRight;
    
    float magnitude = sqrt(x * x + y * y);
    
    if (magnitude > uThreshold) {
        gl_FragColor = vec4(uPeakColor, 1.0);
    } else {
        gl_FragColor = color;
    }
}
