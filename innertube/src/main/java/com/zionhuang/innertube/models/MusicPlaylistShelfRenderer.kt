package com.zionhuang.innertube.models

import kotlinx.serialization.Serializable

@Serializable
data class MusicPlaylistShelfRenderer(
    val playlistId: String? = null,
    val contents: List<MusicShelfRenderer.Content> = emptyList(),
    val collapsedItemCount: Int = 0,
    val continuations: List<Continuation>? = null,
)
