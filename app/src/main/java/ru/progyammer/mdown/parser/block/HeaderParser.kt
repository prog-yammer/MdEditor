package ru.progyammer.mdown.parser.block

import ru.progyammer.mdown.parser.model.BlockType

class HeaderParser : BlockParser {
    override fun parse(line: String): PreparedBlock? {
        return Regex("""^\s*(#{1,3})\s+(.*)""").find(line)?.run {
            val type = when(groupValues[1].length) {
                1 -> BlockType.Header1
                2 -> BlockType.Header2
                else -> BlockType.Header3
            }
            PreparedBlock(groupValues[2], type, false)
        }
    }
}