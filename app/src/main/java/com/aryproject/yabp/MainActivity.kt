package com.aryproject.yabp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aryproject.yabp.extractor.NewPipeInititializer
import com.aryproject.yabp.extractor.StreamExtractorHelper
import com.aryproject.yabp.player.PlayerManager
import com.aryproject.yabp.service.PlaybackService
import com.aryproject.yabp.ui.theme.YABPTheme
import org.schabi.newpipe.extractor.services.youtube.extractors.YoutubeStreamExtractor

class MainActivity : ComponentActivity() {

    //private lateinit var playerManager: PlayerManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NewPipeInititializer.init(this)

        //playerManager = PlayerManager.getInstance(this)


        enableEdgeToEdge()
        setContent {

            /*YABPTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }*/
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }

        //test automatique au démarrage, à supprimer après
        //testPlayback()
        // Test automatique au démarrage (supprime plus tard)
        val testVideoUrl = "https://www.youtube.com/watch?v=kPa7bsKwL-c"
        startPlaybackService(testVideoUrl)
    }

    private fun testPlayback() {
        val testVideoUrl = "https://www.youtube.com/watch?v=kPa7bsKwL-c"   // Change par une autre vidéo si tu veux

        Log.d("MainActivity", "Lancement test playback pour : $testVideoUrl")

        //playerManager.playFromYoutubeUrl(testVideoUrl)
    }

    private fun startPlaybackService(youtubeUrl: String) {
        val intent = Intent(this, PlaybackService::class.java).apply {
            action = PlaybackService.ACTION_PLAY
            putExtra(PlaybackService.EXTRA_YOUTUBE_URL, youtubeUrl)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        android.widget.Toast.makeText(this, "Service lancé – musique en arrière-plan", android.widget.Toast.LENGTH_SHORT).show()
    }

    // Nettoyage quand l'activité est détruite
    override fun onDestroy() {
        // On ne release pas encore le player ici (car on va passer en Service bientôt)
        super.onDestroy()
    }

}

/*
@Composable
fun Greeting(playerManager: PlayerManager) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}*/
@Composable
fun MainScreen(){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "YouTube Audio Background Player",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(40.dp))

        /*Button(
            onClick = { playerManager.resume() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("▶️  Reprendre")
        }*/

        Spacer(modifier = Modifier.height(12.dp))

        /*Button(
            onClick = { playerManager.pause() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("⏸️  Pause")
        }*/

        Spacer(modifier = Modifier.height(12.dp))

        /*Button(
            onClick = {
                playerManager.stopAndRelease()
                android.util.Log.d("MainActivity", "Player arrêté et libéré")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("⏹️  Stop & Release")
        }*/

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Regarde les logs dans Logcat\n(PlayerManager + TestExtract)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
/*
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    YABPTheme {
        Greeting("Android")
    }
}*/