package com.bm.aistudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class StoryStepCard(
    val stepNumber: Int,
    val title: String,
    val scene: String,
    val dialogue: String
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
    // اپنے پیمنٹ نمبرز بعد میں یہاں اپڈیٹ کر سکتے ہیں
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
    var imageRefNote by remember { mutableStateOf("") }
    var targetSteps by remember { mutableIntStateOf(10) }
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

    fun makeStep(stepNum: Int, topic: String, cast: String, imgNote: String): StoryStepCard {
        val imgSuffix = if (imgNote.isNotBlank()) " | Image Ref: $imgNote" else ""
        return if (isUrduText) {
            StoryStepCard(
                stepNumber = stepNum,
                title = "مرحلہ $stepNum از $targetSteps — $topic",
                scene = "سین: کردار ($cast) مرحلہ $stepNum میں حرکت اور ایکشن کرتے ہیں$imgSuffix۔",
                dialogue = "ڈائیلاگ: \"$topic کے مرحلہ $stepNum میں ہم اپنا اگلا قدم اٹھاتے ہیں۔\""
            )
        } else {
            StoryStepCard(
                stepNumber = stepNum,
                title = "Step $stepNum of $targetSteps — $topic",
                scene = "Scene: Characters ($cast) move and act in Step $stepNum$imgSuffix.",
                dialogue = "Dialogue: \"In Step $stepNum of $topic, let's continue our adventure.\""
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
                            StudioPipelineDiagram()
                        }

                        item {
                            StudioCardBox {
                                OutlinedTextField(
                                    value = storyPrompt,
                                    onValueChange = { storyPrompt = it },
                                    label = { Text("Story Idea (Type or Keyboard Mic)", color = Color(0xFFCBD5E1)) },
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

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = imageRefNote,
                                    onValueChange = { imageRefNote = it },
                                    label = { Text("Image / Scene Reference (Optional)", color = Color(0xFFCBD5E1)) },
                                    placeholder = { Text("Example: Forest river scene with Sheru", color = Color(0xFF94A3B8)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFFA855F7),
                                        unfocusedBorderColor = Color(0xFF475569)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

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
                                                imgNote = imageRefNote.trim()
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
                                                imgNote = imageRefNote.trim()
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

                        items(characters) { character ->
                            StudioCardBox {
                                Text(
                                    text = "${character.name} (${character.roleType})",
                                    color = Color(0xFFC084FC),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = character.visualStyle,
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            StudioCardBox {
                                Text(
                                    text = "Subscription Plans",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                plans.forEach { plan ->
                                    val isSelected = selectedPlan == plan
                                    Surface(
                                        color = if (isSelected) Color(0xFF282F59) else Color(0xFF171B36),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable { selectedPlan = plan }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "${plan.name} — PKR ${plan.pricePkr}",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${plan.dailyLimit}/day + ${plan.bonusCredits} Credits",
                                                    color = Color(0xFF93C5FD),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            if (isSelected) {
                                                Text("Selected", color = Color(0xFFC084FC), fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            StudioCardBox {
                                Text(
                                    text = "Payment Methods & Verification",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Easypaisa: $easypaisaAccount", color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                                Text("JazzCash: $jazzcashAccount", color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                                Text("Raast: $raastIdAccount", color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                                Text("Meezan Bank: $meezanBankAccount", color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                                Text("NayaPay: $nayapayAccount", color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)

                                Spacer(modifier = Modifier.height(8.dp))

                                val methods = listOf("Easypaisa", "JazzCash", "Raast", "Meezan Bank", "NayaPay")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    methods.take(3).forEach { m ->
                                        Button(
                                            onClick = { selectedMethod = m },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (selectedMethod == m) Color(0xFF2563EB) else Color(0xFF262B4D)
                                            ),
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                                        ) {
                                            Text(m, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    methods.drop(3).forEach { m ->
                                        Button(
                                            onClick = { selectedMethod = m },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (selectedMethod == m) Color(0xFF2563EB) else Color(0xFF262B4D)
                                            ),
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                                        ) {
                                            Text(m, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = trxIdInput,
                                    onValueChange = { trxIdInput = it },
                                    label = { Text("Transaction ID (Trx ID)", color = Color(0xFFCBD5E1)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF60A5FA),
                                        unfocusedBorderColor = Color(0xFF475569)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        if (trxIdInput.isBlank()) {
                                            paymentStatusMsg = "Please enter Transaction ID first."
                                        } else {
                                            activePlanName = selectedPlan.name
                                            baseDailyCap = selectedPlan.dailyLimit
                                            credits += selectedPlan.bonusCredits
                                            paymentStatusMsg = "Submitted via $selectedMethod (Trx: ${trxIdInput.trim()}). ${selectedPlan.name} activated!"
                                            trxIdInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Activate Selected Plan", fontWeight = FontWeight.Bold)
                                }

                                if (paymentStatusMsg != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(paymentStatusMsg!!, color = Color(0xFF4ADE80), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        item {
                            StudioCardBox {
                                Text(
                                    text = "Owner / Mode Controls",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { isFreeUserMode = false },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (!isFreeUserMode) Color(0xFF2563EB) else Color(0xFF262B4D)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Owner Mode")
                                    }
                                    Button(
                                        onClick = { isFreeUserMode = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isFreeUserMode) Color(0xFF7E22CE) else Color(0xFF262B4D)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("User Limit Mode")
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = adminPinInput,
                                    onValueChange = { adminPinInput = it },
                                    label = { Text("Admin PIN (Demo: 1234)", color = Color(0xFFCBD5E1)) },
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
                                Button(
                                    onClick = { isAdminUnlocked = adminPinInput.trim() == "1234" },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (isAdminUnlocked) "Admin Unlocked" else "Unlock Admin Boost")
                                }

                                if (isAdminUnlocked) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = customLimitAddInput,
                                            onValueChange = { customLimitAddInput = it },
                                            label = { Text("+Daily Cap", color = Color(0xFFCBD5E1)) },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = customCreditsAddInput,
                                            onValueChange = { customCreditsAddInput = it },
                                            label = { Text("+Credits", color = Color(0xFFCBD5E1)) },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            val addCap = customLimitAddInput.trim().toIntOrNull() ?: 0
                                            val addCred = customCreditsAddInput.trim().toIntOrNull() ?: 0
                                            customExtraDailyLimit += addCap
                                            credits += addCred
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Apply Boost", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnglishPillButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Color.White else Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF1E1B4B) else Color.White,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun StudioNavButton(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF2563EB) else Color(0xFF222746)
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(
            text = title,
            maxLines = 1,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun StudioCardBox(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = Color(0xFF171B36),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
private fun StudioPipelineDiagram() {
    StudioCardBox {
        Text(
            text = "Studio Pipeline",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Idea / Voice -> Characters -> Step Script -> Scene & Dialogue -> Voice / Video",
            color = Color(0xFF93C5FD),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
