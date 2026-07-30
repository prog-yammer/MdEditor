package ru.progyammer.mdown.parser.inline

import ru.progyammer.mdown.parser.block.PreparedInline
import ru.progyammer.mdown.parser.model.InlineType

class PhotoParser : InlineParser {
    override fun parse(text: String): PreparedInline {
        val deletedRanges = mutableListOf<IntRange>()
        val ranges = mutableListOf<IntRange>()
        val data = mutableListOf<String>()

        var offset = 0

        var text = Regex("""!\[([^]]+)]\(([^)]+)\)""").replace(text) {
            ranges.add(IntRange(it.range.first - offset, it.range.first - offset + it.groupValues[1].length))
            offset += 5 + it.groupValues[2].length
            deletedRanges.add(it.range.first..(it.range.first + 2))
            deletedRanges.add((it.range.first + it.groupValues[1].length + 2)..(it.range.last + 1))
            data.add(it.groupValues[2])
            it.groupValues[1]
        }

        return PreparedInline(
            deletedRanges,
            ranges,
            InlineType.Photo,
            text,
            data
        )
    }
}