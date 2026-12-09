package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MosqueInfo
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.RichGold
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay

private data class SplashMosqueSlide(
    val name: String,
    val subtitle: String,
    val address: String,
    val imageUrl: String,
    val fallbackRes: Int
)

@Composable
fun SplashSequenceScreen(
    organisationName: String = "GAZI",
    mosques: List<MosqueInfo> = emptyList(),
    onFinish: () -> Unit
) {
    // Stage 0 = GAZI Organisation Splash; Stage 1..3 = 3 Main Mosque Splash Screens
    var stage by remember { mutableIntStateOf(0) }

    val slides = remember(mosques) {
        val defaults = listOf(
            SplashMosqueSlide(
                name = "Masjid-e-Ahlebaith",
                subtitle = "Markazi Jama Masjid",
                address = "Main Community Centre • GAZI",
                imageUrl = "",
                fallbackRes = R.drawable.img_masjid_main
            ),
            SplashMosqueSlide(
                name = "Masjid-e-Gazi Noor",
                subtitle = "Daily Congregation & Taleem",
                address = "GAZI Islamic Trust",
                imageUrl = "",
                fallbackRes = R.drawable.img_masjid_two
            ),
            SplashMosqueSlide(
                name = "Masjid-e-Madina",
                subtitle = "Spiritual Sanctuary & Madrassa",
                address = "Community Outreach Wing",
                imageUrl = "",
                fallbackRes = R.drawable.img_masjid_three
            )
        )
        if (mosques.isEmpty()) defaults
        else {
            List(3) { idx ->
                val remote = mosques.getOrNull(idx)
                val fallback = defaults[idx]
                if (remote != null) {
                    SplashMosqueSlide(
                        name = remote.name.ifBlank { fallback.name },
                        subtitle = remote.subtitle.ifBlank { fallback.subtitle },
                        address = remote.address.ifBlank { fallback.address },
                        imageUrl = remote.imageUrl,
                        fallbackRes = fallback.fallbackRes
                    )
                } else {
                    fallback
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(1250L)
        stage = 1
        delay(1300L)
        stage = 2
        delay(1300L)
        stage = 3
        delay(1300L)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepForestGreen, EmeraldPrimary, DeepForestGreen)
                )
            )
    ) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                fadeIn(animationSpec = tween(550)) togetherWith fadeOut(animationSpec = tween(400))
            },
            label = "splash_stage"
        ) { currentStage ->
            if (currentStage == 0) {
                GaziOrganisationSplash(organisationName = organisationName)
            } else {
                val slide = slides[(currentStage - 1).coerceIn(0, 2)]
                MosqueVisualSplash(slide = slide, index = currentStage - 1)
            }
        }

        // Top-right Skip button + bottom step indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, RichGold.copy(alpha = 0.45f))
            ) {
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("splash_skip_button")
                ) {
                    Text(
                        text = "Skip",
                        color = SoftGold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0..3) {
                val active = i == stage
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .size(width = if (active) 28.dp else 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(if (active) RichGold else Color.White.copy(alpha = 0.35f))
                )
            }
        }
    }
}

@Composable
private fun GaziOrganisationSplash(organisationName: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "gazi_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gazi_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .islamicGeometricPattern(tint = SoftGold.copy(alpha = 0.12f), cellSizeDp = 72.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                fontFamily = ArabicFontFamily,
                fontSize = 24.sp,
                color = SoftGold,
                textAlign = TextAlign.Center
            )
            Surface(
                modifier = Modifier
                    .size(126.dp)
                    .scale(pulseScale),
                shape = CircleShape,
                color = DeepForestGreen.copy(alpha = 0.85f),
                border = BorderStroke(2.5.dp, RichGold),
                shadowElevation = 12.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = organisationName,
                        tint = SoftGold,
                        modifier = Modifier.size(62.dp)
                    )
                }
            }
            Text(
                text = organisationName,
                style = MaterialTheme.typography.displayLarge,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp,
                color = Color.White
            )
            Text(
                text = "Masjid-e-Ahlebaith Community",
                style = MaterialTheme.typography.titleMedium,
                color = SoftGold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MosqueVisualSplash(slide: SplashMosqueSlide, index: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "mosque_zoom_$index")
    val zoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mosque_zoom_val"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (slide.imageUrl.isNotBlank()) {
            AsyncImage(
                model = slide.imageUrl,
                contentDescription = slide.name,
                placeholder = painterResource(slide.fallbackRes),
                error = painterResource(slide.fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(zoom)
            )
        } else {
            Image(
                painter = painterResource(slide.fallbackRes),
                contentDescription = slide.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(zoom)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepForestGreen.copy(alpha = 0.35f),
                            Color.Transparent,
                            DeepForestGreen.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 72.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = RichGold.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "MOSQUE ${index + 1} OF 3",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Text(
                text = slide.name,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = slide.subtitle,
                style = MaterialTheme.typography.titleMedium,
                color = SoftGold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = EmeraldSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = slide.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
