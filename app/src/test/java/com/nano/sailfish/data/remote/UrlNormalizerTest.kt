package com.nano.sailfish.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlNormalizerTest {
    @Test
    fun normalize_trimsTrailingSlash() {
        assertEquals("http://192.168.1.5:8080", UrlNormalizer.normalizeApiBaseUrl("http://192.168.1.5:8080/"))
    }

    @Test
    fun normalize_rejectsMissingScheme() {
        assertEquals("http://192.168.1.5:8080", UrlNormalizer.normalizeApiBaseUrl("192.168.1.5:8080"))
    }

    @Test
    fun normalize_acceptsHttps() {
        assertEquals("https://nano.example.com", UrlNormalizer.normalizeApiBaseUrl("https://nano.example.com"))
    }

    @Test
    fun normalize_rejectsBlank() {
        assertNull(UrlNormalizer.normalizeApiBaseUrl("   "))
    }
}