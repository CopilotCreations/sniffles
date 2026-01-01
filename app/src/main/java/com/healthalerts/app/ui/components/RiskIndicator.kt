package com.healthalerts.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.healthalerts.app.domain.model.RiskLevel
import com.healthalerts.app.ui.theme.RiskColors

@Composable
fun RiskLevelIndicator(
    riskLevel: RiskLevel,
    score: Float,
    modifier: Modifier = Modifier,
    showScore: Boolean = true
) {
    val color by animateColorAsState(
        targetValue = riskLevel.toColor(),
        animationSpec = tween(300),
        label = "risk_color"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = riskLevel.toBackgroundColor(),
        animationSpec = tween(300),
        label = "risk_bg_color"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Large circular indicator
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(backgroundColor)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = riskLevel.getDisplayName(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                if (showScore) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${score.toInt()}/100",
                        style = MaterialTheme.typography.bodyMedium,
                        color = color.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Risk level bar
        RiskLevelBar(riskLevel = riskLevel, score = score)
    }
}

@Composable
fun RiskLevelBar(
    riskLevel: RiskLevel,
    score: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "progress"
    )

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(riskLevel.toColor())
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            RiskLevel.entries.forEach { level ->
                Text(
                    text = level.getDisplayName(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (level == riskLevel) {
                        level.toColor()
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (level == riskLevel) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun RiskLevelChip(
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier
) {
    Surface(
        color = riskLevel.toBackgroundColor(),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Text(
            text = riskLevel.getDisplayName(),
            style = MaterialTheme.typography.labelMedium,
            color = riskLevel.toColor(),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

fun RiskLevel.toColor(): Color = when (this) {
    RiskLevel.LOW -> RiskColors.Low
    RiskLevel.MODERATE -> RiskColors.Moderate
    RiskLevel.HIGH -> RiskColors.High
    RiskLevel.SEVERE -> RiskColors.Severe
}

fun RiskLevel.toBackgroundColor(): Color = when (this) {
    RiskLevel.LOW -> RiskColors.LowBackground
    RiskLevel.MODERATE -> RiskColors.ModerateBackground
    RiskLevel.HIGH -> RiskColors.HighBackground
    RiskLevel.SEVERE -> RiskColors.SevereBackground
}
