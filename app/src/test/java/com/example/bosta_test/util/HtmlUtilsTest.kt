package com.example.bosta_test.util

import org.junit.Test
import org.junit.Assert.assertEquals

class HtmlUtilsTest {

    @Test
    fun `stripHtml should remove simple HTML tags`() {
        // Given
        val htmlString = "<p>This is a paragraph</p>"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("This is a paragraph", result)
    }

    @Test
    fun `stripHtml should remove nested HTML tags`() {
        // Given
        val htmlString = "<div><p>Nested <strong>bold</strong> text</p></div>"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("Nested bold text", result)
    }

    @Test
    fun `stripHtml should replace HTML entities`() {
        // Given
        val htmlString = "Tom &amp; Jerry &lt;cartoon&gt; &quot;show&quot;"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("Tom & Jerry <cartoon> \"show\"", result)
    }

    @Test
    fun `stripHtml should handle text without HTML`() {
        // Given
        val plainText = "This is just plain text"

        // When
        val result = plainText.stripHtml()

        // Then
        assertEquals("This is just plain text", result)
    }
}