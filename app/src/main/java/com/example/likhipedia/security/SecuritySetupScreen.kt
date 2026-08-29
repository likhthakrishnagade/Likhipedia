package com.example.likhipedia.security

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DiaryFont = FontFamily.Cursive

private val Background = Color(0xFFFFF8FC)
private val Pink = Color(0xFFF3AFCB)
private val DarkPurple = Color(0xFF40345F)
private val SoftPurple = Color(0xFF81739D)
private val ErrorPink = Color(0xFFB45F7D)

@Composable
fun SecuritySetupScreen(
    securityManager: SecurityManager,
    onSetupComplete: () -> Unit
) {

    /*
     * If a passcode already exists but the seven recovery
     * questions were never configured, start directly at
     * the recovery-question setup.
     *
     * A completely new installation still starts at
     * passcode creation.
     */
    var step by remember {
        mutableStateOf(
            if (securityManager.isPasscodeSet()) {
                2
            } else {
                1
            }
        )
    }

    var userName by remember {
        mutableStateOf("")
    }

    var passcode by remember {
        mutableStateOf("")
    }

    var confirmPasscode by remember {
        mutableStateOf("")
    }

    val questions = remember {
        mutableStateListOf(
            "", "", "", "", "", "", ""
        )
    }

    val answers = remember {
        mutableStateListOf(
            "", "", "", "", "", "", ""
        )
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp)
    ) {

        Spacer(
            modifier = Modifier.height(40.dp)
        )

        Text(
            text = "LIKHiPEDIA ♡",
            fontSize = 34.sp,
            color = DarkPurple
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = if (step == 1) {
                "Let's make your diary private."
            } else {
                "Let's create your secret questions."
            },
            fontSize = 22.sp,
            color = DarkPurple
        )

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        if (step == 1) {

            Text(
                text = "What should I call you?",
                fontSize = 20.sp,
                color = DarkPurple
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = userName,
                onValueChange = {
                    if (it.length <= 30) {
                        userName = it
                        errorMessage = ""
                    }
                },
                label = {
                    Text("Your name")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(25.dp)
            )

            Text(
                text = "Create a passcode",
                fontSize = 20.sp,
                color = DarkPurple
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = passcode,
                onValueChange = {
                    if (it.length <= 8) {
                        passcode = it
                        errorMessage = ""
                    }
                },
                label = {
                    Text("Passcode")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            OutlinedTextField(
                value = confirmPasscode,
                onValueChange = {
                    if (it.length <= 8) {
                        confirmPasscode = it
                        errorMessage = ""
                    }
                },
                label = {
                    Text("Confirm passcode")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            Text(
                text = "Use at least 4 characters. You'll need this every time you open your diary.",
                fontSize = 15.sp,
                color = SoftPurple
            )

            Spacer(
                modifier = Modifier.height(25.dp)
            )

            if (errorMessage.isNotEmpty()) {

                Text(
                    text = errorMessage,
                    color = ErrorPink,
                    fontSize = 16.sp
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )
            }

            Button(
                onClick = {

                    when {

                        userName.isBlank() -> {
                            errorMessage =
                                "Please enter your name first."
                        }

                        passcode.length < 4 -> {
                            errorMessage =
                                "Your passcode needs at least 4 characters."
                        }

                        passcode != confirmPasscode -> {
                            errorMessage =
                                "The passcodes don't match."
                        }

                        else -> {

                            securityManager.saveUserName(
                                userName.trim()
                            )

                            securityManager.savePasscode(
                                passcode
                            )

                            errorMessage = ""
                            step = 2
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink,
                    contentColor = DarkPurple
                )
            ) {

                Text(
                    text = "Continue ♡",
                    fontSize = 19.sp
                )
            }

        } else {

            Text(
                text = "These questions will help you recover your diary if you forget your passcode.",
                fontSize = 16.sp,
                color = SoftPurple
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            for (i in 0 until 7) {

                Text(
                    text = "Question ${i + 1}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                OutlinedTextField(
                    value = questions[i],
                    onValueChange = {
                        questions[i] = it
                        errorMessage = ""
                    },
                    label = {
                        Text("Your question")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                OutlinedTextField(
                    value = answers[i],
                    onValueChange = {
                        answers[i] = it
                        errorMessage = ""
                    },
                    label = {
                        Text("Your answer")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )
            }

            if (errorMessage.isNotEmpty()) {

                Text(
                    text = errorMessage,
                    color = ErrorPink,
                    fontSize = 16.sp
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )
            }

            Button(
                onClick = {

                    val everythingFilled =
                        questions.all {
                            it.isNotBlank()
                        } &&
                                answers.all {
                                    it.isNotBlank()
                                }

                    if (!everythingFilled) {

                        errorMessage =
                            "Please complete all 7 questions and answers."

                    } else {

                        securityManager.saveSecurityQuestions(
                            questions = questions.map {
                                it.trim()
                            },
                            answers = answers.map {
                                it.trim()
                            }
                        )

                        errorMessage = ""

                        onSetupComplete()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink,
                    contentColor = DarkPurple
                )
            ) {

                Text(
                    text = "Finish Setup ♡",
                    fontSize = 19.sp
                )
            }

            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}