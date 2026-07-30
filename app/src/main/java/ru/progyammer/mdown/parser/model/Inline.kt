package ru.progyammer.mdown.parser.model

data class Inline(
    val range: IntRange,
    val type: InlineType,
    val data: String? = null,
)
