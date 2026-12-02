// commonMain
package io.github.thanosfisherman.demo

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/*
 * Animated nebula background: two layers of fractal (fBm) value noise, the second domain-warped
 * by the first, which is what gives it wispy filaments instead of uniform fog.
 *
 * ONE shader source shared by every platform — SkSL (Skiko: desktop + wasm) and AGSL (Android 13+)
 * are close enough that this compiles as both. Constraints I stuck to so it stays portable:
 * constant-bound loops only, no texture sampling, `half4 main(float2)` entry point.
 *
 * Tune the look right in the string: palette = the three float3 colors, drift speed = `time * 0.03`,
 * overall brightness = the final `col *= 0.55`, cloud scale = the `1.6` / `2.2` multipliers.
 */

internal const val NEBULA_SKSL = """
uniform float2 size;
uniform float time;

float hash(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i), hash(i + float2(1.0, 0.0)), f.x),
        mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), f.x),
        f.y
    );
}

// 3-octave fbm — used for the cheap warp layer.
float fbm3(float2 p) {
    float value = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 3; i++) {
        value += amp * noise(p);
        p = p * 2.02 + float2(11.7, 3.1);
        amp *= 0.5;
    }
    return value;
}

// 4-octave fbm — used for the detailed cloud layer.
float fbm4(float2 p) {
    float value = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        value += amp * noise(p);
        p = p * 2.02 + float2(11.7, 3.1);
        amp *= 0.5;
    }
    return value;
}

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / size.y;
    float t = time * 0.045;

    // Cache the warp at 3 octaves — cheaper, and visually nearly identical
    // to the 4-octave version at this frequency.
    float warp = fbm3(uv * 1.6 + float2(t, -t * 0.6));
    // optional: mild contrast boost to compensate for the missing octave
    warp = warp * 1.08;

    // Detailed cloud layer still uses 4 octaves so it doesn't band.
    float cloud = fbm4(uv * 2.2 + warp * 1.4 + float2(-t * 0.5, t));

    float density = smoothstep(0.38, 0.82, cloud);

    // Turquoise palette
    float3 deepTeal  = float3(0.0, 0.0, 0.0);
    float3 midTeal   = float3(0.00, 0.35, 0.38);
    float3 cyan      = float3(0.10, 0.70, 0.72);
    float3 paleAqua  = float3(0.55, 0.95, 0.90);

    float3 col = mix(deepTeal, midTeal, density);
    col = mix(col, cyan, density * 0.7);
    col = mix(col, paleAqua, smoothstep(0.80, 1.0, cloud) * 0.5);
    col *= 0.55;
    float dither = (hash(floor(fragCoord)) - 0.5) / 255.0;
    col = clamp(col + dither, 0.0, 1.0);

    return half4(half3(col), 1.0);
}
"""

/** Platform-specific half: builds a brush for the shader, or null where runtime shaders aren't supported. */
interface NebulaShader {
    fun brush(size: Size, time: Float): Brush?
}

expect fun createNebulaShader(): NebulaShader

/** Owns the compiled shader and the animation clock. Create once with remember { Nebula() }. */
class Nebula {
    private val shader by lazy { createNebulaShader() }
    private var time = 0f

    /** Call once per frame from onUpdate — NOT from onDraw, which can run more than once per frame. */
    fun update(dt: Float) {
        time += dt
    }

    internal fun brush(size: Size): Brush? = shader.brush(size, time)
}

/** Fills the whole canvas with the nebula, or black when shaders are unsupported. */
fun DrawScope.drawNebula(nebula: Nebula) {
    val brush = nebula.brush(size)
    if (brush == null) drawRect(color = Color.Black) else drawRect(brush = brush)
}
