package io.github.thanosfisherman.demo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import io.github.thanosfisherman.demo.audioUtils.*
import io.github.thanosfisherman.demo.ballsoffury.BouncingBallsInVGame
import io.github.thanosfisherman.demo.pendulums.PendulumsDemo
import io.github.thanosfisherman.demo.swarm.SwarmDemo

class MainActivity : ComponentActivity() {

    private lateinit var audioManager: AudioManager
    private lateinit var nebula: Nebula

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        initializeAudioManager(this)
        audioManager = getAudioManager()
        nebula = Nebula()

        setContent {

            var started by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                audioManager.init()
            }

            DisposableEffect(Unit) {
                onDispose {
                    audioManager.dispose()
                }
            }

            MaterialTheme {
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
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("MainActivity", "onDestroy")
        audioManager.dispose()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    BouncingBallsInVGame(nebula = Nebula())
}