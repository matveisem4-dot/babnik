package com.example.lastfront.engine.graphics

import android.opengl.GLES20
import android.util.Log

object ShaderUtils {
    private const val TAG = "ShaderUtils"

    const val VERTEX_SHADER_MAIN = """
        uniform mat4 u_MVPMatrix;
        uniform mat4 u_MVMatrix;
        uniform mat4 u_NormalMatrix;
        uniform mat4 u_ModelMatrix;

        attribute vec4 a_Position;
        attribute vec3 a_Normal;
        attribute vec4 a_Color;

        varying vec3 v_PositionEye;
        varying vec3 v_WorldPos;
        varying vec3 v_NormalEye;
        varying vec3 v_NormalWorld;
        varying vec4 v_Color;
        varying float v_Depth;

        void main() {
            vec4 posEye = u_MVMatrix * a_Position;
            vec4 posWorld = u_ModelMatrix * a_Position;
            v_PositionEye = posEye.xyz;
            v_WorldPos = posWorld.xyz;
            v_NormalEye = normalize((u_NormalMatrix * vec4(a_Normal, 0.0)).xyz);
            v_NormalWorld = normalize((u_ModelMatrix * vec4(a_Normal, 0.0)).xyz);
            v_Color = a_Color;
            v_Depth = -posEye.z;
            gl_Position = u_MVPMatrix * a_Position;
        }
    """

