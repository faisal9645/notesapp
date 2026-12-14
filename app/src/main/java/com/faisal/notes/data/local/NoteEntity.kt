package com.faisal.notes.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

@JsonClass(generateAdapter = true)
data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isDone: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "notes",
    indices = [
        Index(
            value = ["isDeleted", "isArchived", "isPinned", "updatedAt"],
            name = "index_notes_active_pinned_updatedAt"
        ),
        Index(value = ["reminderTime"], name = "index_notes_reminderTime"),
        Index(value = ["isDirty"], name = "index_notes_isDirty")
    ]
)
data class NoteEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String = "",
    val category: String = DEFAULT_CATEGORY,
    val colorHex: String = DEFAULT_COLOR_HEX,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isLocked: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val checklistJson: String = "[]",
    val tagsJson: String = "[]",
    val reminderTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDirty: Boolean = true
) {
    fun hasActiveReminder(now: Long = System.currentTimeMillis()): Boolean =
        !isDeleted && reminderTime != null && reminderTime > now

    fun isReminderPast(now: Long = System.currentTimeMillis()): Boolean =
        !isDeleted && reminderTime != null && reminderTime <= now

    fun getChecklist(): List<ChecklistItem> {
        if (checklistJson.isBlank() || checklistJson == "[]") return emptyList()
        return try {
            val array = JSONArray(checklistJson)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val itemText = obj.optString("text", "")
                    val itemId = obj.optString("id")
                        .takeUnless { obj.isNull("id") || it.isBlank() }
                        ?: UUID.nameUUIDFromBytes("$id:$i:$itemText".toByteArray(Charsets.UTF_8)).toString()
                    add(
                        ChecklistItem(
                            id = itemId,
                            text = itemText,
                            isDone = obj.optBoolean("isDone", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getTags(): List<String> {
        if (tagsJson.isBlank() || tagsJson == "[]") return emptyList()
        return try {
            val array = JSONArray(tagsJson)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val raw = array.optString(i, "").trim()
                    if (raw.isNotEmpty()) add(raw)
                }
            }.distinctBy { it.lowercase() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "title" to title.take(MAX_TITLE_LENGTH),
        "content" to content.take(MAX_CONTENT_LENGTH),
        "category" to category.take(MAX_CATEGORY_LENGTH),
        "colorHex" to normalizeColorHex(colorHex),
        "isPinned" to isPinned,
        "isArchived" to isArchived,
        "isLocked" to isLocked,
        "isDeleted" to isDeleted,
        "deletedAt" to deletedAt,
        "checklistJson" to checklistJson.take(MAX_CHECKLIST_JSON_LENGTH),
        "tagsJson" to tagsJson.take(MAX_TAGS_JSON_LENGTH),
        "reminderTime" to reminderTime,
        "createdAt" to createdAt.coerceAtLeast(0L),
        "updatedAt" to updatedAt.coerceAtLeast(0L)
    )

    companion object {
        const val DEFAULT_CATEGORY = "Personal"
        const val DEFAULT_COLOR_HEX = "#FFFFFF"
        const val TRASH_RETENTION_MS = 30L * 24L * 60L * 60L * 1000L

        const val MAX_ID_LENGTH = 128
        const val MAX_TITLE_LENGTH = 500
        const val MAX_CONTENT_LENGTH = 100_000
        const val MAX_CATEGORY_LENGTH = 64
        const val MAX_CHECKLIST_JSON_LENGTH = 100_000
        const val MAX_TAGS_JSON_LENGTH = 8_192

        private val HEX_COLOR_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

        fun normalizeColorHex(raw: String?): String {
            val cleaned = raw?.trim()?.uppercase().orEmpty()
            return if (HEX_COLOR_REGEX.matches(cleaned)) cleaned else DEFAULT_COLOR_HEX
        }

        fun encodeChecklist(items: List<ChecklistItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("text", item.text)
                obj.put("isDone", item.isDone)
                array.put(obj)
            }
            return array.toString()
        }

        fun encodeTags(tags: List<String>): String {
            val array = JSONArray()
            val seen = HashSet<String>()
            tags.forEach { raw ->
                val clean = raw.trim().removePrefix("#").trim()
                if (clean.isNotEmpty() && seen.add(clean.lowercase())) {
                    array.put(clean.take(32))
                }
            }
            return array.toString()
        }

        fun fromFirestoreMap(docId: String, map: Map<String, Any?>): NoteEntity? {
            val id = (map["id"] as? String)?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_ID_LENGTH }
                ?: docId.takeIf { it.isNotBlank() && it.length <= MAX_ID_LENGTH }
                ?: return null
            val title = (map["title"] as? String).orEmpty().take(MAX_TITLE_LENGTH)
            val content = (map["content"] as? String).orEmpty().take(MAX_CONTENT_LENGTH)
            val category = (map["category"] as? String)?.takeIf { it.isNotBlank() }?.take(MAX_CATEGORY_LENGTH)
                ?: DEFAULT_CATEGORY
            val colorHex = normalizeColorHex(map["colorHex"] as? String)
            val isPinned = map["isPinned"] as? Boolean ?: false
            val isArchived = map["isArchived"] as? Boolean ?: false
            val isLocked = map["isLocked"] as? Boolean ?: false
            val isDeleted = map["isDeleted"] as? Boolean ?: false
            val deletedAt = (map["deletedAt"] as? Number)?.toLong()?.takeIf { it >= 0L }
            val checklistJson = (map["checklistJson"] as? String)?.take(MAX_CHECKLIST_JSON_LENGTH) ?: "[]"
            val tagsJson = (map["tagsJson"] as? String)?.take(MAX_TAGS_JSON_LENGTH) ?: "[]"
            val reminderTime = (map["reminderTime"] as? Number)?.toLong()?.takeIf { it >= 0L }
            val createdAt = (map["createdAt"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
            val updatedAt = (map["updatedAt"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: createdAt

            return NoteEntity(
                id = id,
                title = title,
                content = content,
                category = category,
                colorHex = colorHex,
                isPinned = isPinned,
                isArchived = isArchived,
                isLocked = isLocked,
                isDeleted = isDeleted,
                deletedAt = deletedAt,
                checklistJson = checklistJson,
                tagsJson = tagsJson,
                reminderTime = reminderTime,
                createdAt = createdAt,
                updatedAt = updatedAt,
                isDirty = false
            )
        }
    }
}
