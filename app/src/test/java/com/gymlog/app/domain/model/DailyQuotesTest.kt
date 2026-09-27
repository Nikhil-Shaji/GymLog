package com.gymlog.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuotesTest {

    @Test
    fun quoteListSizeIsBetween30And50() {
        assertTrue("Quote count should be at least 30", DailyQuotes.quotes.size >= 30)
        assertTrue("Quote count should be at most 50", DailyQuotes.quotes.size <= 50)
    }

    @Test
    fun allQuotesAreNonBlankAndMeaningful() {
        for (quote in DailyQuotes.quotes) {
            assertFalse("Quote should not be blank", quote.isBlank())
            assertTrue("Quote should have sufficient length", quote.length >= 10)
        }
    }

    @Test
    fun quotesAreDeterministicForSameDayOfYear() {
        val day100QuoteA = DailyQuotes.getDailyQuote(100)
        val day100QuoteB = DailyQuotes.getDailyQuote(100)
        assertEquals("Same day of year must always yield the exact same quote", day100QuoteA, day100QuoteB)
    }

    @Test
    fun quotesVaryAcrossConsecutiveDays() {
        val day100Quote = DailyQuotes.getDailyQuote(100)
        val day101Quote = DailyQuotes.getDailyQuote(101)
        assertNotEquals("Consecutive days should yield different quotes", day100Quote, day101Quote)
    }
}
