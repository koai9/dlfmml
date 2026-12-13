package com.koai9.dlfmml

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

data class Song(val title: String, val url: String)

val songs = listOf(
    Song("Test Song 1", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
    Song("Test Song 2", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3")
)

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) { App(player) }
            }
        }
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

@Composable
fun App(player: ExoPlayer) {
    var query by remember { mutableStateOf("") }
    var current by remember { mutableStateOf<Song?>(null) }
    var playing by remember { mutableStateOf(player.isPlaying) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    Column(Modifier.safeDrawingPadding().padding(16.dp)) {
        Text("DLFMML", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search") },
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(Modifier.weight(1f)) {
            items(songs.filter { it.title.contains(query, ignoreCase = true) }) { song ->
                Text(
                    song.title,
                    Modifier.fillMaxWidth().clickable {
                        current = song
                        player.setMediaItem(MediaItem.fromUri(song.url))
                        player.prepare()
                        player.play()
                    }.padding(vertical = 16.dp)
                )
            }
        }
        current?.let { song ->
            Text(song.title)
            Button(onClick = { if (playing) player.pause() else player.play() }) {
                Text(if (playing) "Pause" else "Play")
            }
        }
    }
}
