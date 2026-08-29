package com.example.likhipedia

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow

import androidx.compose.ui.geometry.CornerRadius

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.res.painterResource


import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.likhipedia.security.LockScreen
import com.example.likhipedia.security.SecurityManager
import com.example.likhipedia.security.SecuritySetupScreen

import com.example.likhipedia.ui.theme.LikhipediaTheme
import com.example.likhipedia.security.RecoveryScreen
import com.example.likhipedia.data.DiaryEntry
import com.example.likhipedia.data.DiaryRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.likhipedia.data.BucketListRepository
import com.example.likhipedia.data.MeProfile
import com.example.likhipedia.data.MeRepository
import androidx.activity.compose.BackHandler

/* ===============================================
=============
   FONT
   ============================================================ */



/* ============================================================
   COLORS
   ============================================================ */

val DarkPurple = Color(0xFF40345F)
val SoftPurple = Color(0xFF81739D)

val PastelPink = Color(0xFFF3AFCB)
val SoftPink = Color(0xFFFFE5F0)

val Lavender = Color(0xFFE7DCF1)
val WhitePink = Color(0xFFFFF8FC)

val NightPurple = Color(0xFF302B52)
val NightCard = Color(0xFF403A5C)
val NightBorder = Color(0xFF9A8EB8)
val NightText = Color(0xFFF7EFFA)
val NightSecondary = Color(0xFFD0C8E2)

/* ============================================================
   MAIN ACTIVITY
   ============================================================ */

class MainActivity : ComponentActivity() {

    private var requestLock: (() -> Unit)? = null
    private var photoPickerOpening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            LikhipediaTheme {
                LikhipediaApp(
                    onRegisterLock = { lockAction ->
                        requestLock = lockAction
                    },
                    onRegisterPhotoPicker = {
                        photoPickerOpening = true
                    }
                )
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()

        // Opening the Android photo picker is NOT leaving Likhipedia.
        // Do not lock the diary when the user returns from selecting a photo.
        if (photoPickerOpening) {
            photoPickerOpening = false
            return
        }

        requestLock?.invoke()
    }
}

/* ============================================================
   APP NAVIGATION
   ============================================================ */

