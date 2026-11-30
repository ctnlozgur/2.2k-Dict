package com.lexilock.app.model

import java.util.Locale

object WordFormat {
    private val trLocale: Locale = Locale.forLanguageTag("tr-TR")
    const val ARROW = "↔️"

    /** Türkçe karşılığın ilk harfini büyük yapar (i -> İ dahil). */
    fun capFirst(text: String): String {
        if (text.isEmpty()) return text
        return text.substring(0, 1).uppercase(trLocale) + text.substring(1)
    }

    fun englishUpper(word: String): String = word.uppercase(Locale.ROOT)

    fun meaning(item: WordItem): String = capFirst(item.tr)

    /** Örnek: TIME ↔️ Zaman, vakit */
    fun headline(item: WordItem): String =
        englishUpper(item.word) + "  " + ARROW + "  " + meaning(item)

    fun pronunciationTr(item: WordItem): String =
        "Okunuş: \"" + item.readTr + "\"  " + item.ipa

    fun pronunciationEn(item: WordItem): String =
        "Pronunciation: \"" + item.readEn + "\""

    private val ordinalsTr = listOf(
        "İlk", "İkinci", "Üçüncü", "Dördüncü", "Beşinci", "Altıncı", "Yedinci", "Sekizinci"
    )
    private val ordinalsEn = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th")

    fun detailsTr(item: WordItem): List<String> {
        val parts = item.readTr.split("-")
        val lines = ArrayList<String>()
        if (parts.size <= 1) {
            lines.add("Tek hece (" + item.readTr + "): kelime tek parça okunur.")
        } else {
            for (index in parts.indices) {
                val ordinal = if (index < ordinalsTr.size) ordinalsTr[index] else (index + 1).toString() + "."
                val note = if (index + 1 == item.stress) "vurgu bu hecededir" else "kısa ve vurgusuz okunur"
                lines.add(ordinal + " hece (" + parts[index] + "): " + note)
            }
        }
        lines.add("Anlamı: " + meaning(item))
        return lines
    }

    fun detailsEn(item: WordItem): List<String> {
        val parts = item.readEn.split("-")
        val lines = ArrayList<String>()
        if (parts.size <= 1) {
            lines.add("One syllable (" + item.readEn + "): said in one go.")
        } else {
            for (index in parts.indices) {
                val ordinal = if (index < ordinalsEn.size) ordinalsEn[index] else (index + 1).toString() + "th"
                val note = if (index + 1 == item.stress) "stressed syllable" else "short and unstressed"
                lines.add("Syllable " + ordinal + " (" + parts[index] + "): " + note)
            }
        }
        return lines
    }
}
