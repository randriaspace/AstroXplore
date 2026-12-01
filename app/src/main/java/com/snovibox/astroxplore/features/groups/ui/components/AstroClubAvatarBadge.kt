package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.snovibox.astroxplore.features.groups.model.AstroClubAvatar
import com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository

@Composable
fun AstroClubAvatarBadge(
    avatar: AstroClubAvatar,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showEditBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val imageRequest = remember(avatar.iconFilename) {
        ImageRequest.Builder(context)
            .data("file:///android_asset/astro_icons/${avatar.iconFilename}")
            .decoderFactory(SvgDecoder.Factory())
            .crossfade(true)
            .build()
    }

    val primaryColor = avatar.parsedColor
    // Modern flat harmonious container style
    val containerColor = primaryColor.copy(alpha = 0.18f)
    val borderColor = primaryColor.copy(alpha = 0.45f)

    val baseModifier = if (onClick != null) {
        modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    } else {
        modifier.size(size)
    }

    Box(
        modifier = baseModifier.semantics {
            contentDescription = "Journal club emblem: ${avatar.displayName}"
        },
        contentAlignment = Alignment.Center
    ) {
        // Modern Flat Circular Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(containerColor)
                .border(
                    BorderStroke(
                        width = 1.5.dp,
                        color = borderColor
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                colorFilter = ColorFilter.tint(primaryColor),
                modifier = Modifier.fillMaxSize(0.55f)
            )
        }

        // Optional Admin Edit Indicator Badge
        if (showEditBadge) {
            val badgeSize = (size * 0.36f).coerceIn(16.dp, 24.dp)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, primaryColor),
                modifier = Modifier
                    .size(badgeSize)
                    .align(Alignment.BottomEnd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Customize Avatar",
                        tint = primaryColor,
                        modifier = Modifier.size(badgeSize * 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun AstroClubAvatarBadge(
    focusArea: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showEditBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val avatar = remember(focusArea) {
        AstroClubIconRepository.parseClubAvatar(focusArea)
    }
    AstroClubAvatarBadge(
        avatar = avatar,
        modifier = modifier,
        size = size,
        showEditBadge = showEditBadge,
        onClick = onClick
    )
}