    const val FRAGMENT_SHADER_MAIN = """
        precision mediump float;

        uniform vec3 u_LightDir;
        uniform vec3 u_LightColor;
        uniform vec3 u_AmbientColor;
        uniform vec3 u_SkyTint;
        uniform vec3 u_GroundTint;
        uniform vec4 u_FogColor;
        uniform float u_FogStart;
        uniform float u_FogEnd;
        uniform float u_Wetness;
        uniform float u_Time;

        uniform vec3 u_PointLightPos;
        uniform vec3 u_PointLightColor;
        uniform float u_PointLightRadius;

        uniform vec3 u_FirePos;
        uniform vec3 u_FireColor;
        uniform float u_FireRadius;

        uniform sampler2D u_Texture;
        uniform float u_TexScale;
        uniform float u_TexStrength;

        varying vec3 v_PositionEye;
        varying vec3 v_WorldPos;
        varying vec3 v_NormalEye;
        varying vec3 v_NormalWorld;
        varying vec4 v_Color;
        varying float v_Depth;

        float hash(vec2 p) {
            return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
        }

        float noise2(vec2 p) {
            vec2 i = floor(p);
            vec2 f = fract(p);
            f = f * f * (3.0 - 2.0 * f);
            float a = hash(i);
            float b = hash(i + vec2(1.0, 0.0));
            float c = hash(i + vec2(0.0, 1.0));
            float d = hash(i + vec2(1.0, 1.0));
            return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
        }

        void main() {
            vec3 norm = normalize(v_NormalEye);
            vec3 wNorm = normalize(v_NormalWorld);
            vec3 viewDir = normalize(-v_PositionEye);
            vec3 sunDir = normalize(-u_LightDir);

            // Real triplanar-mapped OpenGL ES 2.0 bitmap texture (no UV stretching on walls/hills/heads)
            vec3 blend = abs(wNorm);
            blend = max(blend - vec3(0.2), vec3(0.0));
            blend /= max(blend.x + blend.y + blend.z, 0.001);
            vec3 texX = texture2D(u_Texture, v_WorldPos.zy * u_TexScale).rgb;
            vec3 texY = texture2D(u_Texture, v_WorldPos.xz * u_TexScale).rgb;
            vec3 texZ = texture2D(u_Texture, v_WorldPos.xy * u_TexScale).rgb;
            vec3 triTex = texX * blend.x + texY * blend.y + texZ * blend.z;
            // Re-center texture brightness around 1.0 while keeping crisp high-end contrast
            vec3 texDetail = mix(vec3(1.0), triTex * 1.34, u_TexStrength);

            // Micro-weathering & height grounding AO
            vec2 uv = v_WorldPos.xz * 0.45 + v_WorldPos.yy * 0.35;
            float n1 = noise2(uv * 2.2);
            float surfaceGrain = mix(0.90, 1.10, n1);
            float groundAO = clamp(0.68 + v_WorldPos.y * 0.22, 0.68, 1.0);
            vec3 baseRgb = v_Color.rgb * texDetail * surfaceGrain * groundAO;

            // Rain wetness darkens porous surfaces and boosts sheen
            baseRgb *= mix(1.0, 0.75, u_Wetness);

            // Hemisphere ambient (RDR1-style warm sky + earthy ground bounce)
            float hemi = wNorm.y * 0.5 + 0.5;
            vec3 hemiAmbient = mix(u_GroundTint, u_SkyTint, hemi) * 0.60 + u_AmbientColor * 0.58;

            // Wrap diffuse directional sun light (softer cinematic shadows)
            float ndl = dot(norm, sunDir);
            float wrapDiff = max((ndl + 0.25) / 1.25, 0.0);
            vec3 diffuse = wrapDiff * u_LightColor;

            // Subtle Blinn-Phong specular (steel helmets, wet ground, tanks)
            vec3 halfVec = normalize(sunDir + viewDir);
            float specPow = mix(22.0, 56.0, u_Wetness);
            float spec = pow(max(dot(norm, halfVec), 0.0), specPow);
            vec3 specular = u_LightColor * spec * mix(0.18, 0.45, u_Wetness);

            // Golden-hour rim light / Fresnel silhouette
            float rim = pow(1.0 - max(dot(norm, viewDir), 0.0), 3.0);
            vec3 rimLight = u_LightColor * rim * 0.32 * max(hemi, 0.35);

            // Muzzle flash / explosion dynamic point light (eye-space)
            vec3 toPoint = u_PointLightPos - v_PositionEye;
            float dist = length(toPoint);
            float pointDiff = max(dot(norm, normalize(toPoint)), 0.0);
            float att = clamp(1.0 - (dist / max(u_PointLightRadius, 0.01)), 0.0, 1.0);
            att = att * att;
            vec3 pointLighting = u_PointLightColor * pointDiff * att;

            // Flickering warm campfire / burning ruin point light (world-space)
            vec3 toFire = u_FirePos - v_WorldPos;
            float fDist = length(toFire);
            float flicker = 0.85 + 0.15 * sin(u_Time * 11.0 + v_WorldPos.x * 0.4) * cos(u_Time * 7.3);
            float fDiff = max(dot(wNorm, normalize(toFire)), 0.0) * 0.75 + 0.25;
            float fAtt = clamp(1.0 - (fDist / max(u_FireRadius, 0.01)), 0.0, 1.0);
            fAtt = fAtt * fAtt;
            vec3 fireLighting = u_FireColor * fDiff * fAtt * flicker;

            vec3 litColor = baseRgb * (hemiAmbient + diffuse + pointLighting + fireLighting) + specular + rimLight;

            // Soft filmic tone-mapping (RDR1 cinematic contrast)
            litColor = litColor / (litColor + vec3(0.58));
            litColor = pow(max(litColor, vec3(0.0)), vec3(0.92));

            // Exponential aerial perspective fog with warm sun-scattering halo
            float fogRange = max(u_FogEnd - u_FogStart, 1.0);
            float fogLin = clamp((v_Depth - u_FogStart) / fogRange, 0.0, 1.0);
            float fogFactor = fogLin * fogLin * (3.0 - 2.0 * fogLin);
            float sunScatter = pow(max(dot(-viewDir, sunDir), 0.0), 4.0);
            vec3 scatterFog = mix(u_FogColor.rgb, u_LightColor * 1.15, sunScatter * 0.35);

            gl_FragColor = vec4(mix(litColor, scatterFog, fogFactor), v_Color.a);
        }
    """

    const val VERTEX_SHADER_SKY = """
        uniform mat4 u_MVPMatrix;
        attribute vec4 a_Position;
        varying vec3 v_Dir;

        void main() {
            v_Dir = normalize(a_Position.xyz);
            gl_Position = u_MVPMatrix * a_Position;
        }
    """

