package com.example.likhipedia

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.likhipedia.data.MeProfile
import com.example.likhipedia.data.MeRepository

@Composable
fun MeScreen(
    profile: MeProfile,
    isNight: Boolean,
    repository: MeRepository,
    onPhotoPickerOpening: () -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {

    val context = LocalContext.current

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

    val cardColor = if (isNight) {
        NightCard.copy(alpha = 0.92f)
    } else {
        Color(0xFFFFF1F8).copy(alpha = 0.94f)
    }

    val borderColor = if (isNight) {
        NightBorder
    } else {
        PastelPink
    }

    var name by remember {
        mutableStateOf(profile.name)
    }

    var aboutMe by remember {
        mutableStateOf(profile.aboutMe)
    }

    var thingsILove by remember {
        mutableStateOf(profile.thingsILove)
    }

    var myFavorites by remember {
        mutableStateOf(profile.myFavorites)
    }

    var thingsImLearning by remember {
        mutableStateOf(profile.thingsImLearning)
    }

    var myDreams by remember {
        mutableStateOf(profile.myDreams)
    }

    var letterToFutureMe by remember {
        mutableStateOf(profile.letterToFutureMe)
    }

    val imagePreferences = remember {
        context.getSharedPreferences(
            "likhipedia_me_photo",
            Context.MODE_PRIVATE
        )
    }

    var profileImageUri by remember {
        mutableStateOf<Uri?>(
            imagePreferences
                .getString("profile_image_uri", null)
                ?.let(Uri::parse)
        )
    }

    var isEditing by remember {
        mutableStateOf(false)
    }

    val imagePicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {

                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some document providers do not support persistable access.
                }

                profileImageUri = uri

                imagePreferences
                    .edit()
                    .putString(
                        "profile_image_uri",
                        uri.toString()
                    )
                    .apply()
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isNight) NightPurple else WhitePink
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(horizontal = 22.dp)
            .navigationBarsPadding()
    ) {

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        // ====================================================
        // HEADER
        // ====================================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .clickable {
                        onBack()
                    }
                    .padding(4.dp)
            ) {

                DiaryText(
                    text = "‹",
                    size = 38,
                    color = mainText
                )
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            DiaryText(
                text = "Me ♡",
                size = 30,
                color = mainText
            )
        }

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        // ====================================================
        // EDIT PROFILE
        // ====================================================

        StitchedBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable {
                    isEditing = !isEditing
                },
            backgroundColor = if (isEditing) {
                PastelPink.copy(alpha = 0.28f)
            } else {
                cardColor
            },
            borderColor = borderColor
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                DiaryText(
                    text = if (isEditing) {
                        "✎ Editing my profile"
                    } else {
                        "✎ Edit my profile"
                    },
                    size = 18,
                    color = mainText
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // ====================================================
        // PROFILE PHOTO
        // ====================================================

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(125.dp)
                    .clip(CircleShape)
                    .background(
                        if (isNight) {
                            NightPurple.copy(alpha = 0.9f)
                        } else {
                            Color(0xFFFFE4F0)
                        }
                    )
                    .clickable(enabled = isEditing) {

                        onPhotoPickerOpening()

                        imagePicker.launch(
                            arrayOf("image/*")
                        )
                    },
                contentAlignment = Alignment.Center
            ) {

                val profileBitmap = produceState<android.graphics.Bitmap?>(
                    initialValue = null,
                    key1 = profileImageUri
                ) {
                    value = profileImageUri?.let { uri ->
                        withContext(Dispatchers.IO) {
                            try {
                                context.contentResolver
                                    .openInputStream(uri)
                                    ?.use { input ->
                                        BitmapFactory.decodeStream(input)
                                    }
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }
                }.value

                if (profileBitmap != null) {

                    Image(
                        bitmap = profileBitmap.asImageBitmap(),
                        contentDescription = "Profile photo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                } else {

                    DiaryText(
                        text = "♡",
                        size = 52,
                        color = PastelPink
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            DiaryText(
                text = "Tap to change photo",
                size = 14,
                color = secondaryText
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // ====================================================
        // NAME
        // ====================================================

        DiaryText(
            text = "MY NAME",
            size = 15,
            color = mainText
        )

        Spacer(
            modifier = Modifier.height(7.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            placeholder = {
                DiaryText(
                    text = "What should I call you?",
                    size = 14,
                    color = secondaryText
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEditing,
            singleLine = true
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // ====================================================
        // ABOUT ME
        // ====================================================

        MeSection(
            title = "ABOUT ME ♡",
            value = aboutMe,
            placeholder = "Tell future-you who you are...",
            onValueChange = {
                aboutMe = it
            },
            mainText = mainText,
            enabled = isEditing
        )

        // ====================================================
        // THINGS I LOVE
        // ====================================================

        MeSection(
            title = "THINGS I LOVE",
            value = thingsILove,
            placeholder = "People, places, music, food, little things...",
            onValueChange = {
                thingsILove = it
            },
            mainText = mainText,
            enabled = isEditing
        )

        // ====================================================
        // FAVORITES
        // ====================================================

        MeSection(
            title = "MY FAVORITES",
            value = myFavorites,
            placeholder = "Books, movies, songs, colours, quotes...",
            onValueChange = {
                myFavorites = it
            },
            mainText = mainText,
            enabled = isEditing
        )

        // ====================================================
        // LEARNING
        // ====================================================

        MeSection(
            title = "THINGS I'M LEARNING",
            value = thingsImLearning,
            placeholder = "Skills, subjects, hobbies...",
            onValueChange = {
                thingsImLearning = it
            },
            mainText = mainText,
            enabled = isEditing
        )

        // ====================================================
        // DREAMS
        // ====================================================

        MeSection(
            title = "MY DREAMS ✨",
            value = myDreams,
            placeholder = "The things you want your future self to achieve...",
            onValueChange = {
                myDreams = it
            },
            mainText = mainText,
            enabled = isEditing
        )

        // ====================================================
        // LETTER
        // ====================================================

        MeSection(
            title = "A LETTER TO FUTURE ME",
            value = letterToFutureMe,
            placeholder = "Dear future me...",
            onValueChange = {
                letterToFutureMe = it
            },
            mainText = mainText,
            enabled = isEditing
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // ====================================================
        // SAVE
        // ====================================================

        if (isEditing) {
            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clickable {

                        repository.saveProfile(
                            MeProfile(
                                name = name.trim(),
                                aboutMe = aboutMe.trim(),
                                thingsILove = thingsILove.trim(),
                                myFavorites = myFavorites.trim(),
                                thingsImLearning =
                                    thingsImLearning.trim(),
                                myDreams =
                                    myDreams.trim(),
                                letterToFutureMe =
                                    letterToFutureMe.trim()
                            )
                        )

                        isEditing = false
                        onSaved()
                    },
                backgroundColor = cardColor,
                borderColor = borderColor
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    DiaryText(
                        text = "Save my little page ♡",
                        size = 19,
                        color = mainText
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(25.dp)
            )
        }
    }
}


// ============================================================
// ME SECTION
// ============================================================

@Composable
private fun MeSection(
    title: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    mainText: Color,
    enabled: Boolean
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
    ) {

        DiaryText(
            text = title,
            size = 15,
            color = mainText
        )

        Spacer(
            modifier = Modifier.height(7.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                DiaryText(
                    text = placeholder,
                    size = 14,
                    color = SoftPurple
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp),
            enabled = enabled
        )
    }
}
