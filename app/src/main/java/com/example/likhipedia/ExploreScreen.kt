package com.example.likhipedia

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.likhipedia.data.BucketListItem
import com.example.likhipedia.data.BucketListRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun ExploreScreen(
    items: List<BucketListItem>,
    isNight: Boolean,
    repository: BucketListRepository,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {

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

    // ========================================================
    // SCREEN STATE
    // ========================================================

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var selectedItem by remember {
        mutableStateOf<BucketListItem?>(null)
    }

    var showEditDialog by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var selectedFilter by remember {
        mutableStateOf("ALL")
    }

    // ========================================================
    // FILTER ITEMS
    // ========================================================

    val filteredItems = when (selectedFilter) {

        "FAVORITES" -> {
            items.filter {
                it.isFavorite
            }
        }

        "COMPLETED" -> {
            items.filter {
                it.isCompleted
            }
        }

        else -> {
            items
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isNight) {
                    NightPurple
                } else {
                    Color(0xFFFFF8FC)
                }
            )
    ) {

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
                    text = "My Life Bucket List ✈",
                    size = 27,
                    color = mainText
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            DiaryText(
                text = "Things I want to experience in this lifetime ♡",
                size = 16,
                color = secondaryText
            )

            Spacer(
                modifier = Modifier.height(22.dp)
            )

            // ====================================================
            // ADD DREAM
            // ====================================================

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clickable {
                        showAddDialog = true
                    },
                backgroundColor = cardColor,
                borderColor = borderColor
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    DiaryText(
                        text = "+ Add a dream ♡",
                        size = 19,
                        color = mainText
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // ====================================================
            // FILTERS
            // ====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                BucketFilter(
                    modifier = Modifier.weight(1f),
                    text = "ALL",
                    selected = selectedFilter == "ALL",
                    mainText = mainText,
                    backgroundColor = cardColor,
                    borderColor = borderColor,
                    onClick = {
                        selectedFilter = "ALL"
                    }
                )

                BucketFilter(
                    modifier = Modifier.weight(1f),
                    text = "♥ FAVORITES",
                    selected = selectedFilter == "FAVORITES",
                    mainText = mainText,
                    backgroundColor = cardColor,
                    borderColor = borderColor,
                    onClick = {
                        selectedFilter = "FAVORITES"
                    }
                )

                BucketFilter(
                    modifier = Modifier.weight(1f),
                    text = "✓ DONE",
                    selected = selectedFilter == "COMPLETED",
                    mainText = mainText,
                    backgroundColor = cardColor,
                    borderColor = borderColor,
                    onClick = {
                        selectedFilter = "COMPLETED"
                    }
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // ====================================================
            // EMPTY STATE
            // ====================================================

            if (filteredItems.isEmpty()) {

                StitchedBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    backgroundColor = cardColor,
                    borderColor = borderColor
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        DiaryText(
                            text = when (selectedFilter) {
                                "FAVORITES" -> "♡"
                                "COMPLETED" -> "✓"
                                else -> "✈"
                            },
                            size = 34,
                            color = PastelPink
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        DiaryText(
                            text = when (selectedFilter) {
                                "FAVORITES" ->
                                    "No favorite dreams yet."

                                "COMPLETED" ->
                                    "Nothing completed yet."

                                else ->
                                    "Your dreams go here."
                            },
                            size = 20,
                            color = mainText
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        DiaryText(
                            text = when (selectedFilter) {
                                "FAVORITES" ->
                                    "Tap ♡ on a dream to save it here."

                                "COMPLETED" ->
                                    "Go make some memories."

                                else ->
                                    "Add something you've always wanted to do."
                            },
                            size = 14,
                            color = secondaryText
                        )
                    }
                }

            } else {

                // ====================================================
                // BUCKET LIST ITEMS
                // ====================================================

                filteredItems.forEach { item ->

                    StitchedBox(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = cardColor,
                        borderColor = borderColor
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {

                                // ITEM CONTENT

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            selectedItem = item
                                        }
                                ) {

                                    DiaryText(
                                        text = if (item.isCompleted) {
                                            "☑ ${item.title}"
                                        } else {
                                            "☐ ${item.title}"
                                        },
                                        size = 19,
                                        color = mainText
                                    )

                                    if (
                                        item.description.isNotBlank()
                                    ) {

                                        Spacer(
                                            modifier = Modifier.height(5.dp)
                                        )

                                        DiaryText(
                                            text = item.description,
                                            size = 14,
                                            color = secondaryText
                                        )
                                    }

                                    if (item.isCompleted) {

                                        Spacer(
                                            modifier = Modifier.height(10.dp)
                                        )

                                        DiaryText(
                                            text =
                                                "Completed ${item.completedDate} • ${item.completedTime}",
                                            size = 13,
                                            color = PastelPink
                                        )

                                        if (
                                            item.completionNote.isNotBlank()
                                        ) {

                                            Spacer(
                                                modifier = Modifier.height(5.dp)
                                            )

                                            DiaryText(
                                                text =
                                                    "\"${item.completionNote}\"",
                                                size = 14,
                                                color = secondaryText
                                            )
                                        }
                                    }
                                }

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                // FAVORITE BUTTON

                                Box(
                                    modifier = Modifier
                                        .clickable {

                                            repository.toggleFavorite(
                                                item.id
                                            )

                                            onChanged()
                                        }
                                        .padding(6.dp)
                                ) {

                                    DiaryText(
                                        text = if (item.isFavorite) {
                                            "♥"
                                        } else {
                                            "♡"
                                        },
                                        size = 23,
                                        color = PastelPink
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            // EDIT / DELETE

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {

                                Box(
                                    modifier = Modifier
                                        .clickable {

                                            selectedItem = item
                                            showEditDialog = true
                                        }
                                        .padding(7.dp)
                                ) {

                                    DiaryText(
                                        text = "✎ Edit",
                                        size = 14,
                                        color = secondaryText
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.width(12.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .clickable {

                                            selectedItem = item
                                            showDeleteDialog = true
                                        }
                                        .padding(7.dp)
                                ) {

                                    DiaryText(
                                        text = "Delete",
                                        size = 14,
                                        color = Color(0xFFB45F7D)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(13.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // ====================================================
            // BACK
            // ====================================================

            StitchedBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .clickable {
                        onBack()
                    },
                backgroundColor = cardColor,
                borderColor = borderColor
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

    // ========================================================
    // ADD DIALOG
    // ========================================================

    if (showAddDialog) {

        AddBucketItemDialog(
            isNight = isNight,
            repository = repository,

            onSaved = {
                showAddDialog = false
                onChanged()
            },

            onCancel = {
                showAddDialog = false
            }
        )
    }

    // ========================================================
    // DETAIL / COMPLETE DIALOG
    // ========================================================

    if (
        selectedItem != null &&
        !showEditDialog &&
        !showDeleteDialog
    ) {

        BucketItemDetailDialog(
            isNight = isNight,
            item = selectedItem!!,
            repository = repository,

            onChanged = {
                selectedItem = null
                onChanged()
            },

            onClose = {
                selectedItem = null
            }
        )
    }

    // ========================================================
    // EDIT DIALOG
    // ========================================================

    if (
        showEditDialog &&
        selectedItem != null
    ) {

        EditBucketItemDialog(
            isNight = isNight,
            item = selectedItem!!,
            repository = repository,

            onSaved = {
                showEditDialog = false
                selectedItem = null
                onChanged()
            },

            onCancel = {
                showEditDialog = false
            }
        )
    }

    // ========================================================
    // DELETE CONFIRMATION
    // ========================================================

    if (
        showDeleteDialog &&
        selectedItem != null
    ) {

        DeleteBucketItemDialog(
            isNight = isNight,
            item = selectedItem!!,
            repository = repository,

            onDeleted = {
                showDeleteDialog = false
                selectedItem = null
                onChanged()
            },

            onCancel = {
                showDeleteDialog = false
            }
        )
    }
}


// ============================================================
// FILTER BUTTON
// ============================================================

@Composable
private fun BucketFilter(
    modifier: Modifier = Modifier,
    text: String,
    selected: Boolean,
    mainText: Color,
    backgroundColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {

    StitchedBox(
        modifier = modifier
            .clickable {
                onClick()
            }
            .padding(2.dp),
        backgroundColor = if (selected) {
            PastelPink.copy(alpha = 0.55f)
        } else {
            backgroundColor
        },
        borderColor = borderColor
    ) {

        Box(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 8.dp
            ),
            contentAlignment = Alignment.Center
        ) {

            DiaryText(
                text = text,
                size = 12,
                color = mainText
            )
        }
    }
}


// ============================================================
// ADD BUCKET ITEM
// ============================================================

@Composable
private fun AddBucketItemDialog(
    isNight: Boolean,
    repository: BucketListRepository,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    Dialog(
        onDismissRequest = onCancel
    ) {

        StitchedBox(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = if (isNight) NightCard else Color(0xFFFFF8FC),
            borderColor = PastelPink
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                DiaryText(
                    text = "Add a little dream ♡",
                    size = 24,
                    color = if (isNight) NightText else DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Dream")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("A little note (optional)")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    Button(
                        onClick = onCancel
                    ) {
                        Text("Cancel")
                    }

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Button(
                        onClick = {

                            if (title.isNotBlank()) {

                                repository.addItem(
                                    BucketListItem(
                                        title = title.trim(),
                                        description = description.trim()
                                    )
                                )

                                onSaved()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PastelPink,
                            contentColor = DarkPurple
                        )
                    ) {

                        Text("Add ♡")
                    }
                }
            }
        }
    }
}


// ============================================================
// EDIT BUCKET ITEM
// ============================================================

@Composable
private fun EditBucketItemDialog(
    isNight: Boolean,
    item: BucketListItem,
    repository: BucketListRepository,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {

    var title by remember {
        mutableStateOf(item.title)
    }

    var description by remember {
        mutableStateOf(item.description)
    }

    Dialog(
        onDismissRequest = onCancel
    ) {

        StitchedBox(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = if (isNight) NightCard else Color(0xFFFFF8FC),
            borderColor = PastelPink
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                DiaryText(
                    text = "Edit your dream ✎",
                    size = 24,
                    color = if (isNight) NightText else DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Dream")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("A little note")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    Button(
                        onClick = onCancel
                    ) {

                        Text("Cancel")
                    }

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Button(
                        onClick = {

                            if (title.isNotBlank()) {

                                repository.updateItem(
                                    item.copy(
                                        title = title.trim(),
                                        description =
                                            description.trim()
                                    )
                                )

                                onSaved()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PastelPink,
                            contentColor = DarkPurple
                        )
                    ) {

                        Text("Save ♡")
                    }
                }
            }
        }
    }
}


// ============================================================
// DELETE CONFIRMATION
// ============================================================

@Composable
private fun DeleteBucketItemDialog(
    isNight: Boolean,
    item: BucketListItem,
    repository: BucketListRepository,
    onDeleted: () -> Unit,
    onCancel: () -> Unit
) {

    Dialog(
        onDismissRequest = onCancel
    ) {

        StitchedBox(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = if (isNight) NightCard else Color(0xFFFFF8FC),
            borderColor = PastelPink
        ) {

            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                DiaryText(
                    text = "Delete this dream?",
                    size = 23,
                    color = if (isNight) NightText else DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                DiaryText(
                    text = "\"${item.title}\"",
                    size = 17,
                    color = if (isNight) NightSecondary else SoftPurple
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {

                    Button(
                        onClick = onCancel
                    ) {

                        Text("Keep it")
                    }

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Button(
                        onClick = {

                            repository.deleteItem(
                                item.id
                            )

                            onDeleted()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                Color(0xFFB45F7D),
                            contentColor = Color.White
                        )
                    ) {

                        Text("Delete")
                    }
                }
            }
        }
    }
}


// ============================================================
// BUCKET ITEM DETAIL / COMPLETE
// ============================================================

@Composable
private fun BucketItemDetailDialog(
    isNight: Boolean,
    item: BucketListItem,
    repository: BucketListRepository,
    onChanged: () -> Unit,
    onClose: () -> Unit
) {

    var note by remember {
        mutableStateOf("")
    }

    Dialog(
        onDismissRequest = onClose
    ) {

        StitchedBox(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = if (isNight) NightCard else Color(0xFFFFF8FC),
            borderColor = PastelPink
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                DiaryText(
                    text = item.title,
                    size = 24,
                    color = if (isNight) NightText else DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                if (item.description.isNotBlank()) {

                    DiaryText(
                        text = item.description,
                        size = 15,
                        color = if (isNight) NightSecondary else SoftPurple
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )
                }

                if (item.isCompleted) {

                    DiaryText(
                        text = "☑ Completed",
                        size = 18,
                        color = PastelPink
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    DiaryText(
                        text =
                            "${item.completedDate} • ${item.completedTime}",
                        size = 14,
                        color = if (isNight) NightSecondary else SoftPurple
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    if (
                        item.completionNote.isNotBlank()
                    ) {

                        DiaryText(
                            text =
                                "\"${item.completionNote}\"",
                            size = 15,
                            color = if (isNight) NightSecondary else SoftPurple
                        )
                    }

                } else {

                    DiaryText(
                        text = "Did you finally do it? ♡",
                        size = 18,
                        color = if (isNight) NightText else DarkPurple
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = {
                            note = it
                        },
                        label = {
                            Text(
                                "Write a note about completing it"
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Button(
                        onClick = {

                            val now = Date()

                            val date =
                                SimpleDateFormat(
                                    "MMMM dd, yyyy",
                                    Locale.getDefault()
                                ).format(now)

                            val time =
                                SimpleDateFormat(
                                    "hh:mm a",
                                    Locale.getDefault()
                                ).format(now)

                            repository.completeItem(
                                itemId = item.id,
                                date = date,
                                time = time,
                                note = note.trim()
                            )

                            onChanged()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PastelPink,
                            contentColor = DarkPurple
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Text(
                            "Mark as Completed ♡"
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Close")
                }
            }
        }
    }
}