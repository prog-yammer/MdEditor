package ru.progyammer.mdown.parser

import ru.progyammer.mdown.parser.block.BlockParser
import ru.progyammer.mdown.parser.block.BulletParser
import ru.progyammer.mdown.parser.block.HeaderParser
import ru.progyammer.mdown.parser.block.NumericParser
import ru.progyammer.mdown.parser.block.PreparedBlock
import ru.progyammer.mdown.parser.block.PreparedInline
import ru.progyammer.mdown.parser.inline.BoldParser
import ru.progyammer.mdown.parser.inline.InlineParser
import ru.progyammer.mdown.parser.inline.ItalicParser
import ru.progyammer.mdown.parser.inline.LineThroughParser
import ru.progyammer.mdown.parser.inline.LinkParser
import ru.progyammer.mdown.parser.inline.PhotoParser
import ru.progyammer.mdown.parser.model.Block
import ru.progyammer.mdown.parser.model.BlockType
import ru.progyammer.mdown.parser.model.Inline
import kotlin.math.min

class MarkdownParser {
    private val blockParsers = listOf<BlockParser>(
        HeaderParser(),
        BulletParser(),
        NumericParser(),
    )

    private val inlineParsers = listOf<InlineParser>(
        PhotoParser(),
        LinkParser(),
        BoldParser(),
        ItalicParser(),
        LineThroughParser(),
    )

    fun parse(text: String): List<Block> {
        val preparedBlocks = mutableListOf<PreparedBlock>()
        var isNewBlock = true

        for (line in text.lines()) {
            val trimmedLine = line.trim()
            if (trimmedLine.isBlank()) {
                isNewBlock = true
                continue
            }

            var preparedBlock: PreparedBlock? = null
            for (parser in blockParsers) {
                preparedBlock = parser.parse(line)
                if (preparedBlock != null) break
            }

            if (preparedBlock == null) {
                if (!isNewBlock && preparedBlocks.last().canUnion) {
                    preparedBlocks.last().text += " $trimmedLine"
                } else {
                    preparedBlock = PreparedBlock(trimmedLine, BlockType.Text, true)
                    isNewBlock = false
                }
            }

            if (preparedBlock != null) preparedBlocks.add(preparedBlock)
        }

        val result = mutableListOf<Block>()
        for (preparedBlock in preparedBlocks) {
            val preparedInlines = mutableListOf<PreparedInline>()
            var text = Regex("""\s+""").replace(preparedBlock.text, " ")

            for (inlineParser in inlineParsers) {
                val parsed = inlineParser.parse(text)
                text = parsed.text
                for (prev in preparedInlines) {
                    prev.ranges.replaceAll { range ->
                        var offset = 0
                        var backOffset = 0
                        parsed.deletedRanges.forEach { deletedRange ->
                            if (deletedRange.last <= range.first) {
                                offset += (deletedRange.last - deletedRange.first)
                            } else if (deletedRange.first >= range.first && deletedRange.first < range.last) {
                                backOffset += (min(range.last, deletedRange.last) - deletedRange.first)
                            }
                        }
                        IntRange(range.first - offset, range.last - offset - backOffset)
                    }
                }
                preparedInlines.add(parsed)
            }

            val inlines = mutableListOf<Inline>()
            for (preparedInline in preparedInlines) {
                preparedInline.ranges.forEachIndexed { index, value ->
                    inlines.add(Inline(
                        value,
                        preparedInline.type,
                        if (preparedInline.data == null) null else preparedInline.data[index],
                    ))
                }
            }

            result.add(Block(
                text,
                preparedBlock.type,
                inlines,
            ))
        }

        return result
    }
}