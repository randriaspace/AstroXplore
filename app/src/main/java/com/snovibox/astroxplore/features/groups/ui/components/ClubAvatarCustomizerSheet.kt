package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.snovibox.astroxplore.features.groups.model.AstroClubAvatar
import com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubAvatarCustomizerSheet(
    currentAvatar: AstroClubAvatar,
    onDismiss: () -> Unit,
    onSaveAvatar: (iconFilename: String, bgHex: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val availableIcons = remember { AstroClubIconRepository.getAvailableIcons(context) }
    var selectedIcon by remember(currentAvatar.iconFilename) { mutableStateOf(currentAvatar.iconFilename) }
    var selectedBgHex by remember(currentAvatar.bgHex) { mutableStateOf(currentAvatar.bgHex) }

    val liveAvatar = remember(selectedIcon, selectedBgHex) {
        AstroClubAvatar(iconFilename = selectedIcon, bgHex = selectedBgHex)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            val contentHeight = maxHeight * 0.90f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(contentHeight)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Journal Club Avatar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Choose an astronomy icon and cosmic accent color",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Live Spotlight Preview Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                    ),
                    border = BorderStroke(1.dp, liveAvatar.parsedColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AstroClubAvatarBadge(
                            avatar = liveAvatar,
                            size = 68.dp
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = liveAvatar.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = liveAvatar.parsedColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, liveAvatar.parsedColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = AstroClubIconRepository.getColorName(selectedBgHex),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = liveAvatar.parsedColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Synced across all club members",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cosmic Color Swatch Row
                Text(
                    text = "Cosmic Accent Color:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AstroClubIconRepository.COSMIC_ACCENT_COLORS.forEach { (hex, name) ->
                        val color = remember(hex) {
                            try {
                                Color(android.graphics.Color.parseColor(hex))
                            } catch (_: Exception) {
                                Color(0xFF1D9BF0)
                            }
                        }
                        val isSelected = selectedBgHex.equals(hex, ignoreCase = true)

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(BorderStroke(2.5.dp, Color.White), CircleShape)
                                    } else {
                                        Modifier.border(BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)), CircleShape)
                                    }
                                )
                                .clickable { selectedBgHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "$name selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Astronomy Icon Pack Grid
                Text(
                    text = "Astronomy Icon Pack (${availableIcons.size} vector symbols):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(availableIcons, key = { it }) { iconFilename ->
                        val isSelected = selectedIcon.equals(iconFilename, ignoreCase = true)
                        val cleanName = iconFilename
                            .removeSuffix(".svg")
                            .replace("-", " ")
                            .replaceFirstChar { it.uppercase() }

                        val iconRequest = remember(iconFilename) {
                            ImageRequest.Builder(context)
                                .data("file:///android_asset/astro_icons/$iconFilename")
                                .decoderFactory(SvgDecoder.Factory())
                                .crossfade(true)
                                .build()
                        }

                        Surface(
                            onClick = { selectedIcon = iconFilename },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                liveAvatar.parsedColor.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) liveAvatar.parsedColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                AsyncImage(
                                    model = iconRequest,
                                    contentDescription = cleanName,
                                    colorFilter = ColorFilter.tint(
                                        if (isSelected) liveAvatar.parsedColor else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = cleanName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) liveAvatar.parsedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Save Action
                Button(
                    onClick = {
                        onSaveAvatar(selectedIcon, selectedBgHex)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .navigationBarsPadding(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = liveAvatar.parsedColor)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply Club Avatar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
