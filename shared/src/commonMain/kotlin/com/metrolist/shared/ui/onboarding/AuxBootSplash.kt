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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/**
 * Minimal pure-OLED boot fade (~550 ms). No glow effects, no filler text.
 */
@Composable
fun AuxBootSplash(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {},
) {
    var visible by rememberSaveable { mutableStateOf(true) }
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.95f) }

    LaunchedEffect(Unit) {
        if (!visible) return@LaunchedEffect
        alpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
        delay(180L)
        visible = false
        delay(220L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(220, easing = FastOutSlowInEasing)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.scale(scale.value).alpha(alpha.value),
            ) {
                Image(
                    painter = painterResource(Res.drawable.aux_icon),
                    contentDescription = "Aux",
                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(16.dp)),
                )
                Text(
                    text = "Aux",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    letterSpacing = (-0.4).sp,
                    color = Color.White,
                )
            }
        }
    }
}
