// androidMain
package io.github.thanosfisherman.demo

import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ShaderBrush

private class AndroidNebulaShader : NebulaShader {
    // Typed as the always-present Shader supertype, with every RuntimeShader reference isolated
    // inside @RequiresApi(33) helpers — below Android 13 the class simply never touches them.
    private val shader: Shader? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { createShader() }
                .onFailure { println("Nebula shader unavailable: ${it.message}") }
                .getOrNull()
        } else null

    override fun brush(size: Size, time: Float): Brush? {
        val s = shader ?: return null // Android < 13: caller falls back to its plain background
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) updateUniforms(s, size, time)
        return ShaderBrush(s)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun createShader(): Shader = RuntimeShader(NEBULA_SKSL)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun updateUniforms(shader: Shader, size: Size, time: Float) {
        (shader as RuntimeShader).apply {
            setFloatUniform("size", size.width, size.height)
            setFloatUniform("time", time)
        }
    }
}

actual fun createNebulaShader(): NebulaShader = AndroidNebulaShader()
