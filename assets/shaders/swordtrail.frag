uniform vec4 u_color;

varying vec2 v_texCoords;

void main(){
    float along = clamp(v_texCoords.x, 0.0, 1.0);
    float edge = clamp(v_texCoords.y, 0.0, 1.0);

    float body = smoothstep(0.0, 0.18, edge) * (1.0 - smoothstep(0.92, 1.0, edge));
    float bright = pow(edge, 3.0);
    float fade = smoothstep(0.0, 0.45, along);

    vec3 color = mix(u_color.rgb, vec3(1.0), bright * 0.55);
    gl_FragColor = vec4(color, u_color.a * body * fade);
}