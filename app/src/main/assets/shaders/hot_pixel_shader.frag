#version 310 es
precision mediump float;

uniform sampler2D inputImage;
uniform sampler2D defectMask; // R=1.0 if dead

in vec2 texCoord;
out vec4 fragColor;

void main() {
    float isDead = texture(defectMask, texCoord).r;
    
    if (isDead > 0.5) {
        // Dead pixel: Average 4 neighbors (Cross)
        vec2 size = vec2(textureSize(inputImage, 0));
        vec2 offX = vec2(1.0/size.x, 0.0);
        vec2 offY = vec2(0.0, 1.0/size.y);
        
        vec4 sum = vec4(0.0);
        sum += texture(inputImage, texCoord + offX);
        sum += texture(inputImage, texCoord - offX);
        sum += texture(inputImage, texCoord + offY);
        sum += texture(inputImage, texCoord - offY);
        
        fragColor = sum / 4.0;
    } else {
        fragColor = texture(inputImage, texCoord);
    }
}
