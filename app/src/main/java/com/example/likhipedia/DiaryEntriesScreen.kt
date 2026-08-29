package com.example.likhipedia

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.likhipedia.data.DiaryEntry

private val EntriesDarkPurple = Color(0xFF40345F)
private val EntriesSoftPurple = Color(0xFF81739D)
private val EntriesPastelPink = Color(0xFFF3AFCB)

private val EntriesNightText = Color(0xFFFFF7FA)
private val EntriesNightSecondary = Color(0xFFD0C8E2)
private val EntriesNightCard = Color(0xFF302B52)
private val EntriesNightBorder = Color(0xFF9A8EB8)
private val EntriesNightPurple = Color(0xFF40356B)

private val EntriesWhitePink = Color(0xFFFFF8FC)

@Composable
fun DiaryEntriesScreen(
    entries: List<DiaryEntry>,
    isNight: Boolean,
    onBack: () -> Unit,
    onEntryClick: (DiaryEntry) -> Unit
) {

    val background = if (isNight) {
        R.drawable.night_background
    } else {
        R.drawable.morning_background
    }

    val mainText = if (isNight) {
        EntriesNightText
    } else {
        EntriesDarkPurple
    }

    val secondaryText = if (isNight) {
        EntriesNightSecondary
    } else {
        EntriesSoftPurple
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // ----------------------------------------------------
        // BACKGROUND
        // ----------------------------------------------------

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
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
        ) {

            Spacer(
                modifier = Modifier.height(34.dp)
            )

            // ------------------------------------------------
            // HEADER
            // ------------------------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .clickable {
                            onBack()
                        }
                        .padding(
                            horizontal = 4.dp,
                            vertical = 4.dp
                        )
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
                    text = "My Entries ♡",
                    size = 28,
                    color = mainText
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            DiaryText(
                text = if (entries.size == 1) {
                    "1 little memory"
                } else {
                    "${entries.size} little memories"
                },
                size = 16,
                color = secondaryText
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // ------------------------------------------------
            // EMPTY STATE
            // ------------------------------------------------

            if (entries.isEmpty()) {

                StitchedBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),

                    backgroundColor = if (isNight) {
                        EntriesNightCard.copy(
                            alpha = 0.92f
                        )
                    } else {
                        Color(0xFFFFF1F8).copy(
                            alpha = 0.94f
                        )
                    },

                    borderColor = if (isNight) {
                        EntriesNightBorder
                    } else {
                        EntriesPastelPink
                    }
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        DiaryText(
                            text = "♡",
                            size = 34,
                            color = EntriesPastelPink
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        DiaryText(
                            text = "Nothing here yet.",
                            size = 20,
                            color = mainText
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        DiaryText(
                            text = "Your little memories will appear here.",
                            size = 15,
                            color = secondaryText
                        )
                    }
                }

            } else {

                // ------------------------------------------------
                // ALL ENTRIES
                // ------------------------------------------------

                entries.forEach { entry ->

                    StitchedBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onEntryClick(entry)
                            },

                        backgroundColor = if (isNight) {
                            EntriesNightCard.copy(
                                alpha = 0.92f
                            )
                        } else {
                            Color(0xFFFFF1F8).copy(
                                alpha = 0.94f
                            )
                        },

                        borderColor = if (isNight) {
                            EntriesNightBorder
                        } else {
                            EntriesPastelPink
                        }
                    ) {

                        Column(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 14.dp
                            )
                        ) {

                            // DATE + HEART
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    DiaryText(
                                        text = entry.date,
                                        size = 12,
                                        color = EntriesPastelPink
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    DiaryText(
                                        text = entry.title,
                                        size = 19,
                                        color = mainText
                                    )
                                }

                                DiaryText(
                                    text = if (entry.isFavorite) {
                                        "♥"
                                    } else {
                                        "♡"
                                    },
                                    size = 23,
                                    color = EntriesPastelPink
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(7.dp)
                            )

                            DiaryText(
                                text = entry.content,
                                size = 14,
                                color = secondaryText
                            )

                            Spacer(
                                modifier = Modifier.height(7.dp)
                            )

                            DiaryText(
                                text = if (entry.isNight) {
                                    "☾ Night entry"
                                } else {
                                    "☀ Morning entry"
                                },
                                size = 12,
                                color = secondaryText
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // ------------------------------------------------
            // BACK TO HOME
            // ------------------------------------------------

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .clickable {
                        onBack()
                    },

                backgroundColor = if (isNight) {
                    EntriesNightPurple.copy(
                        alpha = 0.92f
                    )
                } else {
                    EntriesWhitePink.copy(
                        alpha = 0.92f
                    )
                },

                borderColor = if (isNight) {
                    EntriesNightBorder
                } else {
                    EntriesPastelPink
                }
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    DiaryText(
                        text = "♡ Back to Home",
                        size = 18,
                        color = mainText
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )
        }
    }
}