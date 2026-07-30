package ru.progyammer.mdown.parser.inline

import ru.progyammer.mdown.parser.block.PreparedInline
import ru.progyammer.mdown.parser.model.InlineType

class LineThroughParser : InlineParser {
    override fun parse(text: String): PreparedInline {
        val deletedRanges = mutableListOf<IntRange>()
        val ranges = mutableListOf<IntRange>()

        var offset = 0

        var text = Regex("""(~~)([^~]*)\1""").replace(text) {
            ranges.add(IntRange(it.range.first - offset, it.range.last - 4 - offset + 1))
            offset += 4
            deletedRanges.add(it.range.first..(it.range.first + 2))
            deletedRanges.add((it.range.last - 1)..(it.range.last + 1))
            it.groupValues[2]
        }

        return PreparedInline(
            deletedRanges,
            ranges,
            InlineType.LineThrough,
            text,
        )
    }
}