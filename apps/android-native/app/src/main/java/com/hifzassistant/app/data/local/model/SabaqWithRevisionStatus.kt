package com.hifzassistant.app.data.local.model

import androidx.room.Embedded
import com.hifzassistant.app.data.local.entity.SabaqEntity

/**
 * A Sabaq row paired with its current revision state for active-list display.
 */
data class SabaqWithRevisionStatus(
    @Embedded
    val sabaq: SabaqEntity,
    val revisionStatus: String
)
