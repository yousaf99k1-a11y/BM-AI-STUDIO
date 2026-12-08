package com.bm.aistudio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

data class StoryStepCard(
    val stepNumber: Int,
    val title: String,
    val scene: String,
    val dialogue: String,
    val imageRef: String?
)

data class StudioCharacterCard(
    val name: String,
    val roleType: String,
    val visualStyle: String
)

private data class SubscriptionTier(
    val name: String,
    val pricePkr: Int,
    val dailyLimit: Int,
    val bonusCredits: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0E1022)
                ) {
                    BmAiStudioScreen()
                }
            }
        }
    }
}

@Composable
fun BmAiStudioScreen() {
    // Apne payment numbers yahan likhein (pin/password kabhi na likhein)
    val easypaisaAccount = "03XX-XXXXXXX (Your Name)"
    val jazzcashAccount = "03XX-XXXXXXX (Your Name)"
    val raastIdAccount = "03XX-XXXXXXX / Raast ID"
    val meezanBankAccount = "Meezan Bank - Account / IBAN"
    val nayapayAccount = "03XX-XXXXXXX (NayaPay)"

    val plans = remember {
        listOf(
            SubscriptionTier("Basic", 999, 10, 150),
            SubscriptionTier("Standard", 2499, 25, 400),
            SubscriptionTier("Premium", 4999, 60, 1000)
        )
    }

    var isUrduText by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    var storyPrompt by remember { mutableStateOf("") }
    var targetSteps by remember { mutableIntStateOf(10) }
    var pickedImageLabel by remember { mutableStateOf<String?>(null) }
    var noticeText by remember { mutableStateOf<String?>(null) }

    var activePlanName by remember { mutableStateOf("Free Plan") }
    var isFreeUserMode by remember { mutableStateOf(false) }
    var baseDailyCap by remember { mutableIntStateOf(5) }
    var customExtraDailyLimit by remember { mutableIntStateOf(0) }
    var storiesCreatedToday by remember { mutableIntStateOf(0) }

    val effectiveDailyCap = baseDailyCap + customExtraDailyLimit

    var selectedPlan by remember { mutableStateOf(plans.first()) }
    var selectedMethod by remember { mutableStateOf("Easypaisa") }
    var trxIdInput by remember { mutableStateOf("") }
    var paymentStatusMsg by remember { mutableStateOf<String?>(null) }

    var adminPinInput by remember { mutableStateOf("") }
    var isAdminUnlocked by remember { mutableStateOf(false) }
    var customLimitAddInput by remember { mutableStateOf("10") }
    var customCreditsAddInput by remember { mutableStateOf("100") }

    var stepsList by remember { mutableStateOf<List<StoryStepCard>>(emptyList()) }
    var currentStep by remember { mutableIntStateOf(0) }

    var charName by remember { mutableStateOf("") }
    var charType by remember { mutableStateOf("") }
    var charLook by remember { mutableStateOf("") }
    var characters by remember {
        mutableStateOf(
            listOf(
                StudioCharacterCard("Sheru", "Animal / Hero", "Golden coat, blue scarf, expressive eyes"),
                StudioCharacterCard("Ali", "Boy", "School jacket, backpack, friendly look")
            )
        )
    }

    var credits by remember { mutableIntStateOf(270) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                storyPrompt = if (storyPrompt.isBlank()) spoken else "$storyPrompt$spoken"
                noticeText = null
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedImageLabel = uri.lastPathSegment?.substringAfterLast('/') ?: "image_ref.jpg"
            noticeText = null
        }
    }

    fun makeStep(stepNum: Int, topic: String, cast: String, imgName: String?): StoryStepCard {
        val imgSuffix = if (imgName != null) " | Image: $imgName" else ""
        return if (isUrduText) {
            StoryStepCard(
                stepNumber = stepNum,
                title = "مرحلہ $stepNum از $targetSteps —$topic",
                scene = "سین: کردار ($cast) مرحلہ $stepNum میں حرکت اور ایکشن کرتے ہیں$imgSuffix۔",
                dialogue = "ڈائیلاگ: \"$topic کے مرحلہ $stepNum میں ہم اپنا اگلا قدم اٹھاتے ہیں۔\"",
                imageRef = imgName
            )
        } else {
            StoryStepCard(
                stepNumber = stepNum,
                title = "Step $stepNum of $targetSteps —$topic",
                scene = "Scene: Characters ($cast) move and act in Step $stepNum$imgSuffix.",
                dialogue = "Dialogue: \"In Step $stepNum of$topic, let's continue our adventure.\"",
                imageRef = imgName
            )
        }
    }

    val headerGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF1D4ED8), Color(0xFF7E22CE))
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerGradient)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BM AI STUDIO",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Cartoon, Story, Voice & Video Studio",
                            color = Color(0xFFE0E7FF),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EnglishPillButton(
                            label = "English",
                            selected = !isUrduText,
                            onClick = { isUrduText = false }
                        )
                        EnglishPillButton(
                            label = "Urdu Text",
                            selected = isUrduText,
                            onClick = { isUrduText = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Credits: $credits",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    val modeBadge = if (!isFreeUserMode) {
                        "Owner Mode: Unlimited"
                    } else {
                        "$activePlanName: $storiesCreatedToday/$effectiveDailyCap Today"
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = modeBadge,
                            color = Color(0xFFE0E7FF),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF161933))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioNavButton("Story & Steps", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
            StudioNavButton("Characters", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
            StudioNavButton("Plans & Pay", selectedTab == 2, Modifier.weight(1f)) { selectedTab = 2 }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(14.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            StudioDiagramBanner()
                        }

                        item {
                            StudioCardBox {
                                OutlinedTextField(
                                    value = storyPrompt,
                                    onValueChange = { storyPrompt = it },
                                    label = { Text("Story Idea or Voice Prompt", color = Color(0xFFCBD5E1)) },
                                    placeholder = { Text("Example: Golden Sheru cartoon adventure", color = Color(0xFF94A3B8)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF60A5FA),
                                        unfocusedBorderColor = Color(0xFF475569)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(
                                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                                )
                                                putExtra(
                                                    RecognizerIntent.EXTRA_LANGUAGE,
                                                    if (isUrduText) "ur-PK" else Locale.ENGLISH.toLanguageTag()
                                                )
                                            }
                                            runCatching {
                                                voiceLauncher.launch(intent)
                                            }.onFailure {
                                                noticeText = "Voice input not available on this device."
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Voice Input")
                                    }

                                    Button(
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E40AF)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Pick Image")
                                    }
                                }

                                if (pickedImageLabel != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Selected Image: $pickedImageLabel",
                                        color = Color(0xFF93C5FD),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                if (noticeText != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = noticeText!!,
                                        color = Color(0xFFFBBF24),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Total Steps: $targetSteps",
                                    color = Color(0xFFE2E8F0),
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(
                                    modifier = Modifier.padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(10, 20, 30).forEach { count ->
                                        Button(
                                            onClick = { targetSteps = count },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (targetSteps == count) Color(0xFF7E22CE) else Color(0xFF262B4D)
                                            )
                                        ) {
                                            Text("$count Steps")
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (isFreeUserMode && storiesCreatedToday >= effectiveDailyCap) {
                                            noticeText = "Daily limit ($effectiveDailyCap/day) reached. Upgrade plan or boost limit in Plans & Pay."
                                            return@Button
                                        }
                                        val topic = storyPrompt.trim().ifBlank { "New Cartoon Story" }
                                        val cast = characters.joinToString(", ") { it.name }.ifBlank { "Main Cast" }
                                        currentStep = 1
                                        stepsList = listOf(
                                            makeStep(
                                                stepNum = 1,
                                                topic = topic,
                                                cast = cast,
                                                imgName = pickedImageLabel
                                            )
                                        )
                                        storiesCreatedToday += 1
                                        noticeText = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("GO / RUN STORY", fontWeight = FontWeight.Bold)
                                }

                                if (stepsList.isNotEmpty() && currentStep < targetSteps) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            val next = currentStep + 1
                                            currentStep = next
                                            val topic = storyPrompt.trim().ifBlank { "New Cartoon Story" }
                                            val cast = characters.joinToString(", ") { it.name }.ifBlank { "Main Cast" }
                                            stepsList = stepsList + makeStep(
                                                stepNum = next,
                                                topic = topic,
                                                cast = cast,
                                                imgName = pickedImageLabel
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Next Step (${currentStep + 1}/$targetSteps)", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        items(stepsList) { step ->
                            StudioCardBox {
                                Text(
                                    text = step.title,
                                    color = Color(0xFFC084FC),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = step.scene,
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = step.dialogue,
                                    color = Color(0xFF93C5FD),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            StudioCardBox {
                                Text(
                                    text = "Cartoon Character Studio",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = charName,
                                    onValueChange = { charName = it },
                                    label = { Text("Character Name", color = Color(0xFFCBD5E1)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFFA855F7),
                                        unfocusedBorderColor = Color(0xFF475569)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = charType,
                                    onValueChange = { charType = it },
                                    label = { Text("Type (Boy, Girl, Kid, Animal, Fantasy)", color = Color(0xFFCBD5E1)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFFA855F7),
                                        unfocusedBorderColor = Color(0xFF475569)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = charLook,
                                    onValueChange = { charLook = it },
                                    label = { Text("Face, Outfit & Look", color = Color(0xFFCBD5E1)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFFA855F7),
                                        unfocusedBorderColor = Color(0xFF475569)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (charName.isNotBlank()) {
                                            characters = characters + StudioCharacterCard(
                                                name = charName.trim(),
                                                roleType = charType.trim().ifBlank { "Character" },
                                                visualStyle = charLook.trim().ifBlank { "Cartoon Style" }
                                            )
                                            charName = ""
                                            charType = ""
                                            charLook = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Character", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(characters) { c ->
                            StudioCardBox {
                                Text(
                                    text = "${c.name} (${c.roleType})",
                                    color = Color(0xFF93C5FD),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = c.visualStyle, color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.
