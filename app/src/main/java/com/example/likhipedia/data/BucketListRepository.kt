package com.example.likhipedia.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class BucketListRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "likhipedia_bucket_list",
        Context.MODE_PRIVATE
    )

    private val itemsKey = "bucket_items"

    fun getItems(): List<BucketListItem> {

        val jsonString = preferences.getString(
            itemsKey,
            "[]"
        ) ?: "[]"

        val jsonArray = JSONArray(jsonString)

        val items = mutableListOf<BucketListItem>()

        for (i in 0 until jsonArray.length()) {

            val item = jsonArray.getJSONObject(i)

            items.add(
                BucketListItem(
                    id = item.optLong("id"),
                    title = item.optString("title"),
                    description = item.optString("description"),
                    isCompleted = item.optBoolean("isCompleted"),
                    completedDate = item.optString(
                        "completedDate",
                        null
                    ),
                    completedTime = item.optString(
                        "completedTime",
                        null
                    ),
                    completionNote = item.optString(
                        "completionNote"
                    ),
                    isFavorite = item.optBoolean(
                        "isFavorite"
                    )
                )
            )
        }

        return items
    }

    fun addItem(item: BucketListItem) {

        val items = getItems().toMutableList()

        items.add(item)

        saveItems(items)
    }

    fun updateItem(item: BucketListItem) {

        val items = getItems().toMutableList()

        val index = items.indexOfFirst {
            it.id == item.id
        }

        if (index != -1) {
            items[index] = item
            saveItems(items)
        }
    }

    fun deleteItem(itemId: Long) {

        val items = getItems()
            .filterNot {
                it.id == itemId
            }

        saveItems(items)
    }

    fun toggleFavorite(itemId: Long) {

        val items = getItems().map {

            if (it.id == itemId) {
                it.copy(
                    isFavorite = !it.isFavorite
                )
            } else {
                it
            }
        }

        saveItems(items)
    }

    fun completeItem(
        itemId: Long,
        date: String,
        time: String,
        note: String
    ) {

        val items = getItems().map {

            if (it.id == itemId) {

                it.copy(
                    isCompleted = true,
                    completedDate = date,
                    completedTime = time,
                    completionNote = note
                )

            } else {
                it
            }
        }

        saveItems(items)
    }

    private fun saveItems(
        items: List<BucketListItem>
    ) {

        val jsonArray = JSONArray()

        items.forEach { item ->

            val jsonObject = JSONObject()

            jsonObject.put("id", item.id)
            jsonObject.put("title", item.title)
            jsonObject.put(
                "description",
                item.description
            )
            jsonObject.put(
                "isCompleted",
                item.isCompleted
            )
            jsonObject.put(
                "completedDate",
                item.completedDate
            )
            jsonObject.put(
                "completedTime",
                item.completedTime
            )
            jsonObject.put(
                "completionNote",
                item.completionNote
            )
            jsonObject.put(
                "isFavorite",
                item.isFavorite
            )

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString(
                itemsKey,
                jsonArray.toString()
            )
            .apply()
    }
}