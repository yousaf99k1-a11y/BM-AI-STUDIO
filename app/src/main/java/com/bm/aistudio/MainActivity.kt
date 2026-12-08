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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

data class StoryStepItem(
    val storyIndex: Int,
    val stepNumber: Int,
    val stepTitle: String,
    val scenePlan: String,
    val dialogueLine: String,
    val imageRefName: String?
)

data class StudioCharItem(
    val name: String,
    val roleType: String,
    val visualStyle: String
)

private data class UiStrings(
    val studioTitle: String,
    val subtitle: String,
    val creditsLabel: String,
    val tabStory: String,
    val tabChars: String,
    val tabPlans: String,
    val promptLabel: String,
    val promptHint: String,
    val voiceBtn: String,
    val pickImageBtn: String,
    val selectedImagePrefix: String,
    val dailyCountLabel: String,
    val oneStoryBtn: String,
    val twoStoriesBtn: String,
    val partsPerStoryLabel: String,
    val generateBtn: String,
    val nextStepBtn: String,
    val stepLabel: String,
    val sceneLabel: String,
    val dialogueLabel: String,
    val charSectionTitle: String,
    val charNameLabel: String,
    val charRoleLabel: String,
    val charStyleLabel: String,
    val saveCharBtn: String,
    val voiceNotSupported: String
)

private fun stringsFor(isUrdu: Boolean): UiStrings {
    return if (isUrdu) {
        UiStrings(
            studioTitle = "BM AI STUDIO",
            subtitle = "کارٹون، کہانی، آواز اور ویڈیو اسٹوڈیو",
            creditsLabel = "کریڈٹس",
            tabStory = "کہانی اور سین",
            tabChars = "کردار",
            tabPlans = "پیکیجز اور API",
            promptLabel = "اپنی کارٹون کہانی لکھیں یا بولیں",
            promptHint = "مثال: جنگل میں شیرُو اور دوست کا نیا ایڈونچر",
            voiceBtn = "وائس (بول کر بتائیں)",
            pickImageBtn = "تصویر منتخب کریں",
            selectedImagePrefix = "منتخب تصویر:",
            dailyCountLabel = "روزانہ کہانیوں کی تعداد:",
            oneStoryBtn = "روزانہ 1 کہانی",
            twoStoriesBtn = "روزانہ 2 کہانیاں",
            partsPerStoryLabel = "حصوں کی تعداد:",
            generateBtn = "کہانی اور پہلا مرحلہ تیار کریں",
            nextStepBtn = "اگلا اسٹیپ (Next Step)",
            stepLabel = "اسٹیپ",
            sceneLabel = "سین اور حرکت",
            dialogueLabel = "ڈائیلاگ",
            charSectionTitle = "کارٹون کردار اسٹوڈیو",
            charNameLabel = "کردار کا نام",
            charRoleLabel = "قسم (لڑکا، لڑکی، بچہ، جانور، خیالی)",
            charStyleLabel = "چہرہ، لباس اور شکل",
            saveCharBtn = "کردار محفوظ کریں",
            voiceNotSupported = "اس ڈیوائس پر وائس ان پٹ دستیاب نہیں، آپ ٹیکسٹ لکھ سکتے ہیں۔"
        )
    } else {
        UiStrings(
            studioTitle = "BM AI STUDIO",
            subtitle = "Cartoon, Story, Voice & Video Studio",
            creditsLabel = "Credits",
            tabStory = "Story & Steps",
            tabChars = "Characters",
            tabPlans = "Plans & API",
            promptLabel = "Write or speak your cartoon story idea",
            promptHint = "Example: Sheru and Ali's forest adventure cartoon",
            voiceBtn = "Voice Input",
            pickImageBtn = "Pick Image",
            selectedImagePrefix = "Selected Image:",
            dailyCountLabel = "Daily stories count:",
            oneStoryBtn = "1 Story / Day",
            twoStoriesBtn = "2 Stories / Day",
            partsPerStoryLabel = "Steps / Parts:",
            generateBtn = "Create Story & Step 1",
            nextStepBtn = "Next Step",
            stepLabel = "Step",
            sceneLabel = "Scene & Action",
            dialogueLabel = "Dialogue",
            charSectionTitle = "Cartoon Character Studio",
            charNameLabel = "Character Name",
            charRoleLabel = "Type (Boy, Girl, Kid, Animal, Fantasy)",
            charStyleLabel = "Face, Outfit & Look",
            saveCharBtn = "Save Character",
            voiceNotSupported = "Voice input is not supported on this device; please type your story."
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0E1022)
                ) {
                    BmAiStudioMain()
                }
            }
        }
    }
}

