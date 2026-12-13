package com.asiradnan.cocupgradetracker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asiradnan.cocupgradetracker.R
import com.asiradnan.cocupgradetracker.ui.theme.ClashBlue
import com.asiradnan.cocupgradetracker.ui.theme.ClashTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopAppBar(
    onAboutClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colorScheme.background,
                titleContentColor = colorScheme.onBackground,
                actionIconContentColor = colorScheme.onBackground
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    val logoShape = RoundedCornerShape(8.dp)
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(logoShape)
                            .background(Color(0xFFF3E5CB))
                            .border(1.5.dp, ClashTheme.colors.cardBorder, logoShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    ClashOutlinedText(
                        text = "COC Upgrade Tracker",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            letterSpacing = 0.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            actions = {
                ClashBevelIconButton(
                    icon = Icons.Default.Settings,
                    contentDescription = "Settings",
                    onClick = onAboutClick,
                    style = ClashButtonStyle.NEUTRAL,
                    buttonSize = 38.dp,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        )
        ClashEtchedDivider()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageDetailTopAppBar(
    villageName: String,
    selectedIndex: Int,
    totalVillages: Int,
    onHomeClick: () -> Unit,
    onNextVillageClick: () -> Unit,
    onSelectVillageClick: ((Int) -> Unit)? = null,
    onEditNameClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val clashColors = ClashTheme.colors

    Column {
        CenterAlignedTopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colorScheme.background,
                titleContentColor = colorScheme.onBackground,
                navigationIconContentColor = colorScheme.onBackground,
                actionIconContentColor = colorScheme.onBackground
            ),
            navigationIcon = {
                ClashBevelIconButton(
                    icon = Icons.Default.Home,
                    contentDescription = "Home",
                    onClick = onHomeClick,
                    style = ClashButtonStyle.BLUE,
                    modifier = Modifier.padding(start = 10.dp)
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                enabled = onEditNameClick != null,
                                onClick = { onEditNameClick?.invoke() }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        ClashOutlinedText(
                            text = villageName,
                            style = MaterialTheme.typography.titleLarge,
                            outlineWidth = 1.6.dp,
                            shadowOffset = 1.0.dp,
                            shadowAlpha = 0.40f,
                            shadowBlurRadius = 1.0.dp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (onEditNameClick != null) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Rename village",
                                tint = clashColors.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (totalVillages > 1) {
                        Spacer(modifier = Modifier.height(3.dp))
                        if (totalVillages <= 8) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0 until totalVillages) {
                                    val isSelected = i == selectedIndex
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(
                                                enabled = onSelectVillageClick != null,
                                                onClick = { onSelectVillageClick?.invoke(i) }
                                            )
                                            .padding(horizontal = 4.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (isSelected) 8.dp else 5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) ClashBlue
                                                    else clashColors.pagerDotInactive
                                                )
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(clashColors.subtleChipBackground)
                                    .border(1.dp, clashColors.subtleChipBorder, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "${selectedIndex + 1} / $totalVillages",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = clashColors.secondaryText
                                )
                            }
                        }
                    }
                }
            },
            actions = {
                ClashBevelIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next village",
                    onClick = onNextVillageClick,
                    style = ClashButtonStyle.BLUE,
                    enabled = totalVillages > 1,
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
        )
        ClashEtchedDivider()
    }
}