    const val FRAGMENT_SHADER_SKY = """
        precision mediump float;
        uniform vec3 u_ZenithColor;
        uniform vec3 u_HorizonColor;
        uniform vec3 u_SunDir;
        uniform vec3 u_SunColor;
        uniform float u_Time;
        uniform float u_StarVisibility;
        uniform float u_CloudDensity;

        varying vec3 v_Dir;

        float hash(vec2 p) {
            return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
        }

        float noise2(vec2 p) {
            vec2 i = floor(p);
            vec2 f = fract(p);
            f = f * f * (3.0 - 2.0 * f);
            float a = hash(i);
            float b = hash(i + vec2(1.0, 0.0));
            float c = hash(i + vec2(0.0, 1.0));
            float d = hash(i + vec2(1.0, 1.0));
            return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
        }

        float fbm(vec2 p) {
            float v = 0.0;
            v += 0.50 * noise2(p);
            v += 0.25 * noise2(p * 2.1 + vec2(1.7, 3.2));
            v += 0.15 * noise2(p * 4.3 + vec2(4.1, 1.9));
            return v;
        }

        void main() {
            vec3 d = normalize(v_Dir);
            float h = clamp(d.y, 0.0, 1.0);

            // Smooth atmospheric sky gradient
            vec3 col = mix(u_HorizonColor, u_ZenithColor, pow(h, 0.55));

            // Glowing sun / moon disc & warm horizon scatter
            float sunDot = max(dot(d, normalize(-u_SunDir)), 0.0);
            float halo = pow(sunDot, 12.0) * 0.42;
            float disc = smoothstep(0.9965, 0.9990, sunDot);
            col += u_SunColor * (halo + disc * 1.4);

            // Drifting layered clouds
            if (d.y > 0.04) {
                vec2 cloudUv = (d.xz / (d.y + 0.18)) * 1.6 + vec2(u_Time * 0.015, u_Time * 0.006);
                float c = fbm(cloudUv);
                float cloudMask = smoothstep(0.46 - u_CloudDensity * 0.14, 0.78, c);
                vec3 cloudLit = mix(u_HorizonColor * 1.15, u_SunColor * 1.05, pow(sunDot, 3.0) * 0.5 + 0.2);
                col = mix(col, cloudLit, cloudMask * smoothstep(0.04, 0.22, d.y) * 0.75);
            }

            // Subtle twinkling stars at night
            if (u_StarVisibility > 0.05 && d.y > 0.08) {
                vec2 sUv = floor(d.xz / (d.y + 0.05) * 90.0);
                float star = hash(sUv);
                if (star > 0.993) {
                    float twinkle = 0.65 + 0.35 * sin(u_Time * 4.0 + star * 100.0);
                    col += vec3(0.9, 0.92, 1.0) * twinkle * u_StarVisibility * d.y;
                }
            }

            gl_FragColor = vec4(col, 1.0);
        }
    """

    const val VERTEX_SHADER_PARTICLE = """
        uniform mat4 u_MVPMatrix;
        attribute vec4 a_Position;
        attribute vec4 a_Color;
        attribute float a_Size;

        varying vec4 v_Color;

        void main() {
            v_Color = a_Color;
            gl_Position = u_MVPMatrix * a_Position;
            gl_PointSize = clamp(a_Size * (220.0 / max(gl_Position.w, 1.0)), 2.0, 56.0);
        }
    """

    const val FRAGMENT_SHADER_PARTICLE = """
        precision mediump float;
        varying vec4 v_Color;

        void main() {
            vec2 coord = gl_PointCoord - vec2(0.5);
            float distSq = dot(coord, coord);
            if (distSq > 0.25) discard;
            float alpha = (0.25 - distSq) * 4.0 * v_Color.a;
            gl_FragColor = vec4(v_Color.rgb, alpha);
        }
    """

    const val VERTEX_SHADER_GLTF = """
        uniform mat4 u_MVPMatrix;
        uniform mat4 u_MVMatrix;
        uniform mat4 u_NormalMatrix;
        uniform mat4 u_ModelMatrix;

        attribute vec4 a_Position;
        attribute vec3 a_Normal;
        attribute vec4 a_Tangent;
        attribute vec2 a_TexCoord;

        varying vec3 v_WorldPos;
        varying vec3 v_NormalWorld;
        varying vec3 v_TangentWorld;
        varying float v_TangentSign;
        varying vec2 v_TexCoord;
        varying float v_Depth;

        void main() {
            vec4 posEye = u_MVMatrix * a_Position;
            vec4 posWorld = u_ModelMatrix * a_Position;
            v_WorldPos = posWorld.xyz;
            v_NormalWorld = normalize((u_ModelMatrix * vec4(a_Normal, 0.0)).xyz);
            v_TangentWorld = normalize((u_ModelMatrix * vec4(a_Tangent.xyz, 0.0)).xyz);
            v_TangentSign = a_Tangent.w;
            v_TexCoord = a_TexCoord;
            v_Depth = -posEye.z;
            gl_Position = u_MVPMatrix * a_Position;
        }
    """