@Composable
fun LikhipediaApp(
    onRegisterLock: (((() -> Unit)) -> Unit),
    onRegisterPhotoPicker: () -> Unit
) {

    val context = LocalContext.current

    // ========================================================
    // REPOSITORIES
    // ========================================================

    val securityManager = remember {
        SecurityManager(context)
    }

    val diaryRepository = remember {
        DiaryRepository(context)
    }

    val bucketListRepository = remember {
        BucketListRepository(context)
    }

    val meRepository = remember {
        MeRepository(context)
    }

    // ========================================================
    // SECURITY
    // ========================================================

    var securityReady by remember {
        mutableStateOf(
            securityManager.isSecuritySetup()
        )
    }

    var unlocked by remember {
        mutableStateOf(false)
    }

    var lockRequested by remember {
        mutableStateOf(false)
    }

    var showRecovery by remember {
        mutableStateOf(false)
    }

    // ========================================================
    // USER NAME
    // ========================================================

    var userName by remember {
        mutableStateOf(
            securityManager
                .getUserName()
                .ifBlank { "there" }
        )
    }

    // ========================================================
    // REGISTER APP LOCK
    // ========================================================

    LaunchedEffect(Unit) {

        onRegisterLock {

            lockRequested = true
        }
    }

    LaunchedEffect(lockRequested) {

        if (lockRequested && securityReady) {

            unlocked = false

            showRecovery = false

            lockRequested = false
        }
    }

    // ========================================================
    // FIRST LAUNCH
    // ========================================================

    if (!securityReady) {

        SecuritySetupScreen(

            securityManager = securityManager,

            onSetupComplete = {

                userName =
                    securityManager
                        .getUserName()
                        .ifBlank { "there" }

                securityReady = true

                unlocked = true
            }
        )

        return
    }

    // ========================================================
    // FORGOT PASSCODE
    // ========================================================

    if (showRecovery) {

        RecoveryScreen(

            securityManager = securityManager,

            onRecoveryComplete = {

                showRecovery = false

                unlocked = true
            },

            onBack = {

                showRecovery = false
            }
        )

        return
    }

    // ========================================================
    // LOCK SCREEN
    // ========================================================

    if (!unlocked) {

        LockScreen(

            securityManager = securityManager,

            onUnlocked = {

                userName =
                    securityManager
                        .getUserName()
                        .ifBlank { "there" }

                unlocked = true
            },

            onForgotPasscode = {

                showRecovery = true
            }
        )

        return
    }

    // ========================================================
    // CURRENT SCREEN
    // ========================================================

    var currentScreen by remember {
        mutableStateOf("home")
    }

    // ========================================================
    // MORNING / NIGHT
    // ========================================================

    var isNight by remember {
        mutableStateOf(false)
    }

    // ========================================================
    // DIARY DATA
    // ========================================================

    var savedEntries by remember {
        mutableStateOf(
            diaryRepository.getEntries()
        )
    }

    var savedTitle by remember {

        mutableStateOf(
            savedEntries.firstOrNull()?.title
                ?: "Things I was thinking about..."
        )
    }

    var savedText by remember {

        mutableStateOf(
            savedEntries.firstOrNull()?.content
                ?: "Sometimes, the smallest things take up the most room..."
        )
    }

    // ========================================================
    // BUCKET LIST DATA
    // ========================================================

    var bucketItems by remember {

        mutableStateOf(
            bucketListRepository.getItems()
        )
    }

    // ========================================================
    // ME PROFILE
    // ========================================================

    var meProfile by remember {

        mutableStateOf(
            meRepository.getProfile()
        )
    }

    // ========================================================
    // ANDROID BACK BUTTON
    // ========================================================

    BackHandler(enabled = true) {

        if (currentScreen != "home") {

            // Any secondary page -> Home
            currentScreen = "home"

        } else {

            // Already on Home -> exit
            (context as? android.app.Activity)?.finish()
        }
    }

    // ========================================================
    // NAVIGATION
    // ========================================================

    when (currentScreen) {

        // ====================================================
        // HOME
        // ====================================================

        "home" -> {

            LikhipediaHome(

                isNight = isNight,

                onModeChanged = {

                    isNight = it
                },

                onNewEntry = {

                    currentScreen = "new_entry"
                },

                onEntries = {

                    savedEntries =
                        diaryRepository.getEntries()

                    currentScreen = "entries"
                },

                onExplore = {
                    currentScreen = "explore"
                },

                onMe = {
                    currentScreen = "me"
                },

                savedTitle = savedTitle,

                savedText = savedText,

                userName = userName
            )
        }

        // ====================================================
        // NEW DIARY ENTRY
        // ====================================================

        "new_entry" -> {

            NewEntryScreen(

                isNight = isNight,

                onBack = {

                    currentScreen = "home"
                },

                onSave = { title, text ->

                    val currentDate =
                        SimpleDateFormat(
                            "MMMM dd, yyyy",
                            Locale.getDefault()
                        ).format(Date())

                    val newEntry = DiaryEntry(

                        date = currentDate,

                        title = title,

                        content = text,

                        isFavorite = false,

                        isNight = isNight
                    )

                    diaryRepository.addEntry(
                        newEntry
                    )

                    savedEntries =
                        diaryRepository.getEntries()

                    savedTitle = title

                    savedText = text

                    currentScreen = "home"
                }
            )
        }

        // ====================================================
        // ALL DIARY ENTRIES
        // ====================================================

        "entries" -> {

            DiaryEntriesScreen(

                entries = savedEntries,

                isNight = isNight,

                onBack = {

                    currentScreen = "home"
                },

                onEntryClick = { entry ->

                    savedTitle =
                        entry.title

                    savedText =
                        entry.content

                    currentScreen = "home"
                }
            )
        }

        // ====================================================
        // EXPLORE / BUCKET LIST
        // ====================================================

        "explore" -> {

            ExploreScreen(

                items = bucketItems,

                isNight = isNight,

                repository = bucketListRepository,

                onBack = {

                    currentScreen = "home"
                },

                onChanged = {

                    bucketItems =
                        bucketListRepository.getItems()
                }
            )
        }

        // ====================================================
        // ME
        // ====================================================

        "me" -> {

            MeScreen(

                profile = meProfile,

                isNight = isNight,

                repository = meRepository,

                onPhotoPickerOpening = onRegisterPhotoPicker,

                onBack = {

                    currentScreen = "home"
                },

                onSaved = {

                    meProfile =
                        meRepository.getProfile()

                    currentScreen = "home"
                }
            )
        }
    }
}
/* ============================================================
   HOME SCREEN
   ============================================================ */

