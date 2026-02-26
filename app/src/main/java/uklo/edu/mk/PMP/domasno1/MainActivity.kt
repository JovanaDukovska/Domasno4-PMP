package uklo.edu.mk.PMP.domasno1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Delete
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer

import uklo.edu.mk.PMP.domasno1.ui.theme.Domasno1Theme

// DATA CLASS
data class AddedWord(
    val word: String
)

data class TranslatedWord(
    val word: String,
    val translation: String
)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Domasno1Theme {
                Domasno1App()
            }
        }
    }
}

@Composable
fun Domasno1App() {

    var text by remember { mutableStateOf("") }

    // Listi

    var addItems by remember {
        mutableStateOf(
            listOf(
                AddedWord("AndroidFP"),
                AddedWord("Google"),
                AddedWord("iPhoneFP")
            )
        )
    }
    var translateItems by remember { mutableStateOf(listOf<TranslatedWord>()) }

    var dictionary by remember { mutableStateOf(mapOf<String, String>()) }

    // Recnik
    LaunchedEffect(Unit) {
        val lines = listOf(
            "Sample" to "Пример",
            "Morning" to "Утро",
            "Hello" to "Здраво",
            "Trousers" to "Пантолони",
            "Father" to "Татко",
            "Desk" to "Маса",
            "Chair" to "Столица",
            "Здраво" to "Hello",
            "Куче" to "Dog",
            "Мачка" to "Cat",
            "Книга" to "Book",
            "Училиште" to "School",
            "Вода" to "Water"
        )

        dictionary = lines.toMap()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Скролирачки дел
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp) // простор за BottomNavigation
                .background(Color(0xFFEDEDED))
                .padding(16.dp)
        ) {

            // Input za zborovi
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Enter word") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFF4B52A),
                    unfocusedBorderColor = Color(0xFFF4B52A),
                    cursorColor = Color(0xFFF4B52A),
                    focusedLabelColor = Color(0xFFF4B52A)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ADD button
            var pressed by remember { mutableStateOf(false) }

            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.95f else 1f,
                animationSpec = tween(120),
                label = ""
            )

            Button(
                onClick = {
                    pressed = true

                    if (text.isNotBlank()) {
                        addItems = addItems + AddedWord(text)
                        text = ""
                    }

                    pressed = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF4B52A),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("Add")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // TRANSLATE button
            var pressedTranslate by remember { mutableStateOf(false) }

            val scaleTranslate by animateFloatAsState(
                targetValue = if (pressedTranslate) 0.95f else 1f,
                animationSpec = tween(120),
                label = ""
            )

            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        val mkToEn = dictionary[text]
                        val enToMk = dictionary.entries.find { it.value == text }?.key

                        val translation = when {
                            mkToEn != null -> mkToEn
                            enToMk != null -> enToMk
                            else -> "Зборот не постои"
                        }

                        // Додај само зборот во листата, преводот се чува
                        translateItems =
                            translateItems + TranslatedWord(word = text, translation = translation)
                        text = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF4B52A),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("Translate")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFFEABD5C))
                    .padding(8.dp)
            ) {

                Text(
                    text = "Tagged Searches",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // ADD list
                Text("Added Words")
                LazyColumn {
                    items(addItems) { item ->
                        AddItemView(item)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // TRANSLATE list
                Text("Translated Words")
                LazyColumn {
                    items(translateItems) { item ->
                        TranslateItemView(item)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Clear all button
                var pressedClear by remember { mutableStateOf(false) }

                val scaleClear by animateFloatAsState(
                    targetValue = if (pressedClear) 0.95f else 1f,
                    animationSpec = tween(120),
                    label = ""
                )

                ExtendedFloatingActionButton(
                    onClick = {
                        pressedClear = true

                        addItems = emptyList()
                        translateItems = emptyList()

                        pressedClear = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .graphicsLayer {
                            scaleX = scaleClear
                            scaleY = scaleClear
                        },
                    icon = {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    },
                    text = {
                        Text("Clear All")
                    },
                    containerColor = Color(0xFF070707), // боја позадина
                    contentColor = Color(0xFFFDFDFD),   // боја текст/икона
                    shape = RoundedCornerShape(28.dp)   // заобленост
                )
            }

        }
                // button home
                var selectedItem by remember { mutableStateOf(0) }
                val navItems = listOf("Home")

                NavigationBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    containerColor = Color(0xFFF4B52A),
                    tonalElevation = 8.dp
                ) {
                    navItems.forEachIndexed { index, item ->

                        var pressedHome by remember { mutableStateOf(false) }

                        val scaleHome by animateFloatAsState(
                            targetValue = if (pressedHome) 0.9f else 1f,
                            animationSpec = tween(120),
                            label = ""
                        )

                        NavigationBarItem(
                            selected = selectedItem == index,
                            onClick = {
                                pressedHome = true
                                selectedItem = index
                                pressedHome = false
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Home",
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = scaleHome
                                        scaleY = scaleHome
                                    }
                                )
                            },
                            label = { Text(item) }
                        )
                    }

                }
            }

    }




    // ADD View
    @Composable
    fun AddItemView(item: AddedWord) {
        var expanded by remember { mutableStateOf(false) }

        ElevatedCard(

            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = Color(0xFFF1F1F1)
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = item.word,
                    color = Color(0xFF032FFF)
                )

                if (expanded) {
                    Text("Ова е додаден збор со Add")
                }

                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Show less" else "Show more")
                }
            }
        }
    }

    // TRANSLATE View
    @Composable
    fun TranslateItemView(item: TranslatedWord) {
        var expanded by remember { mutableStateOf(false) }

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = Color(0xFFF1F1F1)
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.word,  // Прикажи само зборот
                        color = Color(0xFF032FFF)
                    )

                    IconButton(onClick = { expanded = !expanded }) {  // toggle
                        Icon(
                            imageVector = if (expanded)
                                Icons.Default.KeyboardArrowUp
                            else
                                Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }
                }

                if (expanded) {
                    Text(
                        text = if (item.translation == "Зборот не постои") {
                            "Овој збор не постои"
                        } else {
                            "Преводот на овој збор е: ${item.translation}"
                        },
                        color = Color(0xFF050505)
                    )
                }
            }
        }
    }