    const val FRAGMENT_SHADER_GLTF = """
        precision mediump float;

        uniform vec3 u_CameraPos;
        uniform vec3 u_LightDir;
        uniform vec3 u_LightColor;
        uniform vec3 u_AmbientColor;
        uniform vec3 u_SkyTint;
        uniform vec3 u_GroundTint;
        uniform vec4 u_FogColor;
        uniform float u_FogStart;
        uniform float u_FogEnd;
        uniform float u_Wetness;
        uniform float u_Time;

        uniform vec3 u_PointLightPos;
        uniform vec3 u_PointLightColor;
        uniform float u_PointLightRadius;

        uniform vec3 u_FirePos;
        uniform vec3 u_FireColor;
        uniform float u_FireRadius;

        uniform sampler2D u_Texture;
        uniform sampler2D u_NormalMap;
        uniform sampler2D u_MrMap;
        uniform vec3 u_BaseTint;
        uniform float u_UseTexture;
        uniform float u_UseNormalMap;
        uniform float u_UseMrMap;
        uniform float u_MetallicFactor;
        uniform float u_RoughnessFactor;
        uniform float u_AlphaCutoff;

        varying vec3 v_WorldPos;
        varying vec3 v_NormalWorld;
        varying vec3 v_TangentWorld;
        varying float v_TangentSign;
        varying vec2 v_TexCoord;
        varying float v_Depth;

        void main() {
            // Sample baseColor early so alpha-cutout leaves/fur discard before heavy PBR math
            vec4 texRgba = texture2D(u_Texture, v_TexCoord);
            if (u_UseTexture > 0.5 && u_AlphaCutoff > 0.01 && texRgba.a < u_AlphaCutoff) {
                discard;
            }

            vec3 geomN = normalize(v_NormalWorld);
            if (!gl_FrontFacing) geomN = -geomN;

            // Gram-Schmidt re-orthogonalized world-space TBN for tangent-space normal maps
            vec3 wNorm = geomN;
            vec3 tProj = v_TangentWorld - geomN * dot(geomN, v_TangentWorld);
            float tLen = length(tProj);
            if (u_UseNormalMap > 0.5 && tLen > 0.001) {
                vec3 T = tProj / tLen;
                vec3 B = cross(geomN, T) * v_TangentSign;
                vec3 mapN = texture2D(u_NormalMap, v_TexCoord).xyz * 2.0 - 1.0;
                mapN.xy *= 1.15;
                wNorm = normalize(T * mapN.x + B * mapN.y + geomN * mapN.z);
            }

            vec3 viewDir = normalize(u_CameraPos - v_WorldPos);
            vec3 sunDir = normalize(-u_LightDir);

            // Base color & grounding AO
            vec3 texSample = mix(vec3(1.0), texRgba.rgb, u_UseTexture);
            float groundAO = clamp(0.72 + v_WorldPos.y * 0.14, 0.72, 1.0);
            vec3 baseRgb = texSample * u_BaseTint * groundAO;
            baseRgb *= mix(1.0, 0.78, u_Wetness);

            // glTF 2.0 metallicRoughness texture: Green = roughness, Blue = metallic
            vec4 mrSample = texture2D(u_MrMap, v_TexCoord);
            float roughness = mix(u_RoughnessFactor, mrSample.g * u_RoughnessFactor, u_UseMrMap);
            float metallic = mix(u_MetallicFactor, mrSample.b * u_MetallicFactor, u_UseMrMap);
            roughness = clamp(mix(roughness, roughness * 0.52, u_Wetness), 0.12, 1.0);
            metallic = clamp(metallic, 0.0, 1.0);

            // Energy-conserving PBR diffuse/specular split
            vec3 diffuseColor = baseRgb * (1.0 - metallic * 0.85);
            vec3 f0 = mix(vec3(0.04), baseRgb, metallic);
            float ndv = max(dot(wNorm, viewDir), 0.001);
            vec3 fresnel = f0 + (vec3(1.0) - f0) * pow(1.0 - ndv, 5.0);

            // Hemisphere sky/ground ambient + metal environment reflection
            float hemi = wNorm.y * 0.5 + 0.5;
            vec3 hemiAmbient = mix(u_GroundTint, u_SkyTint, hemi) * 0.62 + u_AmbientColor * 0.60;
            vec3 reflDir = reflect(-viewDir, wNorm);
            float reflHemi = clamp(reflDir.y * 0.5 + 0.5, 0.0, 1.0);
            vec3 envColor = mix(u_GroundTint, u_SkyTint, reflHemi) * (1.0 - roughness * 0.62);
            vec3 envSpec = envColor * fresnel * (0.30 + 0.90 * metallic) * (1.0 - roughness * 0.50);

            // Directional sun wrap diffuse + roughness-driven normalized Blinn-Phong specular
            float ndl = dot(wNorm, sunDir);
            float wrapDiff = max((ndl + 0.22) / 1.22, 0.0);
            vec3 diffuse = wrapDiff * u_LightColor;

            vec3 halfVec = normalize(sunDir + viewDir);
            float ndh = max(dot(wNorm, halfVec), 0.0);
            float specPow = mix(112.0, 8.0, roughness * roughness);
            float specNorm = (specPow + 8.0) / 25.13;
            vec3 specular = fresnel * pow(ndh, specPow) * specNorm * 0.28 * max(ndl, 0.0) * u_LightColor;

            // Golden-hour rim light
            float rim = pow(1.0 - ndv, 3.0);
            vec3 rimLight = u_LightColor * rim * mix(0.24, 0.42, metallic) * max(hemi, 0.35);

            // Explosion / flashlight dynamic point light (world-space)
            vec3 toPoint = u_PointLightPos - v_WorldPos;
            float dist = length(toPoint);
            float pointDiff = max(dot(wNorm, normalize(toPoint)), 0.0);
            float att = clamp(1.0 - (dist / max(u_PointLightRadius, 0.01)), 0.0, 1.0);
            att = att * att;
            vec3 pointLighting = u_PointLightColor * pointDiff * att;

            // Flickering warm campfire / burning ruin point light (world-space)
            vec3 toFire = u_FirePos - v_WorldPos;
            float fDist = length(toFire);
            float flicker = 0.85 + 0.15 * sin(u_Time * 11.0 + v_WorldPos.x * 0.4) * cos(u_Time * 7.3);
            float fDiff = max(dot(wNorm, normalize(toFire)), 0.0) * 0.75 + 0.25;
            float fAtt = clamp(1.0 - (fDist / max(u_FireRadius, 0.01)), 0.0, 1.0);
            fAtt = fAtt * fAtt;
            vec3 fireLighting = u_FireColor * fDiff * fAtt * flicker;

            vec3 litColor = diffuseColor * (hemiAmbient + diffuse + pointLighting + fireLighting) + specular + envSpec + rimLight;
            litColor = litColor / (litColor + vec3(0.58));
            litColor = pow(max(litColor, vec3(0.0)), vec3(0.92));

            float fogRange = max(u_FogEnd - u_FogStart, 1.0);
            float fogLin = clamp((v_Depth - u_FogStart) / fogRange, 0.0, 1.0);
            float fogFactor = fogLin * fogLin * (3.0 - 2.0 * fogLin);
            float sunScatter = pow(max(dot(-viewDir, sunDir), 0.0), 4.0);
            vec3 scatterFog = mix(u_FogColor.rgb, u_LightColor * 1.15, sunScatter * 0.35);

            gl_FragColor = vec4(mix(litColor, scatterFog, fogFactor), 1.0);
        }
    """

    fun createProgram(vertexSource: String, fragmentSource: String): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        if (vertexShader == 0) return 0

        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        if (fragmentShader == 0) return 0

        val program = GLES20.glCreateProgram()
        if (program != 0) {
            GLES20.glAttachShader(program, vertexShader)
            GLES20.glAttachShader(program, fragmentShader)
            GLES20.glLinkProgram(program)

            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0)
            if (linkStatus[0] != GLES20.GL_TRUE) {
                Log.e(TAG, "Error linking program: " + GLES20.glGetProgramInfoLog(program))
                GLES20.glDeleteProgram(program)
                return 0
            }
        }
        return program
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES20.glCreateShader(type)
        if (shader != 0) {
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)

            val compileStatus = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compileStatus, 0)
            if (compileStatus[0] == 0) {
                Log.e(TAG, "Error compiling shader: " + GLES20.glGetShaderInfoLog(shader))
                GLES20.glDeleteShader(shader)
                return 0
            }
        }
        return shader
    }
}
