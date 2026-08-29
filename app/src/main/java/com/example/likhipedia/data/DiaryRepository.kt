package com.example.likhipedia.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class DiaryRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "likhipedia_diary",
        Context.MODE_PRIVATE
    )

    private val entriesKey = "entries"

    fun getEntries(): List<DiaryEntry> {

        val jsonString = preferences.getString(
            entriesKey,
            "[]"
        ) ?: "[]"

        val jsonArray = JSONArray(jsonString)

        val entries = mutableListOf<DiaryEntry>()

        for (i in 0 until jsonArray.length()) {

            val item = jsonArray.getJSONObject(i)

            entries.add(
                DiaryEntry(
                    id = item.optLong("id"),
                    date = item.optString("date"),
                    title = item.optString("title"),
                    content = item.optString("content"),
                    isFavorite = item.optBoolean("isFavorite"),
                    isNight = item.optBoolean("isNight")
                )
            )
        }

        return entries.sortedByDescending {
            it.id
        }
    }

    fun addEntry(entry: DiaryEntry) {

        val entries = getEntries().toMutableList()

        entries.add(entry)

        saveEntries(entries)
    }

    fun updateEntry(entry: DiaryEntry) {

        val entries = getEntries().toMutableList()

        val index = entries.indexOfFirst {
            it.id == entry.id
        }

        if (index != -1) {

            entries[index] = entry

            saveEntries(entries)
        }
    }

    fun deleteEntry(entryId: Long) {

        val entries = getEntries()
            .filterNot {
                it.id == entryId
            }

        saveEntries(entries)
    }

    fun toggleFavorite(entryId: Long) {

        val entries = getEntries().map {

            if (it.id == entryId) {

                it.copy(
                    isFavorite = !it.isFavorite
                )

            } else {
                it
            }
        }

        saveEntries(entries)
    }

    private fun saveEntries(
        entries: List<DiaryEntry>
    ) {

        val jsonArray = JSONArray()

        entries.forEach { entry ->

            val jsonObject = JSONObject()

            jsonObject.put(
                "id",
                entry.id
            )

            jsonObject.put(
                "date",
                entry.date
            )

            jsonObject.put(
                "title",
                entry.title
            )

            jsonObject.put(
                "content",
                entry.content
            )

            jsonObject.put(
                "isFavorite",
                entry.isFavorite
            )

            jsonObject.put(
                "isNight",
                entry.isNight
            )

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString(
                entriesKey,
                jsonArray.toString()
            )
            .apply()
    }
}