
package com.bm.aistudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

            StudioButton("Write AI Story")
            StudioButton("Create Cartoon")
            StudioButton("AI Voice")
            StudioButton("Lip Sync")
            StudioButton("Video Editor")
            StudioButton("My Projects")
            StudioButton("Account & Settings")

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Create Your Story. Bring It to Life.",
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun StudioButton(title: String) {
    Button(
        onClick = { },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .height(55.dp)
    ) {
        Text(text = title, fontSize = 16.sp)
    }
}
