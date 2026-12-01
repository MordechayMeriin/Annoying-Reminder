package com.prominder.myapp.ui

import com.prominder.myapp.R
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/**
 * A tap's line in the chat in the app's language. The line is stored in English ("[Marked done: Taxes]") because the
 * assistant and the coaching rules read it that way. Only what's shown on screen is translated, here.
 * A line this doesn't recognise (a chip's label, which is written in your language already) is shown as stored.
 */
internal object EventTexts {
    /** A string resource ([plural]: a plurals resource, with [args]' first item as its count) and its arguments. */
    data class Parsed(val res: Int, val args: List<Any> = emptyList(), val plural: Boolean = false)

    private class Rule(pattern: String, val make: (MatchResult, Locale) -> Parsed) {
        val regex = Regex(pattern, RegexOption.DOT_MATCHES_ALL)
    }

    private val RULES: List<Rule> = listOf(
        Rule("Marked done: (.+) — next one scheduled") { m, _ -> Parsed(R.string.chat_event_done_recurring, listOf(m.g(1))) },
        Rule("Marked done: (.+)") { m, _ -> Parsed(R.string.chat_event_done, listOf(m.g(1))) },
        Rule("Later: (.+) — next check-in (.+)") { m, l -> Parsed(R.string.chat_event_later, listOf(m.g(1), localDay(m.g(2), l))) },
        Rule("Cancelled: (.+)") { m, _ -> Parsed(R.string.chat_event_cancelled, listOf(m.g(1))) },
        Rule("Undone: (.+)") { m, _ -> Parsed(R.string.chat_event_undone, listOf(m.g(1))) },
        Rule("▶ Another round, (\\d+) min: (.+)") { m, _ -> Parsed(R.string.chat_event_another, listOf(m.g(1).toInt(), m.g(2))) },
        Rule("▶ (\\d+) min: (.+)") { m, _ -> Parsed(R.string.chat_event_start, listOf(m.g(1).toInt(), m.g(2))) },
        Rule("Stopped after (\\d+) min: (.+)") { m, _ -> Parsed(R.string.chat_event_stopped_after, listOf(m.g(1).toInt(), m.g(2))) },
        Rule("Stopped: (.+)") { m, _ -> Parsed(R.string.chat_event_stopped, listOf(m.g(1))) },
        Rule("Where I stopped: (.+)") { m, _ -> Parsed(R.string.chat_event_breadcrumb, listOf(m.g(1))) },
        Rule("Not now: (.+) — parked until (.+)") { m, l -> Parsed(R.string.chat_event_parked, listOf(m.g(1), localDay(m.g(2), l))) },
        Rule("Moved (\\d+) overdue tasks? to next week: (.+)") { m, _ -> Parsed(R.plurals.chat_event_moved, listOf(m.g(1).toInt(), m.g(2)), plural = true) },
        Rule("Nothing overdue to move") { _, _ -> Parsed(R.string.chat_event_nothing_overdue) },
        Rule("Dropped: (.+)") { m, _ -> Parsed(R.string.chat_event_dropped, listOf(m.g(1))) },
        Rule("Nothing to drop") { _, _ -> Parsed(R.string.chat_event_nothing_to_drop) },
        Rule("Kept: (.+)") { m, _ -> Parsed(R.string.chat_event_kept, listOf(m.g(1))) },
        Rule("Kept") { _, _ -> Parsed(R.string.chat_event_kept_none) },
    )

    private fun MatchResult.g(i: Int) = groupValues[i]

    /** [text]: the stored line without its brackets ([eventText]). Null when it's none of the app's own lines. */
    fun parse(text: String, locale: Locale): Parsed? {
        for (rule in RULES) rule.regex.matchEntire(text)?.let { return rule.make(it, locale) }
        return null
    }

    /** True for "[Marked done: …]", shown with a ✓. */
    fun isDone(content: String) = content.trimStart().startsWith("[Marked done")

    private val DAYS = DayOfWeek.values().associateBy { it.getDisplayName(TextStyle.SHORT, Locale.ENGLISH) }

    /** "Mon 05/12" or "Mon 09:00" (stored in English) with the day in [locale]. */
    internal fun localDay(s: String, locale: Locale): String {
        val day = DAYS[s.substringBefore(' ')] ?: return s
        if (locale.language == "en") return s
        return day.getDisplayName(TextStyle.SHORT, locale) + " " + s.substringAfter(' ')
    }
}