@Composable
fun LikhipediaHome(
    isNight: Boolean,
    onModeChanged: (Boolean) -> Unit,
    onNewEntry: () -> Unit,
    onEntries: () -> Unit,
    onExplore: () -> Unit,
    onMe: () -> Unit,
    savedTitle: String,
    savedText: String,
    userName: String
) {

    val background = if (isNight) {
        R.drawable.night_background
    } else {
        R.drawable.morning_background
    }

    val mainText = if (isNight) {
        NightText
    } else {
        DarkPurple
    }

    val secondaryText = if (isNight) {
        NightSecondary
    } else {
        SoftPurple
    }

    /*
     * HOME
     */

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.White.copy(
                        alpha = if (isNight) 0.10f else 0.18f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
        ) {

            Spacer(
                modifier = Modifier.height(34.dp)
            )

            /*
             * HEADER
             */

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                DiaryText(
                    text = "LIKHiPEDIA",
                    size = 32,
                    color = mainText
                )

                ModeSwitch(
                    isNight = isNight,
                    onModeChanged = onModeChanged
                )
            }

            Spacer(
                modifier = Modifier.height(22.dp)
            )

            /*
             * GREETING
             */

            DiaryText(
                text = if (isNight) {
                    "Good night, $userName ♡"
                } else {
                    "Good morning, $userName ♡"
                },
                size = 24,
                color = mainText
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            DiaryText(
                text = if (isNight) {
                    "What happened today?"
                } else {
                    "What's on your mind?"
                },
                size = 18,
                color = secondaryText
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            /*
             * NEW ENTRY
             */

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clickable {
                        onNewEntry()
                    },
                backgroundColor = if (isNight) {
                    NightCard.copy(alpha = 0.90f)
                } else {
                    SoftPink.copy(alpha = 0.94f)
                },
                borderColor = if (isNight) {
                    NightBorder
                } else {
                    PastelPink
                }
            ) {

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    DiaryText(
                        text = "✎",
                        size = 25,
                        color = mainText
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    DiaryText(
                        text = "+ New Entry",
                        size = 20,
                        color = mainText
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            /*
             * RECENT
             */

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                DiaryText(
                    text = "RECENT",
                    size = 17,
                    color = mainText
                )

                Spacer(
                    modifier = Modifier.width(7.dp)
                )

                DiaryText(
                    text = "♡",
                    size = 20,
                    color = PastelPink
                )
            }

            Spacer(
                modifier = Modifier.height(9.dp)
            )

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp),
                backgroundColor = if (isNight) {
                    NightCard.copy(alpha = 0.92f)
                } else {
                    Color(0xFFFFF1F8).copy(
                        alpha = 0.93f
                    )
                },
                borderColor = if (isNight) {
                    NightBorder
                } else {
                    PastelPink
                }
            ) {

                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 13.dp
                    )
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Column {

                            DiaryText(
                                text = "RECENT ENTRY",
                                size = 12,
                                color = PastelPink
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )

                            DiaryText(
                                text = savedTitle,
                                size = 17,
                                color = mainText
                            )
                        }

                        DiaryText(
                            text = "♥",
                            size = 22,
                            color = PastelPink
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    DiaryText(
                        text = savedText,
                        size = 13,
                        color = secondaryText
                    )
                }
            }

            Spacer(
                modifier = Modifier.weight(1f)
            )

            /*
             * BOTTOM NAV
             */

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                backgroundColor = if (isNight) {
                    NightPurple.copy(alpha = 0.92f)
                } else {
                    WhitePink.copy(alpha = 0.92f)
                },
                borderColor = if (isNight) {
                    NightBorder
                } else {
                    PastelPink
                }
            ) {

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    /*
                     * HOME
                     */

                    DiaryNavItem(
                        icon = "⌂",
                        label = "Home",
                        selected = true,
                        isNight = isNight
                    )

                    /*
                     * ENTRIES
                     */

                    Box(
                        modifier = Modifier
                            .clickable {
                                onEntries()
                            }
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                    ) {

                        DiaryNavItem(
                            icon = "▢",
                            label = "Entries",
                            selected = false,
                            isNight = isNight
                        )
                    }

                    /*
                     * EXPLORE
                     */

                    Box(
                        modifier = Modifier
                            .clickable {
                                onExplore()
                            }
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                    ) {

                        DiaryNavItem(
                            icon = "✎",
                            label = "Explore",
                            selected = false,
                            isNight = isNight
                        )
                    }

                    /*
                     * ME
                     */

                    Box(
                        modifier = Modifier
                            .clickable {
                                onMe()
                            }
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                    ) {

                        DiaryNavItem(
                            icon = "♡",
                            label = "Me",
                            selected = false,
                            isNight = isNight
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }
}
/* ============================================================
   NEW ENTRY SCREEN
   ============================================================ */

@Composable
fun NewEntryScreen(
    isNight: Boolean,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var text by remember {
        mutableStateOf("")
    }

    val background = if (isNight) {
        R.drawable.night_background
    } else {
        R.drawable.morning_background
    }

    val mainText = if (isNight) {
        NightText
    } else {
        DarkPurple
    }

    val secondaryText = if (isNight) {
        NightSecondary
    } else {
        SoftPurple
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.White.copy(
                        alpha = if (isNight) 0.12f else 0.22f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
        ) {

            Spacer(modifier = Modifier.height(34.dp))

            /* Back */

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onBack()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {

                DiaryText(
                    text = "‹",
                    size = 36,
                    color = mainText
                )

                Spacer(modifier = Modifier.width(6.dp))

                DiaryText(
                    text = "Back to my diary",
                    size = 18,
                    color = secondaryText
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            DiaryText(
                text = if (isNight) {
                    "Tonight's thoughts ♡"
                } else {
                    "A new little thought ♡"
                },
                size = 28,
                color = mainText
            )

            Spacer(modifier = Modifier.height(5.dp))

            DiaryText(
                text = "Take your time. Nobody else gets to read this.",
                size = 15,
                color = secondaryText
            )

            Spacer(modifier = Modifier.height(22.dp))

            /* Title */

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                backgroundColor = if (isNight) {
                    NightCard.copy(alpha = 0.94f)
                } else {
                    Color(0xFFFFF1F8).copy(alpha = 0.94f)
                },
                borderColor = PastelPink
            ) {

                TextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    placeholder = {
                        DiaryText(
                            text = "Give this thought a title...",
                            size = 17,
                            color = secondaryText
                        )
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 18.sp,
                        color = mainText
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            /* Writing area */

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(390.dp),
                backgroundColor = if (isNight) {
                    Color(0xFF332E4B).copy(alpha = 0.94f)
                } else {
                    Color(0xFFFFF8FC).copy(alpha = 0.94f)
                },
                borderColor = PastelPink
            ) {

                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                    },
                    placeholder = {
                        DiaryText(
                            text = "Write whatever is in your head...\n\nNo rules. No judgement. Just you.",
                            size = 17,
                            color = secondaryText
                        )
                    },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 18.sp,
                        color = mainText,
                        lineHeight = 28.sp
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            /* Save */

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clickable {

                        val finalTitle =
                            if (title.isBlank()) {
                                "Untitled thought"
                            } else {
                                title
                            }

                        val finalText =
                            if (text.isBlank()) {
                                "A quiet little thought..."
                            } else {
                                text
                            }

                        onSave(
                            finalTitle,
                            finalText
                        )
                    },
                backgroundColor = SoftPink,
                borderColor = PastelPink
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    DiaryText(
                        text = "♡  Save to my diary",
                        size = 20,
                        color = DarkPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/* ============================================================
   MORNING / NIGHT SWITCH
   ============================================================ */

@Composable
fun ModeSwitch(
    isNight: Boolean,
    onModeChanged: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .width(86.dp)
            .height(42.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(24.dp)
            )
            .background(
                color = if (isNight) {
                    Color(0xFF29263F)
                } else {
                    Color(0xFFE6EEF8)
                },
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.8f),
                shape = RoundedCornerShape(24.dp)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // MORNING
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clickable {
                    onModeChanged(false)
                }
                .background(
                    color = if (!isNight) {
                        Color(0xFFFFD76A)
                    } else {
                        Color.Transparent
                    },
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            DiaryText(
                text = "☀",
                size = 20,
                color = if (!isNight) {
                    Color(0xFF8A6A20)
                } else {
                    Color(0xFF81739D)
                }
            )
        }

        // NIGHT
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clickable {
                    onModeChanged(true)
                }
                .background(
                    color = if (isNight) {
                        Color(0xFF6F6595)
                    } else {
                        Color.Transparent
                    },
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            DiaryText(
                text = "☾",
                size = 20,
                color = if (isNight) {
                    Color.White
                } else {
                    Color(0xFF81739D)
                }
            )
        }
    }
}

/* ============================================================
   SHARED TEXT
   ============================================================ */

@Composable
fun DiaryText(
    text: String,
    size: Int,
    color: Color
) {

    Text(
        text = text,
        fontSize = size.sp,
        color = color
    )
}

/* ============================================================
   STITCHED BOX
   ============================================================ */

@Composable
fun StitchedBox(
    modifier: Modifier,
    backgroundColor: Color,
    borderColor: Color,
    content: @Composable () -> Unit
) {

    Box(
        modifier = modifier
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(21.dp)
            )
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(21.dp)
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(21.dp)
            )
            .padding(3.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .dashedBorder(
                    color = borderColor.copy(alpha = 0.8f),
                    strokeWidth = 1.3f,
                    cornerRadius = 18.dp
                )
        ) {

            content()
        }
    }
}

/* ============================================================
   DASHED BORDER
   ============================================================ */

fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Float,
    cornerRadius: Dp
): Modifier {

    return this.drawBehind {

        drawRoundRect(
            color = color,
            style = Stroke(
                width = strokeWidth,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(7f, 6f),
                    0f
                )
            ),
            cornerRadius = CornerRadius(
                cornerRadius.toPx(),
                cornerRadius.toPx()
            )
        )
    }
}

/* ============================================================
   BOTTOM NAVIGATION
   ============================================================ */

@Composable
fun DiaryNavItem(
    icon: String,
    label: String,
    selected: Boolean,
    isNight: Boolean
) {

    val color = when {
        selected -> PastelPink
        isNight -> Color(0xFFC8BFDC)
        else -> SoftPurple
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        DiaryText(
            text = icon,
            size = 24,
            color = color
        )

        DiaryText(
            text = label,
            size = 12,
            color = color
        )
    }
}
