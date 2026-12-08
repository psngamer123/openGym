package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg

object FeedbackEffects {
    fun playRestChime() {
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
        }
    }

    fun hapticClick(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
    }

    fun hapticConfirm(view: View) {
        runCatching {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
    }
}

@Composable
fun CheckInBarcodeCanvas(
    code: String,
    modifier: Modifier = Modifier
) {
    val cleanCode = code.trim().ifBlank { "OPENGYM-PASS" }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            val bars = buildList {
                add(3); add(1); add(2)
                for (ch in cleanCode) {
                    val v = ch.code
                    add((v % 3) + 1)
                    add(((v / 3) % 2) + 1)
                    add(((v / 7) % 3) + 1)
                    add(1)
                }
                add(2); add(1); add(3)
            }
            val totalUnits = bars.sum().toFloat().coerceAtLeast(1f)
            val unitW = size.width / totalUnits
            var x = 0f
            bars.forEachIndexed { idx, wUnits ->
                val barW = wUnits * unitW
                if (idx % 2 == 0) {
                    drawRect(
                        color = Color(0xFF0A0F04),
                        topLeft = Offset(x, 0f),
                        size = Size(barW, size.height)
                    )
                }
                x += barW
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = cleanCode,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
            color = ObsidianBg
        )
    }
}
