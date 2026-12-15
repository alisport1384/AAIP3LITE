package com.aaip3.lite

import com.aaip3.lite.search.FallbackSearchProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FallbackSearchProviderTest {
    @Test
    fun noConfiguredBackendReturnsEmptyInsteadOfThrowing() {
        val provider = FallbackSearchProvider(null, null)
        assertEquals("none", provider.name)
        assertTrue(provider.search("test", 5).isEmpty())
    }
}
