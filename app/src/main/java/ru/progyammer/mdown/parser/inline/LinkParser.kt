package ru.progyammer.mdown.parser.inline

import ru.progyammer.mdown.parser.block.PreparedInline
import ru.progyammer.mdown.parser.model.InlineType

class LinkParser : InlineParser {
    override fun parse(text: String): PreparedInline {
        val deletedRanges = mutableListOf<IntRange>()
        val ranges = mutableListOf<IntRange>()
        val data = mutableListOf<String>()

        var offset = 0

        var text = Regex("""\[([^]]+)]\(([^)]+)\)""").replace(text) {
            ranges.add(IntRange(it.range.first - offset, it.range.first - offset + it.groupValues[1].length))
            offset += 4 + it.groupValues[2].length
            deletedRanges.add(it.range.first..(it.range.first + 1))
            deletedRanges.add((it.range.first + it.groupValues[1].length + 1)..(it.range.last + 1))
            data.add(it.groupValues[2])
            it.groupValues[1]
        }

        return PreparedInline(
            deletedRanges,
            ranges,
            InlineType.Link,
            text,
            data
        )
    }
}