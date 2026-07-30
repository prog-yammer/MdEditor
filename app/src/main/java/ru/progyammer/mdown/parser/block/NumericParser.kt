package ru.progyammer.mdown.parser.block

import ru.progyammer.mdown.parser.model.BlockType

class NumericParser : BlockParser {
    override fun parse(line: String): PreparedBlock? {
        return Regex("""^(\s*)(\d+)\.\s+(.*)""").find(line)?.run {
            val type = when(groupValues[1].length) {
                0 -> BlockType.NumericList1
                else -> BlockType.NumericList2
            }
            PreparedBlock("${groupValues[2]}. ${groupValues[3]}", type, true)
        }
    }
}