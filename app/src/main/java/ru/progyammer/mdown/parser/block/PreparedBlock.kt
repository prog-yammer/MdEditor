package ru.progyammer.mdown.parser.block

import ru.progyammer.mdown.parser.model.BlockType

data class PreparedBlock(
    var text: String,
    val type: BlockType,
    val canUnion: Boolean
)