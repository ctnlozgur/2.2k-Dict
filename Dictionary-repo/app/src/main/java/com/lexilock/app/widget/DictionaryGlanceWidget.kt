package com.lexilock.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lexilock.app.MainActivity
import com.lexilock.app.data.WordRepository
import com.lexilock.app.model.WordFormat
import com.lexilock.app.model.WordItem

/**
 * Tek bir tasarım, widget'ın gerçek boyutuna göre kendini uyarlar.
 * 2x1, 2x2, 4x2 ve 4x4 olarak eklenebilir; ekleme sonrası sürükleyerek serbestçe yeniden boyutlandırılır.
 */
open class DictionaryGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val word = WordRepository(context).getCurrentWord()
        provideContent {
            WidgetBody(word)
        }
    }
}

class DictionaryWidget2x1 : DictionaryGlanceWidget()
class DictionaryWidget2x2 : DictionaryGlanceWidget()
class DictionaryWidget4x2 : DictionaryGlanceWidget()
class DictionaryWidget4x4 : DictionaryGlanceWidget()

class DictionaryWidget2x1Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DictionaryWidget2x1()
}

class DictionaryWidget2x2Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DictionaryWidget2x2()
}

class DictionaryWidget4x2Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DictionaryWidget4x2()
}

class DictionaryWidget4x4Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DictionaryWidget4x4()
}

object WidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        DictionaryWidget2x1().updateAll(context)
        DictionaryWidget2x2().updateAll(context)
        DictionaryWidget4x2().updateAll(context)
        DictionaryWidget4x4().updateAll(context)
    }
}

private fun levelColor(level: String): Color = when (level) {
    "A1" -> Color(0xFF10B981)
    "A2" -> Color(0xFF06B6D4)
    "B1" -> Color(0xFF6366F1)
    "B2" -> Color(0xFFF59E0B)
    else -> Color(0xFFF43F5E)
}

private fun txt(color: Color, size: Int, bold: Boolean = false): TextStyle = TextStyle(
    color = ColorProvider(color),
    fontSize = size.sp,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
)

@Composable
private fun WidgetBody(item: WordItem) {
    val size = LocalSize.current
    val accent = levelColor(item.level)
    val white = Color(0xFFF8FAFC)
    val soft = Color(0xFFCBD5E1)
    val muted = Color(0xFF94A3B8)

    val compact = size.height < 85.dp
    val big = size.height >= 200.dp
    val wide = size.width >= 200.dp

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xE60F172A)))
            .cornerRadius(20.dp)
            .padding(if (compact) 8.dp else 14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        if (compact) {
            // 2x1: sadece kelime + anlam + kısa okunuş
            Column(modifier = GlanceModifier.fillMaxSize()) {
                Text(text = item.word, maxLines = 1, style = txt(white, 16, true))
                Text(text = WordFormat.meaning(item), maxLines = 1, style = txt(accent, 12, true))
                Text(text = item.readTr, maxLines = 1, style = txt(muted, 10))
            }
        } else if (!wide && !big) {
            // 2x2
            Column(modifier = GlanceModifier.fillMaxSize()) {
                Text(text = item.level, style = txt(accent, 11, true))
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(text = item.word, maxLines = 1, style = txt(white, 20, true))
                Text(text = "🔊 " + item.readTr, maxLines = 1, style = txt(soft, 12))
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(text = WordFormat.meaning(item), maxLines = 2, style = txt(accent, 14, true))
            }
        } else if (!big) {
            // 4x2
            Column(modifier = GlanceModifier.fillMaxSize()) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = item.level, style = txt(accent, 11, true))
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(text = "👁 " + item.seenCount + "x", style = txt(muted, 11))
                }
                Text(text = item.word, maxLines = 1, style = txt(white, 22, true))
                Text(
                    text = "🔊 " + item.readTr + "   " + item.ipa,
                    maxLines = 1,
                    style = txt(soft, 12)
                )
                Text(text = WordFormat.meaning(item), maxLines = 1, style = txt(accent, 14, true))
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(text = "\"" + item.exampleEn + "\"", maxLines = 2, style = txt(muted, 11))
            }
        } else {
            // 4x4 ve daha büyük: tüm detaylar
            Column(modifier = GlanceModifier.fillMaxSize()) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "SEVİYE " + item.level, style = txt(accent, 12, true))
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(text = "👁 " + item.seenCount + "x", style = txt(muted, 12))
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text(text = item.word, maxLines = 1, style = txt(white, 30, true))
                Text(text = WordFormat.meaning(item), maxLines = 2, style = txt(accent, 18, true))
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(text = WordFormat.pronunciationTr(item), maxLines = 2, style = txt(white, 13))
                Text(text = WordFormat.pronunciationEn(item), maxLines = 1, style = txt(soft, 12))
                Spacer(modifier = GlanceModifier.height(6.dp))
                for (line in WordFormat.detailsTr(item)) {
                    Text(text = "• " + line, maxLines = 1, style = txt(muted, 11))
                }
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(text = "\"" + item.exampleEn + "\"", maxLines = 3, style = txt(white, 13))
                Text(text = item.exampleTr, maxLines = 3, style = txt(muted, 12))
            }
        }
    }
}
