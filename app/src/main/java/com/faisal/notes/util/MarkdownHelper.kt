package com.faisal.notes.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

/**
 * Lightweight, allocation-safe Markdown renderer & inline formatting helpers
 * for Note Editor preview mode and search match highlighting.
 */
object MarkdownHelper {
    private val HEADING_REGEX = Regex("^(#{1,3})\\s+(.+)$")
    private val INLINE_REGEX = Regex("(\\*\\*[^*]+\\*\\*|\\*[^*]+\\*|`[^`]+`|~~[^~]+~~)")

    fun renderMarkdown(
        raw: String,
        accentColor: Color,
        mutedColor: Color,
        codeBackground: Color
    ): AnnotatedString = buildAnnotatedString {
        if (raw.isEmpty()) return@buildAnnotatedString
        val lines = raw.split('\n')
        lines.forEachIndexed { index, line ->
            val trimmed = line.trimStart()
            when {
                trimmed == "---" || trimmed == "***" -> {
                    pushStyle(SpanStyle(color = mutedColor.copy(alpha = 0.5f), letterSpacing = 2.sp))
                    append("────────────────────")
                    pop()
                }
                HEADING_REGEX.matches(trimmed) -> {
                    val match = HEADING_REGEX.find(trimmed)!!
                    val level = match.groupValues[1].length
                    val text = match.groupValues[2]
                    val size = when (level) {
                        1 -> 21.sp
                        2 -> 18.sp
                        else -> 16.sp
                    }
                    pushStyle(SpanStyle(fontSize = size, fontWeight = FontWeight.Bold, color = accentColor))
                    appendInline(text, mutedColor, codeBackground)
                    pop()
                }
                trimmed.startsWith("> ") -> {
                    pushStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold))
                    append("▍ ")
                    pop()
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = mutedColor))
                    appendInline(trimmed.removePrefix("> "), mutedColor, codeBackground)
                    pop()
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                    pushStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold))
                    append("•  ")
                    pop()
                    appendInline(trimmed.substring(2), mutedColor, codeBackground)
                }
                else -> appendInline(line, mutedColor, codeBackground)
            }
            if (index < lines.lastIndex) append('\n')
        }
    }

    private fun AnnotatedString.Builder.appendInline(
        text: String,
        mutedColor: Color,
        codeBackground: Color
    ) {
        var cursor = 0
        for (match in INLINE_REGEX.findAll(text)) {
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            val token = match.value
            when {
                token.startsWith("**") && token.endsWith("**") && token.length > 4 -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(token.substring(2, token.length - 2))
                    pop()
                }
                token.startsWith("~~") && token.endsWith("~~") && token.length > 4 -> {
                    pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = mutedColor))
                    append(token.substring(2, token.length - 2))
                    pop()
                }
                token.startsWith("`") && token.endsWith("`") && token.length > 2 -> {
                    pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBackground))
                    append(" ${token.substring(1, token.length - 1)} ")
                    pop()
                }
                token.startsWith("*") && token.endsWith("*") && token.length > 2 -> {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(token.substring(1, token.length - 1))
                    pop()
                }
                else -> append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) append(text.substring(cursor))
    }

    fun highlightQuery(
        text: String,
        query: String,
        highlightBg: Color,
        highlightText: Color
    ): AnnotatedString = buildAnnotatedString {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty() || text.isEmpty()) {
            append(text)
            return@buildAnnotatedString
        }
        val lowerText = text.lowercase()
        val lowerQuery = cleanQuery.lowercase()
        var start = 0
        while (start < text.length) {
            val found = lowerText.indexOf(lowerQuery, start)
            if (found < 0) {
                append(text.substring(start))
                break
            }
            if (found > start) append(text.substring(start, found))
            pushStyle(SpanStyle(background = highlightBg, color = highlightText, fontWeight = FontWeight.SemiBold))
            append(text.substring(found, found + cleanQuery.length))
            pop()
            start = found + cleanQuery.length
        }
    }

    fun wrapSelection(text: String, start: Int, end: Int, marker: String): Pair<String, IntRange> {
        val safeStart = start.coerceIn(0, text.length)
        val safeEnd = end.coerceIn(safeStart, text.length)
        val selected = text.substring(safeStart, safeEnd)
        val replacement = "$marker$selected$marker"
        val updated = text.replaceRange(safeStart, safeEnd, replacement)
        val newCursorStart = safeStart + marker.length
        val newCursorEnd = newCursorStart + selected.length
        return updated to (newCursorStart..newCursorEnd)
    }

    fun insertLinePrefix(text: String, cursor: Int, prefix: String): Pair<String, Int> {
        val safeCursor = cursor.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', (safeCursor - 1).coerceAtLeast(0))
            .let { if (safeCursor == 0 || it < 0) 0 else it + 1 }
        val updated = text.substring(0, lineStart) + prefix + text.substring(lineStart)
        return updated to (safeCursor + prefix.length)
    }

    fun plainPreview(raw: String): String =
        raw.replace(Regex("^#{1,3}\\s+", RegexOption.MULTILINE), "")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("~~([^~]+)~~"), "$1")
            .replace(Regex("`([^`]+)`"), "$1")
            .trim()
}
