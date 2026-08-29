package com.example.likhipedia.security

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.likhipedia.R



private val Background = Color(0xFFFFF8FC)
private val Pink = Color(0xFFF3AFCB)
private val DarkPurple = Color(0xFF40345F)
private val SoftPurple = Color(0xFF81739D)
private val ErrorPink = Color(0xFFB45F7D)

@Composable
fun LockScreen(
    securityManager: SecurityManager,
    onUnlocked: () -> Unit,
    onForgotPasscode: () -> Unit
) {

    var passcode by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // APP NAME
            Text(
                text = "LIKHiPEDIA",
                fontSize = 36.sp,
                color = DarkPurple
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // HEART
            Text(
                text = "♡",
                fontSize = 38.sp,
                color = Pink
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // GREETING
            Text(
                text = "WASSUP... everything good.... hope its great",
                fontSize = 20.sp,
                color = SoftPurple
            )

            Spacer(
                modifier = Modifier.height(35.dp)
            )

            // LOCK ICON
            Text(
                text = "🔒",
                fontSize = 38.sp
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // TITLE
            Text(
                text = "Enter your passcode",
                fontSize = 21.sp,
                color = DarkPurple
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // PASSCODE
            OutlinedTextField(
                value = passcode,
                onValueChange = {

                    if (it.length <= 8) {
                        passcode = it
                        errorMessage = ""
                    }
                },
                label = {
                    Text(
                        text = "Passcode",
                    )
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // ERROR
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

            // UNLOCK
            Button(
                onClick = {

                    if (securityManager.checkPasscode(passcode)) {

                        errorMessage = ""

                        onUnlocked()

                    } else {

                        errorMessage =
                            "Hmm... Rey Sasi Nuvvena open chestundi"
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
                    text = "Unlock ♡",
                    fontSize = 19.sp
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // FORGOT PASSCODE
            Text(
                text = "Forgot your passcode?",
                modifier = Modifier
                    .clickable {
                        onForgotPasscode()
                    }
                    .padding(12.dp),
                fontSize = 17.sp,
                color = SoftPurple
            )
        }
    }
}