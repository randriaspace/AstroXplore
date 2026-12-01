package com.snovibox.astroxplore.core.ui.avatars

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest

@Composable
fun UserpicAvatarImage(
    avatarId: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    borderWidth: Dp = 1.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val avatarItem = remember(avatarId) {
        UserpicsAvatarRepository.resolveAvatar(context, avatarId)
    }

    val imageRequest = remember(avatarItem.assetUrl) {
        ImageRequest.Builder(context)
            .data(avatarItem.assetUrl)
            .decoderFactory(SvgDecoder.Factory())
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(BorderStroke(borderWidth, borderColor), CircleShape)
                } else Modifier
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = "User Avatar",
            modifier = Modifier
                .size(size)
                .clip(CircleShape),
            fallback = null,
            error = null
        )
    }
}
