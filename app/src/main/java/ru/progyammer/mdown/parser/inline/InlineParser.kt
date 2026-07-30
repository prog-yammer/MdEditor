package ru.progyammer.mdown.parser.inline

import ru.progyammer.mdown.parser.block.PreparedInline
import ru.progyammer.mdown.parser.model.Inline

interface InlineParser {
    fun parse(text: String): PreparedInline
}