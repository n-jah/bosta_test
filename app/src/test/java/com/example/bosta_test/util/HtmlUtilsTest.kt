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
    fun `stripHtml should handle self-closing tags`() {
        // Given
        val htmlString = "Line 1<br/>Line 2<hr/>"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("Line 1Line 2", result)
    }

    @Test
    fun `stripHtml should replace HTML entities`() {
        // Given
        val htmlString = "Tom &amp; Jerry &lt;cartoon&gt; &quot;show&quot; &#39;rocks&#39;"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("Tom & Jerry <cartoon> \"show\" 'rocks'", result)
    }

    @Test
    fun `stripHtml should replace non-breaking spaces`() {
        // Given
        val htmlString = "Word1&nbsp;Word2&nbsp;&nbsp;Word3"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("Word1 Word2  Word3", result)
    }

    @Test
    fun `stripHtml should handle complex HTML with entities`() {
        // Given
        val htmlString = "<p>This &amp; that <strong>&lt;game&gt;</strong> is &quot;awesome&quot;!</p>"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("This & that <game> is \"awesome\"!", result)
    }

    @Test
    fun `stripHtml should handle empty tags`() {
        // Given
        val htmlString = "<div></div><p></p><span></span>"

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("", result)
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

    @Test
    fun `stripHtml should trim whitespace`() {
        // Given
        val htmlString = "  <p>  Content with spaces  </p>  "

        // When
        val result = htmlString.stripHtml()

        // Then
        assertEquals("Content with spaces", result)
    }

    @Test
    fun `stripHtml should handle malformed HTML gracefully`() {
        // Given
        val malformedHtml = "<p>Unclosed paragraph <div>Nested without closing"

        // When
        val result = malformedHtml.stripHtml()

        // Then
        assertEquals("Unclosed paragraph Nested without closing", result)
    }

    @Test
    fun `stripHtml should handle HTML attributes`() {
        // Given
        val htmlWithAttributes = "<p class='test' id='para'>Content</p><a href='#'>Link</a>"

        // When
        val result = htmlWithAttributes.stripHtml()

        // Then
        assertEquals("ContentLink", result)
    }

    @Test
    fun `stripHtml should handle empty string`() {
        // Given
        val emptyString = ""

        // When
        val result = emptyString.stripHtml()

        // Then
        assertEquals("", result)
    }
}