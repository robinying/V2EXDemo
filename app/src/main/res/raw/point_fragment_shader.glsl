precision mediump float;

uniform vec4 u_Color;

void main()
{
    // 将方形点裁成圆形，并做边缘抗锯齿
    vec2 cxy = 2.0 * gl_PointCoord - 1.0;
    float r = dot(cxy, cxy);
    float alpha = 1.0 - smoothstep(0.85, 1.0, r);
    gl_FragColor = u_Color * alpha;
}
