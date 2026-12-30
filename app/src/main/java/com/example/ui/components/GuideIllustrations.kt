package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.GuideIllustration
import com.example.ui.theme.EmeraldPrimary

@Composable
fun GuideIllustrationCard(
    illustration: GuideIllustration,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val drawableRes = when (illustration) {
        GuideIllustration.NONE -> null
        GuideIllustration.WUDHU_HANDS -> R.drawable.img_wudhu_hands
        GuideIllustration.WUDHU_MOUTH_NOSE -> R.drawable.img_wudhu_mouth_nose
        GuideIllustration.WUDHU_FACE -> R.drawable.img_wudhu_face
        GuideIllustration.WUDHU_ARMS -> R.drawable.img_wudhu_arms
        GuideIllustration.WUDHU_HEAD -> R.drawable.img_wudhu_head
        GuideIllustration.WUDHU_EARS -> R.drawable.img_wudhu_ears
        GuideIllustration.WUDHU_FEET -> R.drawable.img_wudhu_feet
        GuideIllustration.WUDHU_DUA -> R.drawable.img_wudhu_dua
        GuideIllustration.SHOLAT_TAKBIR -> R.drawable.img_sholat_takbir
        GuideIllustration.SHOLAT_QIYAM -> R.drawable.img_sholat_qiyam
        GuideIllustration.SHOLAT_RUKU -> R.drawable.img_sholat_ruku
        GuideIllustration.SHOLAT_ITIDAL -> R.drawable.img_sholat_itidal
        GuideIllustration.SHOLAT_SUJUD -> R.drawable.img_sholat_sujud
        GuideIllustration.SHOLAT_DUDUK -> R.drawable.img_sholat_duduk
        GuideIllustration.SHOLAT_TASYAHUD -> R.drawable.img_sholat_tasyahud
        GuideIllustration.SHOLAT_SALAM -> R.drawable.img_sholat_salam
    } ?: return

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(
                        if (caption.isNotBlank()) {
                            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                        } else {
                            RoundedCornerShape(16.dp)
                        }
                    ),
            ) {
                AsyncImage(
                    model = drawableRes,
                    contentDescription = caption.ifBlank { illustration.name },
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (caption.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary),
                    )
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
