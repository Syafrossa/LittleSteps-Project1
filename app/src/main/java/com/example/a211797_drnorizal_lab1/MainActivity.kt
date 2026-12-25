package com.example.a211797_drnorizal_lab1

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// Lab 3: Material Design
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.foundation.BorderStroke

// Lab 4: Navigation
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState

// Lab 4: ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// LittleSteps custom theme
import com.example.a211797_drnorizal_lab1.ui.theme.LittleStepsTheme
private val Blue = Color(0xFF304D91)
private val Purple = Color(0xFF6746B3)
private val White = Color.White
private val Sky = Color(0xFF58B7E8)
private val Yellow = Color(0xFFF2C04A)
private val Lilac = Color(0xFF9975DB)
private val Coral = Color(0xFFEA8987)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        setContent {
            LittleStepsTheme {
                LittleStepsApp()
            }
        }
    }
}

private data class Module(val title: String, val caption: String, val art: Int, val color: Color)
private val modules = listOf(
    Module("Alphabet", "Discover letters", R.drawable.ls_alphabet, Sky),
    Module("Numbers", "Let's count!", R.drawable.ls_numbers, Yellow),
    Module("Word Builder", "Build your words", R.drawable.ls_words, Lilac),
    Module("Shapes & Colors", "Explore and match", R.drawable.ls_shapes, Coral)
)
private val storyTitles = listOf("The Little Star", "Milo the Cat", "Rainbow Day")
private val storyPages = listOf(
    listOf("Once there was a tiny star named Lumi. Every night, Lumi lit up the sky.", "One evening, Lumi saw a child learning to count. 'One, two, three!' the child said. Lumi sparkled with joy.", "'Every little step matters,' said Lumi. And the child smiled."),
    listOf("Milo was a curious cat. He loved to look at colorful books.", "Today Milo learned three letters: C, A and T. Together they made CAT!", "Milo purred proudly and went to find another word."),
    listOf("Mia looked outside after the rain. A beautiful rainbow appeared!", "She spotted red, orange, yellow, green and blue in the sky.", "'Colors are everywhere!' Mia said, and ran to paint a rainbow.")
)

