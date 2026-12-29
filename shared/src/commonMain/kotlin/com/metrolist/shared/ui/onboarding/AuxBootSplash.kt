package com.metrolist.shared.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/**
 * Lightweight, non-blocking boot splash played once per cold app launch (~750 ms).
 * Renders the Aux icon with a subtle cyan halo and wordmark before smoothly fading away.
 */
@Composable
fun AuxBootSplash(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {},
) {
    var visible by rememberSaveable { mutableStateOf(true) }
    val scale = remember { Animatable(0.88f) }
    val glowAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (!visible) return@LaunchedEffect
        glowAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        delay(220L)
        visible = false
        delay(240L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(220, easing = FastOutSlowInEasing)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B0E14)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(220.dp)
                        .alpha(glowAlpha.value * 0.36f)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF22D3EE), Color(0xFF818CF8).copy(alpha = 0.25f), Color.Transparent),
                            ),
                        ),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.scale(scale.value),
            ) {
                Image(
                    painter = painterResource(Res.drawable.aux_icon),
                    contentDescription = "Aux",
                    modifier =
                        Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(22.dp)),
                )
                Text(
                    text = "aux",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp,
                    color = Color(0xFFEDF2FA),
                    modifier = Modifier.alpha(glowAlpha.value),
                )
                Text(
                    text = "plugging in...",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF98A5C0),
                    modifier = Modifier.alpha(glowAlpha.value * 0.85f),
                )
            }
        }
    }
}
