package com.faisal.notes.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NotesSortOrder(val label: String) {
    RECENT("Recently modified"),
    CREATED("Date created"),
    ALPHABETICAL("Alphabetical (A–Z)"),
    CATEGORY("Category"),
    REMINDER("Reminder time")
}

enum class NotesFontStyle(val label: String) {
    ROUNDED("Rounded"),
    SANS("Clean Sans"),
    SERIF("Editorial Serif")
}

enum class NotesFontSize(val label: String, val bodySp: Float) {
    COMPACT("Compact", 14f),
    DEFAULT("Default", 16f),
    LARGE("Large", 18f)
}

enum class ThemeMode(val label: String, val code: Int) {
    AUTO("System", 0),
    LIGHT("Light", 1),
    DARK("Dark", 2),
    AMOLED("Pure Black", 3);

    companion object {
        fun fromCode(code: Int): ThemeMode = entries.firstOrNull { it.code == code } ?: AUTO
    }
}

class NotesPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(ThemeMode.fromCode(prefs.getInt(KEY_THEME_MODE, 0)))
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _accentThemeId = MutableStateFlow(prefs.getString(KEY_ACCENT_THEME, "royal") ?: "royal")
    val accentThemeId: StateFlow<String> = _accentThemeId.asStateFlow()

    private val _fontStyle = MutableStateFlow(
        runCatching { NotesFontStyle.valueOf(prefs.getString(KEY_FONT_STYLE, NotesFontStyle.ROUNDED.name)!!) }
            .getOrDefault(NotesFontStyle.ROUNDED)
    )
    val fontStyle: StateFlow<NotesFontStyle> = _fontStyle.asStateFlow()

    private val _fontSize = MutableStateFlow(
        runCatching { NotesFontSize.valueOf(prefs.getString(KEY_FONT_SIZE, NotesFontSize.DEFAULT.name)!!) }
            .getOrDefault(NotesFontSize.DEFAULT)
    )
    val fontSize: StateFlow<NotesFontSize> = _fontSize.asStateFlow()

    private val _isGridView = MutableStateFlow(prefs.getBoolean(KEY_GRID_VIEW, true))
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val _sortOrder = MutableStateFlow(
        runCatching { NotesSortOrder.valueOf(prefs.getString(KEY_SORT_ORDER, NotesSortOrder.RECENT.name)!!) }
            .getOrDefault(NotesSortOrder.RECENT)
    )
    val sortOrder: StateFlow<NotesSortOrder> = _sortOrder.asStateFlow()

    private val _compactCards = MutableStateFlow(prefs.getBoolean(KEY_COMPACT_CARDS, false))
    val compactCards: StateFlow<Boolean> = _compactCards.asStateFlow()

    private val _moveDoneToBottom = MutableStateFlow(prefs.getBoolean(KEY_MOVE_DONE_BOTTOM, true))
    val moveDoneToBottom: StateFlow<Boolean> = _moveDoneToBottom.asStateFlow()

    private val _remindersEnabled = MutableStateFlow(prefs.getBoolean(KEY_REMINDERS_ENABLED, true))
    val remindersEnabled: StateFlow<Boolean> = _remindersEnabled.asStateFlow()

    private val _appLockEnabled = MutableStateFlow(prefs.getBoolean(KEY_APP_LOCK, false))
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(prefs.getBoolean(KEY_HAPTICS, true))
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _autoSyncEnabled = MutableStateFlow(prefs.getBoolean(KEY_AUTO_SYNC, true))
    val autoSyncEnabled: StateFlow<Boolean> = _autoSyncEnabled.asStateFlow()

    private val _defaultColorHex = MutableStateFlow(prefs.getString(KEY_DEFAULT_COLOR, "#FFFFFF") ?: "#FFFFFF")
    val defaultColorHex: StateFlow<String> = _defaultColorHex.asStateFlow()

    private val _defaultCategory = MutableStateFlow(prefs.getString(KEY_DEFAULT_CATEGORY, NoteEntity.DEFAULT_CATEGORY) ?: NoteEntity.DEFAULT_CATEGORY)
    val defaultCategory: StateFlow<String> = _defaultCategory.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(prefs.getBoolean(KEY_ONBOARDING_DONE, false))
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _lastSyncedAt = MutableStateFlow(prefs.getLong(KEY_LAST_SYNCED_AT, 0L))
    val lastSyncedAt: StateFlow<Long> = _lastSyncedAt.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putInt(KEY_THEME_MODE, mode.code).apply()
        _themeMode.value = mode
    }

    fun setAccentTheme(id: String) {
        prefs.edit().putString(KEY_ACCENT_THEME, id).apply()
        _accentThemeId.value = id
    }

    fun setFontStyle(style: NotesFontStyle) {
        prefs.edit().putString(KEY_FONT_STYLE, style.name).apply()
        _fontStyle.value = style
    }

    fun setFontSize(size: NotesFontSize) {
        prefs.edit().putString(KEY_FONT_SIZE, size.name).apply()
        _fontSize.value = size
    }

    fun setGridView(isGrid: Boolean) {
        prefs.edit().putBoolean(KEY_GRID_VIEW, isGrid).apply()
        _isGridView.value = isGrid
    }

    fun setSortOrder(order: NotesSortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, order.name).apply()
        _sortOrder.value = order
    }

    fun setCompactCards(compact: Boolean) {
        prefs.edit().putBoolean(KEY_COMPACT_CARDS, compact).apply()
        _compactCards.value = compact
    }

    fun setMoveDoneToBottom(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MOVE_DONE_BOTTOM, enabled).apply()
        _moveDoneToBottom.value = enabled
    }

    fun setRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply()
        _remindersEnabled.value = enabled
    }

    fun isRemindersEnabled(): Boolean = _remindersEnabled.value

    fun setAppLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_APP_LOCK, enabled).apply()
        _appLockEnabled.value = enabled
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _hapticsEnabled.value = enabled
    }

    fun isHapticsEnabled(): Boolean = _hapticsEnabled.value

    fun setAutoSyncEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SYNC, enabled).apply()
        _autoSyncEnabled.value = enabled
    }

    fun setDefaultColorHex(hex: String) {
        val clean = NoteEntity.normalizeColorHex(hex)
        prefs.edit().putString(KEY_DEFAULT_COLOR, clean).apply()
        _defaultColorHex.value = clean
    }

    fun setDefaultCategory(category: String) {
        val clean = category.trim().ifBlank { NoteEntity.DEFAULT_CATEGORY }
        prefs.edit().putString(KEY_DEFAULT_CATEGORY, clean).apply()
        _defaultCategory.value = clean
    }

    fun setOnboardingCompleted(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
        _hasCompletedOnboarding.value = done
    }

    fun setLastSyncedAt(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_SYNCED_AT, timestamp).apply()
        _lastSyncedAt.value = timestamp
    }

    companion object {
        const val PREFS_NAME = "notes_preferences"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT_THEME = "accent_theme"
        private const val KEY_FONT_STYLE = "font_style"
        private const val KEY_FONT_SIZE = "font_size"
        private const val KEY_GRID_VIEW = "grid_view"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_COMPACT_CARDS = "compact_cards"
        private const val KEY_MOVE_DONE_BOTTOM = "move_done_bottom"
        private const val KEY_REMINDERS_ENABLED = "reminders_enabled"
        private const val KEY_APP_LOCK = "app_lock_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_AUTO_SYNC = "auto_sync_enabled"
        private const val KEY_DEFAULT_COLOR = "default_color_hex"
        private const val KEY_DEFAULT_CATEGORY = "default_category"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_LAST_SYNCED_AT = "last_synced_at"

        @Volatile
        private var INSTANCE: NotesPreferences? = null

        fun getInstance(context: Context): NotesPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotesPreferences(context).also { INSTANCE = it }
            }
        }
    }
}
