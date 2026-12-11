package com.robin.v2exdemo.ui.compose.screen

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.airbnb.lottie.LottieAnimationView
import com.robin.v2exdemo.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SPLASH_FALLBACK_MS = 6000L

/**
 * 启动页视觉：品牌名入场动画 + Lottie 猫咪动画。
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val scale = remember { Animatable(0.6f) }
    val alphaAnim = remember { Animatable(0f) }
    val rotation = remember { Animatable(-24f) }

    LaunchedEffect(Unit) {
        launch { alphaAnim.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        launch { scale.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
        launch { rotation.animateTo(0f, tween(900, easing = FastOutSlowInEasing)) }
    }
    // Lottie 资源异常时仍能进入主界面
    LaunchedEffect(Unit) {
        delay(SPLASH_FALLBACK_MS)
        onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colorScheme.primaryContainer.copy(alpha = 0.65f),
                        colorScheme.background
                    )
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotation.value
                this.alpha = alphaAnim.value
            },
            color = colorScheme.onBackground,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.splash_slogan),
            modifier = Modifier.graphicsLayer { this.alpha = alphaAnim.value },
            color = colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))
        AndroidView(
            modifier = Modifier.size(260.dp),
            factory = { context ->
                LottieAnimationView(context).apply {
                    setAnimation(R.raw.cat_works)
                    repeatCount = 0
                    addAnimatorListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            onFinished()
                        }
                    })
                    playAnimation()
                }
            },
            onRelease = { view -> view.cancelAnimation() }
        )
    }
}
