package com.asiradnan.cocupgradetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.asiradnan.cocupgradetracker.data.repository.ThemeMode
import com.asiradnan.cocupgradetracker.ui.theme.COCUpgradeTrackerTheme

@Preview(name = "Daylight Style Guide", widthDp = 380, heightDp = 560)
@Composable
private fun ClashDaylightStyleGuidePreview() {
    StyleGuideContent(ThemeMode.LIGHT)
}

@Preview(name = "Night Village Style Guide", widthDp = 380, heightDp = 560)
@Composable
private fun ClashNightStyleGuidePreview() {
    StyleGuideContent(ThemeMode.DARK)
}

@Composable
private fun StyleGuideContent(themeMode: ThemeMode) {
    COCUpgradeTrackerTheme(themeMode = themeMode) {
        val colorScheme = MaterialTheme.colorScheme
        Column(
            modifier = Modifier
                .background(colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ClashOutlinedText(
                text = "My Villages",
                style = MaterialTheme.typography.headlineSmall
            )

            ClashPanelCard(headerTitle = "Town Hall") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClashUpgradeCapsuleBar(
                        titleText = "Multi-Archer Tower",
                        rightText = "21h 59m",
                        progress = 0.72f
                    )
                    ClashUpgradeCapsuleBar(
                        titleText = "Root Rider",
                        rightText = "15h 4m",
                        progress = 0.65f,
                        fillStyle = ClashCapsuleFillStyle.ELIXIR
                    )
                    ClashUpgradeCapsuleBar(
                        titleText = "Laboratory",
                        rightText = "Free Now",
                        progress = 0f,
                        isActive = false,
                        fillStyle = ClashCapsuleFillStyle.ELIXIR
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClashBevelButton(text = "Paste Update", onClick = {})
                ClashBevelButton(text = "Cancel", onClick = {}, style = ClashButtonStyle.NEUTRAL)
                ClashBevelButton(text = "Delete", onClick = {}, style = ClashButtonStyle.RED)
            }
        }
    }
}
