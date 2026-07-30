package ru.progyammer.mdown.parser.block

import ru.progyammer.mdown.parser.block.PreparedBlock

interface BlockParser {
    fun parse(line: String): PreparedBlock?
}