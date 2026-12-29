/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Morph-safe so the expressive components that morph between theme shapes cannot reach negative corners.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val MetrolistShapes =
    Shapes(
        extraSmall = RoundedCornerShape(10.dp),
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp),
    ).run {
        copy(
            extraSmall = extraSmall.morphSafe(),
            small = small.morphSafe(),
            medium = medium.morphSafe(),
            large = large.morphSafe(),
            extraLarge = extraLarge.morphSafe(),
            largeIncreased = largeIncreased.morphSafe(),
            extraLargeIncreased = extraLargeIncreased.morphSafe(),
            extraExtraLarge = extraExtraLarge.morphSafe(),
        )
    }

private val EnhancedSmallThumbnailShape = RoundedCornerShape(10.dp)
private val EnhancedThumbnailShape = RoundedCornerShape(14.dp)
private val EnhancedAlbumArtShape = RoundedCornerShape(24.dp)

object ComponentShapes {
    val CardShape = RoundedCornerShape(18.dp)
    val BottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val SmallThumbnailShape = EnhancedSmallThumbnailShape
    val ThumbnailShape = EnhancedThumbnailShape
    val AlbumArtShape = EnhancedAlbumArtShape
    val MenuExteriorShape = RoundedCornerShape(24.dp)
    val MenuGroupShape = RoundedCornerShape(16.dp)
    val MenuItemShape = RoundedCornerShape(12.dp)
    val SearchExteriorCornerRadius = 28.dp
    val SearchItemCornerRadius = 12.dp
}

fun gridCellShape(): RoundedCornerShape = EnhancedThumbnailShape

fun gridCellInset(): Dp = 4.dp
