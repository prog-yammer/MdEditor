package ru.progyammer.mdown.parser.block

import ru.progyammer.mdown.parser.model.InlineType

data class PreparedInline(
    val deletedRanges: List<IntRange>,
    var ranges: MutableList<IntRange>,
    val type: InlineType,
    val text: String,
    val data: List<String>? = null,
)