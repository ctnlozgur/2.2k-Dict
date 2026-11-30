package com.lexilock.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lexilock.app.R
import com.lexilock.app.data.WordRepository
import com.lexilock.app.model.WordFormat
import com.lexilock.app.model.WordItem
import com.lexilock.app.ui.theme.*

@Composable
fun MainScreen(
    repository: WordRepository,
    onToggleService: (Boolean) -> Unit,
    onSimulateNextWord: () -> WordItem
) {
    var words by remember { mutableStateOf(repository.loadAllWords()) }
    var currentWord by remember { mutableStateOf(repository.getCurrentWord()) }
    var selectedLevels by remember { mutableStateOf(repository.getSelectedLevels()) }
    var serviceEnabled by remember { mutableStateOf(repository.isServiceEnabled()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredWords = remember(words, selectedLevels, searchQuery) {
        words.filter { item ->
            item.level in selectedLevels && (
                searchQuery.isBlank() ||
                item.word.contains(searchQuery, ignoreCase = true) ||
                item.tr.contains(searchQuery, ignoreCase = true)
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBg, GlassCard)))
            .statusBarsPadding()
    ) {
        val isTablet = maxWidth >= 700.dp

        if (isTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(modifier = Modifier.weight(0.45f)) {
                    HeaderSection(serviceEnabled) { enabled ->
                        serviceEnabled = enabled
                        repository.setServiceEnabled(enabled)
                        onToggleService(enabled)
                    }
                    Spacer(Modifier.height(16.dp))
                    FeaturedLockCard(
                        item = currentWord,
                        onNextClick = {
                            currentWord = onSimulateNextWord()
                            words = repository.loadAllWords()
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                    LevelFilterRow(selectedLevels) { updated ->
                        selectedLevels = updated
                        repository.setSelectedLevels(updated)
                    }
                    Spacer(Modifier.height(12.dp))
                    WidgetSizeInfo()
                }
                Column(modifier = Modifier.weight(0.55f)) {
                    SearchField(searchQuery) { searchQuery = it }
                    Spacer(Modifier.height(12.dp))
                    WordList(filteredWords) { clicked ->
                        currentWord = clicked
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    HeaderSection(serviceEnabled) { enabled ->
                        serviceEnabled = enabled
                        repository.setServiceEnabled(enabled)
                        onToggleService(enabled)
                    }
                }
                item {
                    FeaturedLockCard(
                        item = currentWord,
                        onNextClick = {
                            currentWord = onSimulateNextWord()
                            words = repository.loadAllWords()
                        }
                    )
                }
                item {
                    LevelFilterRow(selectedLevels) { updated ->
                        selectedLevels = updated
                        repository.setSelectedLevels(updated)
                    }
                }
                item {
                    WidgetSizeInfo()
                }
                item {
                    SearchField(searchQuery) { searchQuery = it }
                }
                items(filteredWords, key = { it.id }) { item ->
                    CompactWordRow(item) { currentWord = item }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(serviceEnabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.dog_logo),
                contentDescription = "Dictionary",
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Dictionary",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "2200 Kelime • A1–C1 • Kilit Ekranı",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Aktif", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            Switch(checked = serviceEnabled, onCheckedChange = onToggle)
        }
    }
}

@Composable
fun FeaturedLockCard(item: WordItem, onNextClick: () -> Unit) {
    val accent = levelAccentColor(item.level)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = GlassCard,
        border = BorderStroke(1.dp, BorderSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "SEVİYE ${item.level}",
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightBg.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Görüntülenme sayısı",
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${item.seenCount} kez",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = item.word,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = WordFormat.meaning(item),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = accent
            )

            Spacer(Modifier.height(10.dp))
            Text(
                text = "🔊 " + WordFormat.pronunciationTr(item),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = "🔊 " + WordFormat.pronunciationEn(item),
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Okunuş Detayları",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            for (line in WordFormat.detailsTr(item)) {
                Text(text = "• " + line, fontSize = 13.sp, color = TextSecondary)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Pronunciation Details",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            for (line in WordFormat.detailsEn(item)) {
                Text(text = "• " + line, fontSize = 13.sp, color = TextSecondary)
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = BorderSlate)
            Spacer(Modifier.height(14.dp))

            Text(
                text = "\"${item.exampleEn}\"",
                fontSize = 15.sp,
                fontStyle = FontStyle.Italic,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.exampleTr,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onNextClick,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MidnightBg)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Yeni Kelimeye Geç (Ekran Kilidi Simülasyonu)",
                    color = MidnightBg,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LevelFilterRow(selected: Set<String>, onChanged: (Set<String>) -> Unit) {
    val levels = listOf("A1", "A2", "B1", "B2", "C1")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        levels.forEach { lvl ->
            val active = lvl in selected
            val accent = levelAccentColor(lvl)
            FilterChip(
                selected = active,
                onClick = {
                    val next = if (active && selected.size > 1) selected - lvl else selected + lvl
                    onChanged(next)
                },
                label = { Text(lvl, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 13.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor = MidnightBg
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WidgetSizeInfo() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassCard.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, BorderSlate.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Widget Boyutları",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Ana ekrana uzun bas → Widget'lar → Dictionary: 2x1, 2x2, 4x2 veya 4x4 seç. Ekledikten sonra widget'ı basılı tutup köşelerinden sürükleyerek istediğin boyuta getirebilirsin; içerik boyuta göre otomatik değişir.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("2200 kelime içinde ara...", color = TextSecondary) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun WordList(items: List<WordItem>, onSelect: (WordItem) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.id }) { item ->
            CompactWordRow(item) { onSelect(item) }
        }
    }
}

@Composable
private fun CompactWordRow(item: WordItem, onClick: () -> Unit) {
    val accent = levelAccentColor(item.level)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = GlassCard.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, BorderSlate.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.level,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.word,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Text(text = WordFormat.meaning(item), color = TextSecondary, fontSize = 13.sp)
                Text(text = "🔊 " + item.readTr, color = TextSecondary, fontSize = 12.sp)
            }
            Text(
                text = "👁 ${item.seenCount}x",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
