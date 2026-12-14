package com.faisal.notes

import androidx.compose.ui.graphics.Color
import com.faisal.notes.util.MarkdownHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownHelperTest {
    @Test
    fun wrapSelectionAddsMarkersAndSelectsInnerText() {
        val (updated, range) = MarkdownHelper.wrapSelection("hello world", 6, 11, "**")
        assertEquals("hello **world**", updated)
        assertEquals(8..13, range)
    }

    @Test
    fun insertLinePrefixTargetsCurrentLine() {
        val (updated, cursor) = MarkdownHelper.insertLinePrefix("Line 1\nLine 2", 10, "• ")
        assertEquals("Line 1\n• Line 2", updated)
        assertEquals(12, cursor)
    }

    @Test
    fun plainPreviewStripsMarkdownTokens() {
        assertEquals("Title\nBold and struck", MarkdownHelper.plainPreview("## Title\n**Bold** and ~~struck~~"))
    }

    @Test
    fun highlightQueryCreatesSpansForMatches() {
        val result = MarkdownHelper.highlightQuery("Notes app notes", "notes", Color.Yellow, Color.Black)
        assertEquals("Notes app notes", result.text)
        assertTrue(result.spanStyles.size == 2)
    }
}
