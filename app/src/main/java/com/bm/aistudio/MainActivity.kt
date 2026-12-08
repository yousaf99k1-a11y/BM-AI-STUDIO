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

data class StoryPart(
    val partNumber: Int,
    val title: String,
    val sceneDescription: String,
    val dialogue: String
)

data class StudioCharacter(
    val name: String,
    val roleType: String,
    val outfitAndLook: String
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
                    BmAiStudioApp()
                }
            }
        }
    }
}

@Composable
fun BmAiStudioApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedLanguage by remember { mutableStateOf("اردو") }
    var storyPrompt by remember { mutableStateOf("") }
    var partsCount by remember { mutableIntStateOf(10) }
    var generatedParts by remember { mutableStateOf<List<StoryPart>>(emptyList()) }

    var charName by remember { mutableStateOf("") }
    var charType by remember { mutableStateOf("کردار") }
    var charLook by remember { mutableStateOf("") }
    var characters by remember {
        mutableStateOf(
            listOf(
                StudioCharacter("شیرُو", "جانور / ہیرو", "چمکدار سنہری کھال، نیلا اسکارف، پرجوش انداز"),
                StudioCharacter("علی", "لڑکا", "اسکول جیکٹ، بیگ، ذہین اور دوستانہ چہرہ")
            )
        )
    }

    var credits by remember { mutableIntStateOf(120) }

    val headerGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF1D4ED8), Color(0xFF7E22CE))
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // ٹاپ ہیڈر
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerGradient)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BM AI STUDIO",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Story • Character • Video Workspace",
                        color = Color(0xFFE0E7FF),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Credits: $credits",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // نیویگیشن بٹن
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF161933))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioNavChip("Story & Scenes", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
            StudioNavChip("Characters", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
            StudioNavChip("Plans & API", selectedTab == 2, Modifier.weight(1f)) { selectedTab = 2 }
        }

        // مواد کا حصہ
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
                            StudioCard {
                                Text(
                                    text = "AI Story & Scene Builder",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // زبان کا انتخاب
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("اردو", "ہندی", "English").forEach { lang ->
                                        FilterChip(
                                            selected = selectedLanguage == lang,
                                            onClick = { selectedLanguage = lang },
                                            label = { Text(lang) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = storyPrompt,
                                    onValueChange = { storyPrompt = it },
                                    label = { Text("اپنی کہانی یا خیال لکھیں", color = Color(0xFFCBD5E1)) },
                                    placeholder = { Text("مثال: جنگل میں ایک سمجھدار شیرُو اور دوست کی کہانی", color = Color(0xFF94A3B8)) },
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
                                Text(
                                    text = "حصوں کی تعداد: $partsCount حصے",
                                    color = Color(0xFFE2E8F0),
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    modifier = Modifier.padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(10, 20, 30).forEach { count ->
                                        Button(
                                            onClick = { partsCount = count },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (partsCount == count) Color(0xFF7E22CE) else Color(0xFF262B4D)
                                            )
                                        ) {
                                            Text("$count حصے")
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val cleanTopic = if (storyPrompt.isBlank()) "نئی ایڈونچر کہانی" else storyPrompt.trim()
                                        val mainCast = characters.joinToString(", ") { it.name }.ifBlank { "مرکزی کردار" }
                                        generatedParts = (1..partsCount).map { idx ->
                                            StoryPart(
                                                partNumber = idx,
                                                title = "حصہ $idx از $partsCount — $cleanTopic",
                                                sceneDescription = "زبان: $selectedLanguage | کردار: $mainCast | سین $idx میں حرکت، بیک گراؤنڈ اور ایکشن ترتیب دیا گیا۔",
                                                dialogue = "ڈائیلاگ $idx: \"$cleanTopic کے اس مرحلے میں ہم اگلا قدم اٹھاتے ہیں۔\""
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("کہانی، سین اور ڈائیلاگ تیار کریں", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (generatedParts.isNotEmpty()) {
                            item {
                                Text(
                                    text = "تیار شدہ حصے (${generatedParts.size})",
                                    color = Color(0xFF93C5FD),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            items(generatedParts) { part ->
                                StudioCard {
                                    Text(
                                        text = part.title,
                                        color = Color(0xFFC084FC),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = part.sceneDescription, color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = part.dialogue, color = Color(0xFF93C5FD), style = MaterialTheme.typography.bodySmall)
                                }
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
                            StudioCard {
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
                                    label = { Text("کردار کا نام", color = Color(0xFFCBD5E1)) },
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
                                    label = { Text("قسم (لڑکا، لڑکی، بچہ، جانور، خیالی)", color = Color(0xFFCBD5E1)) },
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
                                    label = { Text("چہرہ، لباس اور شکل", color = Color(0xFFCBD5E1)) },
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
                                            characters = characters + StudioCharacter(
                                                name = charName.trim(),
                                                roleType = charType.trim().ifBlank { "کردار" },
                                                outfitAndLook = charLook.trim().ifBlank { "معیاری کارٹون انداز" }
                                            )
                                            charName = ""
                                            charLook = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("کردار محفوظ کریں", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(characters) { person ->
                            StudioCard {
                                Text(
                                    text = "${person.name} (${person.roleType})",
                                    color = Color(0xFF93C5FD),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = person.outfitAndLook, color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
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
                            StudioCard {
                                Text(
                                    text = "Plans, Credits & API Status",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "• Free / Basic / Standard / Premium پیکیجز کا نظام تیار ہو رہا ہے\n• پاکستان ادائیگی کے طریقے: Easypaisa, JazzCash, Raast ID, Meezan Bank, NayaPay\n• اگلے مرحلے میں Story, Voice, Image اور Video APIs جوڑی جائیں گی",
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { credits += 50 },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("ٹیسٹ کریڈٹس شامل کریں (+50)")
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
fun StudioNavChip(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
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
fun StudioCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171B36)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}
