
package com.wajiha.learning

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class LearningItem(
    val bn: String,
    val en: String,
    val emoji: String
)

data class LearningCategory(
    val id: String,
    val bn: String,
    val en: String,
    val emoji: String,
    val color: Color,
    val items: List<LearningItem>
)

private val categories = listOf(
    LearningCategory(
        "letters", "বর্ণমালা", "Alphabet", "🔤",
        Color(0xFFFFE0B2),
        listOf(
            LearningItem("অ — অজগর", "A — Apple", "🍎"),
            LearningItem("আ — আম", "B — Ball", "⚽"),
            LearningItem("ই — ইঁদুর", "C — Cat", "🐱"),
            LearningItem("ঈ — ঈগল", "D — Dog", "🐶"),
            LearningItem("উ — উট", "E — Elephant", "🐘"),
            LearningItem("এ — একতারা", "F — Fish", "🐟")
        )
    ),
    LearningCategory(
        "numbers", "সংখ্যা", "Numbers", "🔢",
        Color(0xFFD1F2EB),
        listOf(
            LearningItem("এক", "One", "1️⃣"),
            LearningItem("দুই", "Two", "2️⃣"),
            LearningItem("তিন", "Three", "3️⃣"),
            LearningItem("চার", "Four", "4️⃣"),
            LearningItem("পাঁচ", "Five", "5️⃣"),
            LearningItem("ছয়", "Six", "6️⃣"),
            LearningItem("সাত", "Seven", "7️⃣"),
            LearningItem("আট", "Eight", "8️⃣"),
            LearningItem("নয়", "Nine", "9️⃣"),
            LearningItem("দশ", "Ten", "🔟")
        )
    ),
    LearningCategory(
        "animals", "প্রাণী", "Animals", "🦁",
        Color(0xFFFFF0B3),
        listOf(
            LearningItem("সিংহ", "Lion", "🦁"),
            LearningItem("বাঘ", "Tiger", "🐯"),
            LearningItem("হাতি", "Elephant", "🐘"),
            LearningItem("বানর", "Monkey", "🐵"),
            LearningItem("বিড়াল", "Cat", "🐱"),
            LearningItem("কুকুর", "Dog", "🐶")
        )
    ),
    LearningCategory(
        "fruits", "ফলমূল", "Fruits", "🍓",
        Color(0xFFFFDDE5),
        listOf(
            LearningItem("আম", "Mango", "🥭"),
            LearningItem("আপেল", "Apple", "🍎"),
            LearningItem("কলা", "Banana", "🍌"),
            LearningItem("কমলা", "Orange", "🍊"),
            LearningItem("আঙুর", "Grapes", "🍇"),
            LearningItem("তরমুজ", "Watermelon", "🍉")
        )
    ),
    LearningCategory(
        "colors", "রং", "Colors", "🎨",
        Color(0xFFE8DAF8),
        listOf(
            LearningItem("লাল", "Red", "🔴"),
            LearningItem("নীল", "Blue", "🔵"),
            LearningItem("সবুজ", "Green", "🟢"),
            LearningItem("হলুদ", "Yellow", "🟡"),
            LearningItem("কমলা", "Orange", "🟠"),
            LearningItem("বেগুনি", "Purple", "🟣")
        )
    ),
    LearningCategory(
        "shapes", "আকৃতি", "Shapes", "🔷",
        Color(0xFFD9E8FF),
        listOf(
            LearningItem("বৃত্ত", "Circle", "⚪"),
            LearningItem("বর্গ", "Square", "🟦"),
            LearningItem("ত্রিভুজ", "Triangle", "🔺"),
            LearningItem("হৃদয়", "Heart", "❤️"),
            LearningItem("তারা", "Star", "⭐"),
            LearningItem("আয়তক্ষেত্র", "Rectangle", "▰")
        )
    )
)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }

        setContent {
            LearningApp { text, language ->
                if (ttsReady) {
                    val locale = if (language == "বাংলা") {
                        Locale("bn", "BD")
                    } else {
                        Locale.US
                    }

                    val result = tts?.setLanguage(locale)

                    if (result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        tts?.speak(
                            text,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "learning_speech"
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningApp(onSpeak: (String, String) -> Unit) {
    var child by remember { mutableStateOf("Wajiha") }
    var language by remember { mutableStateOf("বাংলা") }
    var selectedCategory by remember {
        mutableStateOf<LearningCategory?>(null)
    }
    var stars by remember { mutableIntStateOf(0) }
    val learned = remember { mutableStateListOf<String>() }

    val background = Color(0xFFF8F5FF)
    val purple = Color(0xFF7554D9)

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = purple,
            background = background,
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = background,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Wajiha & Washifa",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                color = purple
                            )
                            Text(
                                "Little Learners 🌈",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    },
                    actions = {
                        Text(
                            "⭐ $stars ",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = background
                    )
                )
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                if (selectedCategory == null) {

                    HomeScreen(
                        child = child,
                        language = language,
                        stars = stars,
                        onChildChange = { child = it },
                        onLanguageChange = { language = it },
                        onCategoryClick = { selectedCategory = it }
                    )

                } else {

                    val category = selectedCategory!!

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { selectedCategory = null }
                        ) {
                            Text("← Home", fontSize = 17.sp)
                        }

                        Spacer(Modifier.width(8.dp))

                        Text(
                            if (language == "বাংলা") category.bn
                            else category.en,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        if (language == "বাংলা")
                            "শিখতে যেকোনো কার্ডে চাপ দাও!"
                        else
                            "Tap any card to learn!",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        category.items.forEach { item ->

                            val itemKey = category.id + item.en
                            val isLearned = itemKey in learned

                            Card(
                                onClick = {
                                    val speech = if (language == "বাংলা") {
                                        item.bn
                                    } else {
                                        item.en
                                    }

                                    onSpeak(speech, language)

                                    if (!isLearned) {
                                        learned.add(itemKey)
                                        stars++
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = category.color
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.emoji,
                                        fontSize = 38.sp
                                    )

                                    Spacer(Modifier.width(18.dp))

                                    Text(
                                        if (language == "বাংলা")
                                            item.bn else item.en,
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Text(
                                        if (isLearned) "⭐" else "🔊",
                                        fontSize = 24.sp
                                    )
                                }
                            }
                        }

                        if (category.items.all {
                                category.id + it.en in learned
                            }
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFE7A8)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "🏆 ${if (language == "বাংলা") "দারুণ! সব শিখে ফেলেছ!" else "Amazing! You learned everything!"}",
                                    modifier = Modifier.padding(18.dp),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    child: String,
    language: String,
    stars: Int,
    onChildChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onCategoryClick: (LearningCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        Spacer(Modifier.height(10.dp))

        Text(
            if (language == "বাংলা") "কে শিখবে আজ? 💖"
            else "Who is learning today? 💖",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileCard(
                name = "Wajiha",
                emoji = "👧🏻",
                selected = child == "Wajiha",
                modifier = Modifier.weight(1f)
            ) {
                onChildChange("Wajiha")
            }

            ProfileCard(
                name = "Washifa",
                emoji = "👧🏼",
                selected = child == "Washifa",
                modifier = Modifier.weight(1f)
            ) {
                onChildChange("Washifa")
            }
        }

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE9DFFF)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    if (language == "বাংলা")
                        "হ্যালো, $child! 🌈"
                    else
                        "Hello, $child! 🌈",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF5634A8)
                )

                Text(
                    if (language == "বাংলা")
                        "চলো আজ নতুন কিছু শিখি!"
                    else
                        "Let's learn something new today!",
                    fontSize = 16.sp,
                    color = Color(0xFF5634A8)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "⭐ $stars  " +
                        if (language == "বাংলা")
                            "টি Star অর্জন"
                        else
                            "Stars earned",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            if (language == "বাংলা") "শেখার ভাষা 🌍"
            else "Learning Language 🌍",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LanguageButton(
                text = "বাংলা 🇧🇩",
                selected = language == "বাংলা"
            ) {
                onLanguageChange("বাংলা")
            }

            LanguageButton(
                text = "English 🇬🇧",
                selected = language == "English"
            ) {
                onLanguageChange("English")
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            if (language == "বাংলা") "আজ কী শিখবে? 📚"
            else "What will you learn today? 📚",
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(490.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false
        ) {
            items(categories) { category ->

                Card(
                    onClick = { onCategoryClick(category) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = category.color
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            category.emoji,
                            fontSize = 38.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            if (language == "বাংলা")
                                category.bn else category.en,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF302747)
                        )

                        Text(
                            if (language == "বাংলা")
                                "শুরু করো →"
                            else
                                "Let's Go →",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "Made with ❤️ for little learners",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ProfileCard(
    name: String,
    emoji: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(105.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                Color(0xFFDCCBFF) else Color.White
        ),
        border = if (selected)
            androidx.compose.foundation.BorderStroke(
                2.dp,
                Color(0xFF8055D8)
            ) else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 35.sp)
            Text(
                name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            if (selected) {
                Text("✓ Selected", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun LanguageButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected)
                Color(0xFF7554D9) else Color.White,
            contentColor = if (selected)
                Color.White else Color(0xFF7554D9)
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}
