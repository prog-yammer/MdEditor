package ru.progyammer.mdown.parser.block

import ru.progyammer.mdown.parser.model.BlockType

class BulletParser : BlockParser {
    override fun parse(line: String): PreparedBlock? {
        return Regex("""^(\s*)\*\s+(.*)""").find(line)?.run {
            val type = when(groupValues[1].length) {
                0 -> BlockType.BulletList1
                else -> BlockType.BulletList2
            }
            PreparedBlock(groupValues[2], type, true)
        }
    }
}