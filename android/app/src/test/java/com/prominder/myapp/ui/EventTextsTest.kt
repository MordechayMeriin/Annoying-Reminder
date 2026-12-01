package com.prominder.myapp.ui

import com.prominder.myapp.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** The chat's tap lines (stored in English for the assistant) are recognised, so they're shown in the app's language. */
class EventTextsTest {
    private val he = Locale.forLanguageTag("he")
    private fun parse(stored: String, locale: Locale = Locale.ENGLISH) = EventTexts.parse(eventText(stored), locale)

    @Test
    fun `every line the app writes is recognised`() {
        val lines = mapOf(
            "[Marked done: Taxes]" to R.string.chat_event_done,
            "[Marked done: Gym — next one scheduled]" to R.string.chat_event_done_recurring,
            "[Later: Taxes — next check-in Mon 09:00]" to R.string.chat_event_later,
            "[Cancelled: Taxes]" to R.string.chat_event_cancelled,
            "[Undone: Taxes]" to R.string.chat_event_undone,
            "[▶ 25 min: Open the form (Taxes)]" to R.string.chat_event_start,
            "[▶ Another round, 15 min: Taxes]" to R.string.chat_event_another,
            "[Stopped after 7 min: Taxes]" to R.string.chat_event_stopped_after,
            "[Stopped: Taxes]" to R.string.chat_event_stopped,
            "[Where I stopped: page 3\nline 2]" to R.string.chat_event_breadcrumb,
            "[Not now: Taxes — parked until Tue 08/12]" to R.string.chat_event_parked,
            "[Moved 2 overdue tasks to next week: A · B]" to R.plurals.chat_event_moved,
            "[Moved 1 overdue task to next week: A]" to R.plurals.chat_event_moved,
            "[Nothing overdue to move]" to R.string.chat_event_nothing_overdue,
            "[Dropped: A · B]" to R.string.chat_event_dropped,
            "[Nothing to drop]" to R.string.chat_event_nothing_to_drop,
            "[Kept: A]" to R.string.chat_event_kept,
            "[Kept]" to R.string.chat_event_kept_none,
        )
        for ((line, res) in lines) assertEquals(line, res, parse(line)?.res)
    }

    @Test
    fun `arguments come out typed, and ✓ marks a done line`() {
        val p = parse("[▶ Another round, 15 min: Taxes]")!!
        assertEquals(listOf<Any>(15, "Taxes"), p.args)
        val moved = parse("[Moved 3 overdue tasks to next week: A · B · C]")!!
        assertTrue(moved.plural)
        assertEquals(3, moved.args[0])
        assertTrue(EventTexts.isDone("[Marked done: Taxes]"))
    }

    @Test
    fun `the day is shown in the app's language`() {
        assertEquals("Mon 09:00", EventTexts.localDay("Mon 09:00", Locale.ENGLISH))
        val local = parse("[Later: Taxes — next check-in Mon 09:00]", he)!!.args[1] as String
        assertTrue(local, local.endsWith(" 09:00") && !local.startsWith("Mon"))
    }

    @Test
    fun `a chip's label (already in your language) is left as it is`() {
        assertNull(parse("[מה עכשיו?]"))
        assertNull(parse("[What now?]"))
    }
}
