package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.MyDeliveryLogoSurface
import com.example.ui.components.SvgIcon
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isAppStateReady: Boolean,
    onTimeoutComplete: () -> Unit,
) {
    var revealed by remember { mutableStateOf(false) }
    var delayFinished by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "splash_logo_scale",
    )

    LaunchedEffect(Unit) {
        revealed = true
        delay(950L)
        delayFinished = true
    }

    LaunchedEffect(isAppStateReady, delayFinished) {
        if (isAppStateReady && delayFinished) {
            onTimeoutComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BrandGreen, BrandGreenDark),
                ),
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MyDeliveryLogoSurface(
                size = 156.dp,
                cornerRadius = 32.dp,
                elevation = 10.dp,
                modifier = Modifier
                    .scale(logoScale)
                    .testTag("splash_logo"),
            )

            Spacer(modifier = Modifier.height(26.dp))

            AnimatedVisibility(visible = revealed, enter = fadeIn()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(id = R.string.brand_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = BrandWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(id = R.string.brand_tagline),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandWhite.copy(alpha = 0.92f),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrandWhite.copy(alpha = 0.16f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            SvgIcon(
                                iconRes = R.drawable.ic_verified_buyer,
                                contentDescription = null,
                                size = 16.dp,
                                tint = BrandWhite,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = R.string.splash_buyer_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandWhite,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                color = BrandWhite,
                strokeWidth = 2.5.dp,
            )
        }
    }
}
