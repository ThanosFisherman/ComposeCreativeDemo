// jvmMain / desktopMain — identical to NebulaShader.wasmJs.kt (both go through Skiko).
// If you have a shared non-Android Skiko source set, keep ONE copy there instead.
package io.github.thanosfisherman.demo

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

private class SkikoNebulaShader : NebulaShader {
    // Compiled once. A bad SkSL string throws here, so report it loudly instead of silently
    // swallowing it — otherwise a shader typo just looks like "no nebula" with no explanation.
    private val builder: RuntimeShaderBuilder? =
        runCatching { RuntimeShaderBuilder(RuntimeEffect.makeForShader(NEBULA_SKSL)) }
            .onFailure { println("Nebula shader unavailable: ${it.message}") }
            .getOrNull()

    override fun brush(size: Size, time: Float): Brush? {
        val b = builder ?: return null
        b.uniform("size", size.width, size.height)
        b.uniform("time", time)
        return ShaderBrush(b.makeShader().asComposeShader()) // one small native shader object per frame
    }
}

actual fun createNebulaShader(): NebulaShader = SkikoNebulaShader()
