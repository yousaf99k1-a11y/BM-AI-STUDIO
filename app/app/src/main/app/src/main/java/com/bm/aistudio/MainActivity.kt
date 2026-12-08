
package com.bm.aistudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                BMStudioScreen()
            }
        }
    }
}

@Composable
fun BMStudioScreen() {
    var selectedScreen by remember {
        mutableStateOf<String?>(null)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "BM AI STUDIO",
                fontSize = 30.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Your AI Cartoon & Video Studio",
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            if (selectedScreen == null) {

                Text(
                    text = "Welcome to BM AI STUDIO",
                    fontSize = 21.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                StudioButton("Write AI Story") {
                    selectedScreen = "Write AI Story"
                }

                StudioButton("Create Cartoon") {
                    selectedScreen = "Create Cartoon"
                }

                StudioButton("AI Voice") {
                    selectedScreen = "AI Voice"
                }

                StudioButton("Lip Sync") {
                    selectedScreen = "Lip Sync"
                }

                StudioButton("Video Editor") {
                    selectedScreen = "Video Editor"
                }

                StudioButton("My Projects") {
                    selectedScreen = "My Projects"
                }

                StudioButton("Account & Settings") {
                    selectedScreen = "Account & Settings"
                }

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "Create Your Story. Bring It to Life.",
                    fontSize = 16.sp
                )

            } else {

                Text(
                    text = selectedScreen!!,
                    fontSize = 25.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "Welcome to ${selectedScreen}!",
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = "This section is ready for the next development step.",
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = { selectedScreen = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Home")
                }
            }
        }
    }
}

@Composable
fun StudioButton(
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .height(55.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp
        )
    }
}
