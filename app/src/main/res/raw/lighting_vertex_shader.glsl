attribute vec4 a_Position;
attribute vec3 a_Normal;

uniform mat4 u_ModelMatrix;
uniform mat4 u_ViewMatrix;
uniform mat4 u_ProjectionMatrix;
uniform vec3 u_LightDirection;

varying float v_Diffuse;

void main()
{
    // 模型矩阵仅包含旋转，因此可直接用于法线变换
    vec3 worldNormal = normalize((u_ModelMatrix * vec4(a_Normal, 0.0)).xyz);
    v_Diffuse = max(dot(worldNormal, normalize(u_LightDirection)), 0.0);
    gl_Position = u_ProjectionMatrix * u_ViewMatrix * u_ModelMatrix * a_Position;
}
