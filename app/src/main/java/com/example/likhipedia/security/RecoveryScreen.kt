package com.example.likhipedia.security

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.likhipedia.R



private val Background = Color(0xFFFFF8FC)
private val Pink = Color(0xFFF3AFCB)
private val DarkPurple = Color(0xFF40345F)
private val SoftPurple = Color(0xFF81739D)
private val ErrorPink = Color(0xFFB45F7D)

@Composable
fun RecoveryScreen(
    securityManager: SecurityManager,
    onRecoveryComplete: () -> Unit,
    onBack: () -> Unit
) {

    val questions = remember {
        securityManager.getSecurityQuestions()
    }

    val answers = remember {
        mutableStateListOf(
            "", "", "", "", "", "", ""
        )
    }

    var currentQuestion by remember {
        mutableStateOf(0)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var recoveryComplete by remember {
        mutableStateOf(false)
    }

    var newPasscode by remember {
        mutableStateOf("")
    }

    var confirmPasscode by remember {
        mutableStateOf("")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "LIKHiPEDIA ♡",
                fontSize = 32.sp,
                color = DarkPurple
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            if (!recoveryComplete) {

                Text(
                    text = "Forgot your passcode?",
                    fontSize = 23.sp,
                    color = DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "Let's make sure it's really you.",
                    fontSize = 17.sp,
                    color = SoftPurple
                )

                Spacer(
                    modifier = Modifier.height(28.dp)
                )

                Text(
                    text = "Question ${currentQuestion + 1} of 7",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftPurple
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                Text(
                    text = questions[currentQuestion],
                    fontSize = 21.sp,
                    color = DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                OutlinedTextField(
                    value = answers[currentQuestion],
                    onValueChange = {
                        answers[currentQuestion] = it
                        errorMessage = ""
                    },
                    label = {
                        Text(
                            text = "Your answer",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                if (errorMessage.isNotEmpty()) {

                    Text(
                        text = errorMessage,
                        fontSize = 16.sp,
                        color = ErrorPink
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )
                }

                Button(
                    onClick = {

                        if (answers[currentQuestion].isBlank()) {

                            errorMessage =
                                "Please enter an answer."

                        } else if (currentQuestion < 6) {

                            currentQuestion++
                            errorMessage = ""

                        } else {

                            val correct =
                                securityManager.checkSecurityAnswers(
                                    answers.toList()
                                )

                            if (correct) {

                                recoveryComplete = true
                                errorMessage = ""

                            } else {

                                errorMessage =
                                    "One or more answers are incorrect."
                            }
                        }

                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Pink,
                        contentColor = DarkPurple
                    )
                ) {

                    Text(
                        text = if (currentQuestion < 6) {
                            "Next ♡"
                        } else {
                            "Verify ♡"
                        },
                        fontSize = 19.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = SoftPurple
                    )
                ) {

                    Text(
                        text = "Back",
                        fontSize = 16.sp
                    )
                }

            } else {

                Text(
                    text = "You did it ♡",
                    fontSize = 27.sp,
                    color = DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "Create a new passcode.",
                    fontSize = 18.sp,
                    color = SoftPurple
                )

                Spacer(
                    modifier = Modifier.height(25.dp)
                )

                OutlinedTextField(
                    value = newPasscode,
                    onValueChange = {
                        if (it.length <= 8) {
                            newPasscode = it
                        }
                    },
                    label = {
                        Text(
                            text = "New passcode",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = confirmPasscode,
                    onValueChange = {
                        if (it.length <= 8) {
                            confirmPasscode = it
                        }
                    },
                    label = {
                        Text(
                            text = "Confirm passcode",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                if (errorMessage.isNotEmpty()) {

                    Text(
                        text = errorMessage,
                        fontSize = 16.sp,
                        color = ErrorPink
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )
                }

                Button(
                    onClick = {

                        when {

                            newPasscode.length < 4 -> {
                                errorMessage =
                                    "Use at least 4 characters."
                            }

                            newPasscode != confirmPasscode -> {
                                errorMessage =
                                    "The passcodes don't match."
                            }

                            else -> {

                                securityManager.savePasscode(
                                    newPasscode
                                )

                                onRecoveryComplete()
                            }
                        }

                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Pink,
                        contentColor = DarkPurple
                    )
                ) {

                    Text(
                        text = "Save New Passcode ♡",
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}