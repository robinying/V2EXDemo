precision mediump float;

uniform vec4 u_Color;

varying float v_Diffuse;

void main()
{
    // 环境光 + Lambert 漫反射
    float light = 0.25 + 0.75 * v_Diffuse;
    gl_FragColor = vec4(u_Color.rgb * light, u_Color.a);
}
