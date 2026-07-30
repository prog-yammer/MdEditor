package ru.progyammer.mdown.parser.model

data class Block(
    val text: String,
    val type: BlockType,
    val inlines: List<Inline>
)