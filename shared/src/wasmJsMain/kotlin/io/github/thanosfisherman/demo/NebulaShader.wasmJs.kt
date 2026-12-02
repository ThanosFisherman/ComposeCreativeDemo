// wasmJsMain — identical to NebulaShader.jvm.kt (both go through Skiko).
package io.github.thanosfisherman.demo

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

private class SkikoNebulaShader : NebulaShader {
    private val builder: RuntimeShaderBuilder? =
        runCatching { RuntimeShaderBuilder(RuntimeEffect.makeForShader(NEBULA_SKSL)) }
            .onFailure { println("Nebula shader unavailable: ${it.message}") }
            .getOrNull()

    override fun brush(size: Size, time: Float): Brush? {
        val b = builder ?: return null
        b.uniform("size", size.width, size.height)
        b.uniform("time", time)
        return ShaderBrush(b.makeShader().asComposeShader())
    }
}

actual fun createNebulaShader(): NebulaShader = SkikoNebulaShader()
