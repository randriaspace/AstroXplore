package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snovibox.astroxplore.core.ui.animation.astroMotion
import com.snovibox.astroxplore.core.ui.animation.expressivePressScale
import com.snovibox.astroxplore.core.ui.animation.rememberExpressiveSelectionShape

data class GroupTabItem(
    val title: String,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun GroupSegmentedNavBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    shelfCount: Int = 0,
    votingCount: Int = 0,
    seminarsCount: Int = 0,
    reviewsCount: Int = 0,
    // Optional legacy alias compatibility
    preprintsCount: Int = shelfCount,
    adminPendingCount: Int = 0,
    sessionsCount: Int = seminarsCount,
    modifier: Modifier = Modifier
) {
    val effectiveShelf = if (shelfCount > 0) shelfCount else preprintsCount
    val effectiveSeminars = if (seminarsCount > 0) seminarsCount else sessionsCount
    val motionScheme = MaterialTheme.astroMotion

    val tabs = listOf(
        GroupTabItem("Shelf", Icons.AutoMirrored.Filled.MenuBook, effectiveShelf),
        GroupTabItem("Ballot", Icons.Default.HowToVote, votingCount),
        GroupTabItem("Seminars", Icons.Default.Event, effectiveSeminars),
        GroupTabItem("Reviews", Icons.Default.RateReview, reviewsCount)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedIndex == index
                val interactionSource = remember { MutableInteractionSource() }
                val pillShape = rememberExpressiveSelectionShape(
                    selected = isSelected,
                    unselectedRadius = 14.dp,
                    selectedRadius = 24.dp
                )

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = motionScheme.defaultEffectsSpec(),
                    label = "tabContainerColor"
                )

                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = motionScheme.defaultEffectsSpec(),
                    label = "tabContentColor"
                )

                Surface(
                    onClick = { onTabSelected(index) },
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .heightIn(min = 42.dp)
                        .expressivePressScale(interactionSource, scaleDown = 0.95f)
                        .testTag("group_tab_${tab.title.lowercase()}"),
                    shape = pillShape,
                    color = containerColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor
                        )

                        if (tab.badgeCount > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.sizeIn(minWidth = 18.dp, minHeight = 18.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = tab.badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
