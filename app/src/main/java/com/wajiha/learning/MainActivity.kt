package com.wajiha.learning

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class Letter(val glyph: String, val word: String, val emoji: String)

val banglaVowels = listOf(
    Letter("অ", "অজগর", "🐍"),
    Letter("আ", "আম", "🥭"),
    Letter("ই", "ইঁদুর", "🐭"),
    Letter("ঈ", "ঈগল", "🦅"),
    Letter("উ", "উট", "🐪"),
    Letter("ঊ", "ঊষা", "🌅"),
    Letter("ঋ", "ঋষি", "🧙"),
    Letter("এ", "এলাচ", "🌿"),
    Letter("ঐ", "ঐরাবত", "🐘"),
    Letter("ও", "ওল", "🍠"),
    Letter("ঔ", "ঔষধ", "💊")
)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("bn", "BD"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale("bn"))
                }
            }
        }
        setContent {
            LearningApp(onSpeak = { text ->
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            })
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningApp(onSpeak: (String) -> Unit) {
    MaterialTheme {
        var stars by remember { mutableIntStateOf(0) }
        val learned = remember { mutableStateListOf<String>() }

        Scaffold(
            topBar = { TopAppBar(title = { Text("Wajiha's Learning and Playing App") }) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("⭐ $stars", fontSize = 28.sp)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(banglaVowels) { letter ->
                        Card(onClick = {
                            onSpeak("${letter.glyph}, ${letter.word}")
                            if (letter.glyph !in learned) {
                                learned.add(letter.glyph)
                                stars++
                            }
                        }) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(letter.glyph, fontSize = 48.sp)
                                Text(letter.emoji, fontSize = 32.sp)
                                Text(letter.word, fontSize = 18.sp)
                            }
                        }
                    }
                }

                if (learned.size == banglaVowels.size) {
                    Text("🏆 সব স্বরবর্ণ শেখা হয়ে গেছে!", fontSize = 20.sp)
                }
            }
        }
    }
}
