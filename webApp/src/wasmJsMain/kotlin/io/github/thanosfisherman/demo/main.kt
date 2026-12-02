package io.github.thanosfisherman.demo

import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import io.github.thanosfisherman.demo.audioUtils.MusicTrack
import io.github.thanosfisherman.demo.audioUtils.SoundTrack
import io.github.thanosfisherman.demo.audioUtils.getAudioManager
import io.github.thanosfisherman.demo.ballsoffury.BouncingBallsInVGame
import io.github.thanosfisherman.demo.pendulums.PendulumsDemo
import io.github.thanosfisherman.demo.swarm.SwarmDemo
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event

@OptIn(ExperimentalComposeUiApi::class)
fun main() {

    val audioManager = getAudioManager().also { it.init() }
    val nebula = Nebula()

    ComposeViewport(document.body!!) {
        var started by remember { mutableStateOf(false) }
        if (!started) {
            StartOverlay(onStart = {
                started = true
            })
        } else {
            DemoNavigator(
                demos = listOf(
                    Demo("Swarm") {
                        LaunchedEffect(Unit) {
                            audioManager.stopAllMusic()
                        }
                        SwarmDemo { freq ->
                            audioManager.playSound(SoundTrack.Swarm, 0.62f, freq)
                        }
                    },
                    Demo("Pendulums") {
                        LaunchedEffect(Unit) {
                            audioManager.playMusic(MusicTrack.Pendulums, volume = 0.5f)
                        }
                        PendulumsDemo(onCrossedCenterSmall = { freq ->
                            audioManager.playSound(SoundTrack.Pendulums, 0.60f, freq)
                        }, onCrossedCenterBig = { freq ->
                            audioManager.playSound(SoundTrack.Bass, 0.88f, freq)
                        })
                    },
                    Demo("The balls of Fury") {
                        LaunchedEffect(Unit) {
                            audioManager.playMusic(MusicTrack.BouncingBalls)
                        }
                        BouncingBallsInVGame(nebula = nebula, onBounce = { freq ->
                            audioManager.playSound(SoundTrack.BouncingBalls, 0.42f, freq)
                        })
                    }
                )
            )
        }
    }

    window.addEventListener("beforeunload", { _: Event ->
        audioManager.dispose()
    })
}