@Composable
fun LittleStepsApp(
    appViewModel: LittleStepsViewModel = viewModel()
) {
    val navController = rememberNavController()
    val profile = appViewModel.childProfile
    val context = LocalContext.current

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "welcome"

    val showMainLayout =
        currentRoute != "welcome" && currentRoute != "onboarding"

    val selectedTab = when (currentRoute) {
        "videos" -> "Videos"
        "stories" -> "Story Time"
        else -> "Play"
    }

    // Navigate between the three main footer tabs
    fun openMainTab(route: String) {
        navController.navigate(route) {
            popUpTo("home") {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Blue, Color(0xFF253B79))
                )
            )
            .safeDrawingPadding()
    ) {
        // Background decorations from Full Animation
        Box(
            Modifier
                .size(110.dp)
                .offset(x = (-35).dp, y = 110.dp)
                .background(
                    White.copy(alpha = 0.045f),
                    CircleShape
                )
        )

        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(150.dp)
                .offset(x = 45.dp, y = (-55).dp)
                .background(
                    Color(0xFF75D9CA).copy(alpha = 0.10f),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            if (showMainLayout) {
                Header(
                    onHome = { openMainTab("home") },
                    onProfile = {
                        navController.navigate("profile") {
                            launchSingleTop = true
                        }
                    }
                )
            }

            NavHost(
                navController = navController,
                startDestination = "welcome",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                // Screen 1: Welcome
                composable("welcome") {
                    WelcomeScreen(
                        onStart = {
                            navController.navigate("onboarding")
                        }
                    )
                }

                // Screen 2: Name Entry
                composable("onboarding") {
                    OnboardingScreen(
                        onStart = { name ->
                            appViewModel.saveName(name)

                            navController.navigate("home") {
                                popUpTo("welcome") {
                                    inclusive = true
                                }
                            }
                        },
                        onGuest = {
                            appViewModel.continueAsGuest()

                            navController.navigate("home") {
                                popUpTo("welcome") {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                // Screen 3: Home / Play
                composable("home") {
                    PlayScreen(
                        childName = if (profile.isGuest) {
                            "Little Explorer"
                        } else {
                            profile.name
                        },
                        onModule = { module ->
                            appViewModel.selectModule(module)

                            navController.navigate(
                                "lesson/${Uri.encode(module)}"
                            )
                        }
                    )
                }

                // Screen 4: Learning Lessons
                composable("lesson/{module}") { entry ->
                    val title = entry.arguments
                        ?.getString("module")
                        ?: "Alphabet"

                    var lessonStep by rememberSaveable(title) {
                        mutableIntStateOf(0)
                    }

                    LessonScreen(
                        title = title,
                        step = lessonStep,
                        onNext = { lessonStep++ },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Screen 5: Videos
                composable("videos") {
                    VideosScreen(
                        onVideo = { query ->
                            val url =
                                "https://www.youtube.com/results?search_query=" +
                                        Uri.encode(query)

                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(url)
                                    )
                                )
                            } catch (_: ActivityNotFoundException) {
                                // No supported browser installed
                            }
                        }
                    )
                }

                // Screen 6: Story Time
                composable("stories") {
                    StoryScreen()
                }

                // Screen 7: Edit Profile
                composable("profile") {
                    ProfileScreen(
                        profile = profile,
                        onSave = { name ->
                            appViewModel.saveName(name)
                            navController.popBackStack()
                        },
                        onGuest = {
                            appViewModel.continueAsGuest()
                            navController.popBackStack()
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            if (showMainLayout) {
                FooterBar(
                    selected = selectedTab,
                    onSelect = { tab ->
                        val route = when (tab) {
                            "Videos" -> "videos"
                            "Story Time" -> "stories"
                            else -> "home"
                        }
                        openMainTab(route)
                    }
                )
            }
        }
    }
}

@Composable
private fun WelcomeScreen(onStart: () -> Unit) {
    Row(Modifier.fillMaxSize().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center) {
        Image(painterResource(R.drawable.ls_star), null, Modifier.size(130.dp))
        Spacer(Modifier.width(18.dp))
        Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Welcome to LittleSteps!", fontSize = 27.sp, color = White, fontWeight = FontWeight.ExtraBold)
            Text("Learn • Play • Grow", color = Color(0xFFE1EEFF), fontSize = 15.sp)
            Box(Modifier.clip(RoundedCornerShape(20.dp)).background(Yellow)
                .clickable(onClick = onStart).padding(horizontal = 26.dp, vertical = 10.dp)) {
                Text("Let's Start  ▶", color = Color(0xFF45365D), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OnboardingScreen(
    onStart: (String) -> Unit,
    onGuest: () -> Unit
) {
    var childName by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painterResource(R.drawable.ls_star),
            contentDescription = "LittleSteps mascot",
            modifier = Modifier.size(85.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "What's your name?",
            style = MaterialTheme.typography.headlineSmall,
            color = White
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = childName,
            onValueChange = { childName = it },
            label = {
                Text("Enter your name")
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.widthIn(max = 340.dp),
            colors = androidx.compose.material3
                .OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White,
                    unfocusedContainerColor = White,
                    focusedTextColor = Blue,
                    unfocusedTextColor = Blue,
                    focusedBorderColor = Lilac,
                    unfocusedBorderColor = Lilac
                )
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                onStart(childName.trim())
            },
            enabled = childName.isNotBlank()
        ) {
            Text("Start Learning!")
        }

        TextButton(onClick = onGuest) {
            Text(
                "Skip for now →",
                color = White
            )
        }
    }
}

@Composable
private fun ProfileScreen(
    profile: ChildProfile,
    onSave: (String) -> Unit,
    onGuest: () -> Unit,
    onBack: () -> Unit
) {
    var editedName by rememberSaveable(profile.name) {
        mutableStateOf(profile.name)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Edit Your Profile",
            style = MaterialTheme.typography.headlineSmall,
            color = White
        )

        Spacer(Modifier.height(12.dp))

        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.widthIn(max = 360.dp)
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = if (profile.isGuest) {
                        "Currently using Guest Mode"
                    } else {
                        "Hello, ${profile.name}!"
                    },
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = editedName,
                    onValueChange = {
                        editedName = it
                    },
                    label = {
                        Text("Child's Name")
                    },
                    singleLine = true
                )

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        onSave(editedName.trim())
                    },
                    enabled = editedName.isNotBlank()
                ) {
                    Text("Save Changes")
                }

                TextButton(onClick = onGuest) {
                    Text("Continue as Guest")
                }

                TextButton(onClick = onBack) {
                    Text("← Back")
                }

                if (profile.selectedModule.isNotEmpty()) {

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Last selected module:",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = profile.selectedModule,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}



@Composable
private fun Header(
    onHome: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(41.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Row(
            Modifier.clickable(onClick = onHome),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painterResource(R.drawable.ls_star),
                contentDescription = "LittleSteps Home",
                modifier = Modifier.size(36.dp)
            )

            Column(Modifier.padding(start = 7.dp)) {
                Text(
                    "LittleSteps",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = White
                )

                Text(
                    "Learn • Play • Grow",
                    fontSize = 9.sp,
                    color = Color(0xFFE4EEFF)
                )
            }
        }

        // NEW: Edit Profile button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFF5371AF))
                .clickable(onClick = onProfile),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "👤",
                fontSize = 19.sp
            )
        }
    }
}


@Composable
private fun PlayScreen(
    childName: String,
    onModule: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        // Personalized greeting from ViewModel
        Text(
            text = "Hello, $childName! Let's learn together! 🌟",
            style = MaterialTheme.typography.titleMedium,
            color = White
        )

        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {

            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ModuleCard(
                    modules[0],
                    Modifier.weight(1f).fillMaxHeight(),
                    onModule
                )

                ModuleCard(
                    modules[1],
                    Modifier.weight(1f).fillMaxHeight(),
                    onModule
                )
            }

            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ModuleCard(
                    modules[2],
                    Modifier.weight(1f).fillMaxHeight(),
                    onModule
                )

                ModuleCard(
                    modules[3],
                    Modifier.weight(1f).fillMaxHeight(),
                    onModule
                )
            }
        }
    }
}


@Composable
private fun ModuleCard(
    item: Module,
    modifier: Modifier,
    onClick: (String) -> Unit
) {
    Card(
        onClick = { onClick(item.title) },
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = item.color
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        border = BorderStroke(
            1.dp,
            White.copy(alpha = 0.22f)
        )
    ) {

        Box(
            Modifier
                .fillMaxSize()
                .padding(5.dp),
            contentAlignment = Alignment.Center
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Image(
                    painterResource(item.art),
                    contentDescription = item.title,
                    modifier = Modifier.size(66.dp)
                )

                Spacer(Modifier.width(5.dp))

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = item.title,
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        color = White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = item.caption,
                        style =
                            MaterialTheme.typography.bodySmall,
                        fontSize = 9.sp,
                        color = White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FooterBar(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().height(49.dp)
        .clip(RoundedCornerShape(18.dp)).background(Purple).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FooterButton("Play", R.drawable.ls_star, selected == "Play", Modifier.weight(1f), onSelect)
        FooterButton("Videos", R.drawable.ls_video, selected == "Videos", Modifier.weight(1f), onSelect)
        FooterButton("Story Time", R.drawable.ls_book, selected == "Story Time", Modifier.weight(1f), onSelect)
    }
}

@Composable
private fun FooterButton(title: String, art: Int, selected: Boolean,
                         modifier: Modifier, onSelect: (String) -> Unit) {
    val color by animateColorAsState(
        if (selected) Color(0xFF8C66D1) else Color.Transparent,
        label = "footer highlight"
    )
    Row(modifier.fillMaxHeight().clip(RoundedCornerShape(13.dp)).background(color)
        .clickable { onSelect(title) }.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Image(painterResource(art), title, Modifier.size(28.dp))
        Spacer(Modifier.width(5.dp))
        Text(title, color = White, fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun LessonScreen(title: String, step: Int, onNext: () -> Unit, onBack: () -> Unit) {

    val info = when (title) {

        // =====================================
        // 1. ALPHABET (A-Z)
        // =====================================
        "Alphabet" -> listOf(
            "A is for Apple 🍎",
            "B is for Ball ⚽",
            "C is for Cat 🐱",
            "D is for Dog 🐶",
            "E is for Elephant 🐘",
            "F is for Fish 🐟",
            "G is for Giraffe 🦒",
            "H is for House 🏠",
            "I is for Ice Cream 🍦",
            "J is for Jellyfish 🪼",
            "K is for Kangaroo 🦘",
            "L is for Lion 🦁",
            "M is for Monkey 🐵",
            "N is for Nest 🪺",
            "O is for Orange 🍊",
            "P is for Penguin 🐧",
            "Q is for Queen 👑",
            "R is for Rabbit 🐰",
            "S is for Sun ☀️",
            "T is for Turtle 🐢",
            "U is for Umbrella ☂️",
            "V is for Violin 🎻",
            "W is for Whale 🐳",
            "X is for Xylophone 🎵",
            "Y is for Yak 🦬",
            "Z is for Zebra 🦓"
        )

        // =====================================
        // 2. NUMBERS (1-10)
        // =====================================
        "Numbers" -> listOf(
            "1 — One star ⭐",
            "2 — Two apples 🍎🍎",
            "3 — Three balloons 🎈🎈🎈",
            "4 — Four butterflies 🦋",
            "5 — Five little ducks 🦆",
            "6 — Six colourful flowers 🌸",
            "7 — Seven rainbow colours 🌈",
            "8 — Eight little bees 🐝",
            "9 — Nine toy cars 🚗",
            "10 — Ten happy stars ⭐"
        )

        // =====================================
        // 3. WORD BUILDER (20 WORDS)
        // =====================================
        "Word Builder" -> listOf(
            "C + A + T = CAT 🐱",
            "D + O + G = DOG 🐶",
            "S + U + N = SUN ☀️",
            "H + A + T = HAT 🎩",
            "P + E + N = PEN ✏️",
            "C + U + P = CUP ☕",
            "B + U + S = BUS 🚌",
            "P + I + G = PIG 🐷",
            "B + E + D = BED 🛏️",
            "F + O + X = FOX 🦊",
            "B + A + T = BAT 🦇",
            "M + A + P = MAP 🗺️",
            "J + A + M = JAM 🍓",
            "L + E + G = LEG 🦵",
            "T + O + P = TOP 🧸",
            "B + U + G = BUG 🐞",
            "F + A + N = FAN 🪭",
            "V + A + N = VAN 🚐",
            "H + E + N = HEN 🐔",
            "B + O + X = BOX 📦"
        )

        // =====================================
        // 4. SHAPES & COLORS
        // =====================================
        else -> listOf(
            "Circle ●",
            "Triangle ▲",
            "Square ■",
            "Rectangle ▰",
            "Star ⭐",
            "Heart ❤️",
            "Oval ⬭",
            "Diamond ◆",
            "Pentagon ⬠",
            "Hexagon ⬡",
            "Red ❤️",
            "Blue 💙",
            "Yellow 💛",
            "Green 💚",
            "Purple 💜"
        )
    }

    val module = modules.first { it.title == title }
    Row(Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))
        .background(module.color.copy(alpha = .92f)).padding(12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(module.art), title, Modifier.size(105.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(info[step % info.size], color = White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionChip("‹ Back", onBack)
                ActionChip("Next →", onNext)
            }
        }
    }
}


@Composable
private fun VideosScreen(onVideo: (String) -> Unit) {

    val subjects = listOf(
        Triple("ABC Songs", "alphabet song for preschool kids", R.drawable.ls_alphabet),
        Triple("Counting Songs", "counting numbers 1 to 20 for kids", R.drawable.ls_numbers),
        Triple("Spelling Fun", "phonics spelling words for preschool", R.drawable.ls_words),
        Triple("Shapes & Colors", "shapes and colors for toddlers", R.drawable.ls_shapes)
    )

    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            "Watch & Learn",
            color = White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            subjects.chunked(2).forEach { pair ->

                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    pair.forEach { (title, query, art) ->

                        Row(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF7759BB))
                                .clickable { onVideo(query) }
                                .padding(12.dp),

                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {

                            Image(
                                painterResource(art),
                                contentDescription = title,
                                modifier = Modifier.size(65.dp)
                            )

                            Spacer(Modifier.width(10.dp))

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    title,
                                    color = White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    "▶ Watch videos",
                                    color = Color(0xFFFFE9B5),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryScreen() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var storyPage by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("Story Time — Let's read together!", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(.85f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                storyTitles.forEachIndexed { index, title ->
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (selected == index) Yellow else Color(0xFF7859BB))
                        .clickable { selected = index; storyPage = 0 }.padding(9.dp)) {
                        Text(title, color = if (selected == index) Color(0xFF3C3159) else White,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(Modifier.weight(1.8f).fillMaxHeight()
                .clip(RoundedCornerShape(15.dp)).background(Color(0xFFFFF5DA)).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween) {
                Text(storyTitles[selected], fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    color = Color(0xFF544288))
                Text(storyPages[selected][storyPage], color = Color(0xFF3B405B),
                    fontSize = 14.sp, lineHeight = 19.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).wrapContentHeight())
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionChip("‹", { if (storyPage > 0) storyPage-- })
                    Text("${storyPage + 1} / ${storyPages[selected].size}",
                        color = Color(0xFF544288), fontSize = 11.sp)
                    ActionChip("›", { if (storyPage < storyPages[selected].lastIndex) storyPage++ })
                }
            }
        }
    }
}

@Composable
private fun ActionChip(label: String, onClick: () -> Unit) {
    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Purple)
        .clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center) {
        Text(label, color = White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Preview(name = "Landscape Phone", showBackground = true, widthDp = 800, heightDp = 360)
@Composable private fun PreviewPhone() { LittleStepsApp() }

@Preview(name = "Landscape Tablet", showBackground = true, widthDp = 1024, heightDp = 600)
@Composable private fun PreviewTablet() { LittleStepsApp() }
