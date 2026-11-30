package com.lexilock.app.data

import android.content.Context
import com.lexilock.app.model.WordItem
import org.json.JSONArray

class WordRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("lexilock_prefs", Context.MODE_PRIVATE)

    private fun baseWords(): List<WordItem> {
        cache?.let { return it }
        val raw = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        val arr = JSONArray(raw)
        val result = ArrayList<WordItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result.add(
                WordItem(
                    id = obj.getInt("id"),
                    level = obj.getString("level"),
                    word = obj.getString("word"),
                    tr = obj.getString("tr"),
                    exampleEn = obj.getString("example_en"),
                    exampleTr = obj.getString("example_tr"),
                    ipa = obj.optString("ipa", ""),
                    readTr = obj.optString("read_tr", ""),
                    readEn = obj.optString("read_en", ""),
                    stress = obj.optInt("stress", 1)
                )
            )
        }
        cache = result
        return result
    }

    fun loadAllWords(): List<WordItem> {
        return baseWords().map { it.copy(seenCount = prefs.getInt("seen_${it.id}", 0)) }
    }

    fun getSelectedLevels(): Set<String> {
        return prefs.getStringSet("selected_levels", ALL_LEVELS) ?: ALL_LEVELS
    }

    fun setSelectedLevels(levels: Set<String>) {
        val safe = levels.ifEmpty { setOf("A1") }
        prefs.edit().putStringSet("selected_levels", safe).apply()
    }

    fun isServiceEnabled(): Boolean = prefs.getBoolean("service_enabled", true)

    fun setServiceEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("service_enabled", enabled).apply()
    }

    fun getCurrentWord(): WordItem {
        val all = loadAllWords()
        val currentId = prefs.getInt("current_word_id", 1)
        return all.firstOrNull { it.id == currentId } ?: all.first()
    }

    fun advanceToNextWord(): WordItem {
        val activeLevels = getSelectedLevels()
        val currentId = prefs.getInt("current_word_id", -1)
        val all = loadAllWords()
        val candidates = all.filter { it.level in activeLevels }
        val pool = candidates.ifEmpty { all }

        val minSeen = pool.minOf { it.seenCount }
        val leastSeenPool = pool.filter { it.seenCount == minSeen && it.id != currentId }
            .ifEmpty { pool.filter { it.id != currentId } }
            .ifEmpty { pool }

        val chosen = leastSeenPool.random()
        val updatedCount = chosen.seenCount + 1

        prefs.edit()
            .putInt("seen_${chosen.id}", updatedCount)
            .putInt("current_word_id", chosen.id)
            .apply()

        return chosen.copy(seenCount = updatedCount)
    }

    fun resetAllCounters() {
        val editor = prefs.edit()
        for (item in baseWords()) {
            editor.remove("seen_${item.id}")
        }
        editor.apply()
    }

    companion object {
        const val ASSET_NAME = "words_2200.json"
        val ALL_LEVELS: Set<String> = setOf("A1", "A2", "B1", "B2", "C1")

        @Volatile
        private var cache: List<WordItem>? = null
    }
}
