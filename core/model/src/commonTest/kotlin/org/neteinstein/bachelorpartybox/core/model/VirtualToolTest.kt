package org.neteinstein.bachelorpartybox.core.model

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VirtualToolTest {
    private val portugueseOnly =
        VirtualTool("t", "T", "d", "https://example.org/", "🧾", "Someone", setOf(AppLanguage.PT))

    @Test
    fun aPageIsForeignOnlyToLanguagesItIsNotWrittenIn() {
        assertTrue(portugueseOnly.isForeignTo(AppLanguage.EN))
        assertFalse(portugueseOnly.isForeignTo(AppLanguage.PT))
    }
}
