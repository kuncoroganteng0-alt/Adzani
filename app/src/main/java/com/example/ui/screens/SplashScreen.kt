package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousLightStatus = controller?.isAppearanceLightStatusBars
        val previousLightNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            if (previousLightStatus != null) {
                controller?.isAppearanceLightStatusBars = previousLightStatus
            }
            if (previousLightNav != null) {
                controller?.isAppearanceLightNavigationBars = previousLightNav
            }
        }
    }

    var emblemVisible by remember { mutableStateOf(false) }
    var textVisible by remember { mutableStateOf(false) }
    val loadingProgress = remember { Animatable(0f) }

    val bgScale by animateFloatAsState(
        targetValue = if (emblemVisible) 1f else 1.06f,
        animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
        label = "splash_bg_scale",
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (emblemVisible) 1f else 0.80f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "splash_emblem_scale",
    )
    val emblemAlpha by animateFloatAsState(
        targetValue = if (emblemVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 550),
        label = "splash_emblem_alpha",
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (textVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_text_alpha",
    )
    val textOffsetY by animateFloatAsState(
        targetValue = if (textVisible) 0f else 18f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_text_offset",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "splash_glow")
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo_scale",
    )
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo_alpha",
    )

    LaunchedEffect(Unit) {
        emblemVisible = true
        delay(240L)
        textVisible = true
        loadingProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
        )
        delay(160L)
        onFinished()
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_adzani_splash)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldMidnight),
    ) {
        // Full-bleed sunlit/starry mosque dome allowed to shine clearly
        AsyncImage(
            model = R.drawable.img_adzani_splash,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale)
                .alpha(0.76f),
        )

        // Rich emerald atmospheric vignette keeping center dome bright and text crisp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to EmeraldMidnight.copy(alpha = 0.72f),
                            0.28f to EmeraldMidnight.copy(alpha = 0.24f),
                            0.55f to EmeraldMidnight.copy(alpha = 0.56f),
                            0.85f to EmeraldMidnight.copy(alpha = 0.88f),
                            1.0f to EmeraldMidnight.copy(alpha = 0.96f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.weight(1.1f))

            // Circular Golden Framed Brand Emblem (clips square mark cleanly with zero corner seam!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(emblemScale)
                    .alpha(emblemAlpha)
                    .size(164.dp),
            ) {
                // Soft breathing golden aura
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .scale(haloScale)
                        .alpha(haloAlpha)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    GoldLight.copy(alpha = 0.52f),
                                    GoldAccent.copy(alpha = 0.16f),
                                    Color.Transparent,
                                )
                            )
                        ),
                )

                // Outer delicate ring
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.35f)),
                    modifier = Modifier.size(146.dp),
                ) {}

                // Crisp circular golden frame clipping ic_almiqot_mark edge-to-edge
                Surface(
                    shape = CircleShape,
                    color = EmeraldMidnight,
                    border = BorderStroke(2.5.dp, GoldLight.copy(alpha = 0.88f)),
                    shadowElevation = 14.dp,
                    modifier = Modifier.size(124.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_almiqot_mark),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .scale(1.12f),
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Staggered Arabic + Latin Brand Title & Tagline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(textAlpha)
                    .offset(y = textOffsetY.dp),
            ) {
                Text(
                    text = stringResource(R.string.splash_arabic_title),
                    fontFamily = AmiriArabic,
                    fontSize = 48.sp,
                    lineHeight = 58.sp,
                    color = GoldLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.splash_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.weight(1.2f))

            // Subtle Golden Shimmer Progress Bar + License Pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.alpha(textAlpha),
            ) {
                LinearProgressIndicator(
                    progress = { loadingProgress.value },
                    modifier = Modifier
                        .width(148.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50)),
                    color = GoldLight,
                    trackColor = Color.White.copy(alpha = 0.18f),
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldMidnight.copy(alpha = 0.70f),
                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.48f)),
                ) {
                    Text(
                        text = stringResource(R.string.license_badge_text),
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    )
                }
            }
        }
    }
}