@Composable
fun BmAiStudioMain() {
    val context = LocalContext.current

    // First launch defaults to English; user can toggle to Urdu anytime
    var isUrdu by remember { mutableStateOf(false) }
    val s = remember(isUrdu) { stringsFor(isUrdu) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var storyIdea by remember { mutableStateOf("") }
    var dailyStoriesCount by remember { mutableIntStateOf(1) }
    var targetStepsCount by remember { mutableIntStateOf(10) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var pickedImageLabel by remember { mutableStateOf<String?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    var activeSteps by remember { mutableStateOf<List<StoryStepItem>>(emptyList()) }
    var currentStepCursor by remember { mutableIntStateOf(1) }

    var charName by remember { mutableStateOf("") }
    var charRole by remember { mutableStateOf("") }
    var charLook by remember { mutableStateOf("") }
    var characters by remember {
        mutableStateOf(
            listOf(
                StudioCharItem("Sheru", "Animal / Hero", "Golden coat, blue scarf, expressive eyes"),
                StudioCharItem("Ali", "Boy", "School jacket, backpack, friendly look")
            )
        )
    }

    var credits by remember { mutableIntStateOf(270) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == ActivityResultContracts.StartActivityForResult().let { Activity.RESULT_OK }) {
            val spokenList = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val bestMatch = spokenList?.firstOrNull()
            if (!bestMatch.isNullOrBlank()) {
                storyIdea = if (storyIdea.isBlank()) bestMatch else "$storyIdea $bestMatch"
                statusNotice = null
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedImageUri = uri
            val lastSeg = uri.lastPathSegment?.substringAfterLast('/') ?: "cartoon_ref.jpg"
            pickedImageLabel = lastSeg
            statusNotice = null
        }
    }

    fun buildStepItem(
        storyNum: Int,
        stepNum: Int,
        baseIdea: String,
        castNames: String,
        imgName: String?
    ): StoryStepItem {
        val imgPart = if (imgName != null) " | Ref: $imgName" else ""
        return if (isUrdu) {
            StoryStepItem(
                storyIndex = storyNum,
                stepNumber = stepNum,
                stepTitle = "کہانی $storyNum — ${s.stepLabel} $stepNum از $targetStepsCount: $baseIdea",
                scenePlan = "${s.sceneLabel}: کردار ($castNames) کہانی کے ${s.stepLabel} $stepNum میں حرکت اور ایکشن کرتے ہیں$imgPart۔",
                dialogueLine = "${s.dialogueLabel}: \"$baseIdea کے ${s.stepLabel} $stepNum میں ہم اپنا اگلا مشن مکمل کریں گے۔\"",
                imageRefName = imgName
            )
        } else {
            StoryStepItem(
                storyIndex = storyNum,
                stepNumber = stepNum,
                stepTitle = "Story $storyNum — ${s.stepLabel} $stepNum of $targetStepsCount: $baseIdea",
                scenePlan = "${s.sceneLabel}: Characters ($castNames) move and act in ${s.stepLabel} $stepNum$imgPart.",
                dialogueLine = "${s.dialogueLabel}: \"In ${s.stepLabel} $stepNum of $baseIdea, let's take our next step forward.\"",
                imageRefName = imgName
            )
        }
    }

    val headerGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF1D4ED8), Color(0xFF7E22CE))
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header + Language Switcher (English default, Urdu toggle)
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
                            text = s.studioTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = s.subtitle,
                            color = Color(0xFFE0E7FF),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LangPill(
                            label = "English",
                            active = !isUrdu,
                            onClick = { isUrdu = false }
                        )
                        LangPill(
                            label = "اردو",
                            active = isUrdu,
                            onClick = { isUrdu = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${s.creditsLabel}: $credits",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Navigation Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF161933))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioTabChip(s.tabStory, selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
            StudioTabChip(s.tabChars, selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
            StudioTabChip(s.tabPlans, selectedTab == 2, Modifier.weight(1f)) { selectedTab = 2 }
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
                            StudioPanelCard {
                                OutlinedTextField(
                                    value = storyIdea,
                                    onValueChange = { storyIdea = it },
                                    label = { Text(s.promptLabel, color = Color(0xFFCBD5E1)) },
                                    placeholder = { Text(s.promptHint, color = Color(0xFF94A3B8)) },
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

                                // Voice input & Image picker buttons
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
                                                    if (isUrdu) "ur-PK" else Locale.ENGLISH.toLanguageTag()
                                                )
                                            }
                                            runCatching {
                                                voiceLauncher.launch(intent)
                                            }.onFailure {
                                                statusNotice = s.voiceNotSupported
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(s.voiceBtn)
                                    }

                                    Button(
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E40AF)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(s.pickImageBtn)
                                    }
                                }

                                if (pickedImageLabel != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${s.selectedImagePrefix} $pickedImageLabel",
                                        color = Color(0xFF93C5FD),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                if (statusNotice != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = statusNotice!!,
                                        color = Color(0xFFFBBF24),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Daily stories count (1 or 2 stories per day)
                                Text(
                                    text = s.dailyCountLabel,
                                    color = Color(0xFFE2E8F0),
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(
                                    modifier = Modifier.padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { dailyStoriesCount = 1 },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (dailyStoriesCount == 1) Color(0xFF2563EB) else Color(0xFF262B4D)
                                        )
                                    ) {
                                        Text(s.oneStoryBtn)
                                    }
                                    Button(
                                        onClick = { dailyStoriesCount = 2 },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (dailyStoriesCount == 2) Color(0xFF2563EB) else Color(0xFF262B4D)
                                        )
                                    ) {
                                        Text(s.twoStoriesBtn)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Parts / Steps selector
                                Text(
                                    text = "${s.partsPerStoryLabel} $targetStepsCount",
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
                                            onClick = { targetStepsCount = count },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (targetStepsCount == count) Color(0xFF7E22CE) else Color(0xFF262B4D)
                                            )
                                        ) {
                                            Text("$count")
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        val cleanIdea = storyIdea.trim().ifBlank {
                                            if (isUrdu) "نئی کارٹون مہم" else "New Cartoon Adventure"
                                        }
                                        val cast = characters.joinToString(", ") { it.name }.ifBlank {
                                            if (isUrdu) "مرکزی کردار" else "Main Cast"
                                        }
                                        currentStepCursor = 1
                                        activeSteps = (1..dailyStoriesCount).map { storyIdx ->
                                            buildStepItem(
                                                storyNum = storyIdx,
                                                stepNum = 1,
                                                baseIdea = cleanIdea,
                                                castNames = cast,
                                                imgName = pickedImageLabel
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(s.generateBtn, fontWeight = FontWeight.Bold)
                                }

                                if (activeSteps.isNotEmpty() && currentStepCursor < targetStepsCount) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            val nextStep = currentStepCursor + 1
                                            currentStepCursor = nextStep
                                            val cleanIdea = storyIdea.trim().ifBlank {
                                                if (isUrdu) "نئی کارٹون مہم" else "New Cartoon Adventure"
                                            }
                                            val cast = characters.joinToString(", ") { it.name }.ifBlank {
                                                if (isUrdu) "مرکزی کردار" else "Main Cast"
                                            }
                                            val appended = (1..dailyStoriesCount).map { storyIdx ->
                                                buildStepItem(
                                                    storyNum = storyIdx,
                                                    stepNum = nextStep,
                                                    baseIdea = cleanIdea,
                                                    castNames = cast,
                                                    imgName = pickedImageLabel
                                                )
                                            }
                                            activeSteps = activeSteps + appended
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${s.nextStepBtn} (${currentStepCursor + 1}/$targetStepsCount)", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        items(activeSteps) { item ->
                            StudioPanelCard {
                                Text(
                                    text = item.stepTitle,
                                    color = Color(0xFFC084FC),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.scenePlan,
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.dialogueLine,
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
                            StudioPanelCard {
                                Text(
                                    text = s.charSectionTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = charName,
                                    onValueChange = { charName = it },
                                    label = { Text(s.charNameLabel, color = Color(0xFFCBD5E1)) },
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
                                    value = charRole,
                                    onValueChange = { charRole = it },
                                    label = { Text(s.charRoleLabel, color = Color(0xFFCBD5E1)) },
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
                                    label = { Text(s.charStyleLabel, color = Color(0xFFCBD5E1)) },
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
                                            characters = characters + StudioCharItem(
                                                name = charName.trim(),
                                                roleType = charRole.trim().ifBlank { if (isUrdu) "کردار" else "Character" },
                                                visualStyle = charLook.trim().ifBlank { if (isUrdu) "کارٹون اسٹائل" else "Cartoon Style" }
                                            )
                                            charName = ""
                                            charRole = ""
                                            charLook = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(s.saveCharBtn, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(characters) { c ->
                            StudioPanelCard {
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            StudioPanelCard {
                                Text(
                                    text = if (isUrdu) "پیکیجز، ادائیگیاں اور AI APIs" else "Plans, Payments & AI APIs",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isUrdu) {
                                        "• پیکیجز: Free, Basic, Standard, Premium (ماہانہ / سالانہ)\n• پاکستان ادائیگی: Easypaisa, JazzCash, Raast ID, Meezan Bank, NayaPay\n• کہانی، تصویر، آواز، لپ سنک اور ویڈیو رینڈرنگ کے لیے AI APIs مرحلہ وار منسلک ہوں گی"
                                    } else {
                                        "• Plans: Free, Basic, Standard, Premium (Monthly / Yearly)\n• Pakistan Payments: Easypaisa, JazzCash, Raast ID, Meezan Bank, NayaPay\n• Story, Image, Voice, Lip-Sync & Video APIs connect in upcoming phases"
                                    },
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { credits += 50 },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (isUrdu) "ٹیسٹ کریڈٹس شامل کریں (+50)" else "Add Test Credits (+50)")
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
private fun LangPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                color = if (active) Color.White else Color.Black.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color(0xFF1E1B4B) else Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun StudioTabChip(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) Color(0xFF2563EB) else Color(0xFF222746),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) Color.White else Color(0xFFCBD5E1),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun StudioPanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171B36)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}
