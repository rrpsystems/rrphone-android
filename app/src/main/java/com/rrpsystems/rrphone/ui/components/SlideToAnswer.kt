package com.rrpsystems.rrphone.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rrpsystems.rrphone.ui.theme.Rrp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SlideResult { None, Answer, Decline }

/** Quanto do caminho o dedo precisa percorrer: longe o bastante para não ser esbarrão. */
const val SLIDE_THRESHOLD = 0.75f

/** [progress] vai de -1 (todo à esquerda, recusar) a 1 (todo à direita, atender). */
fun slideResult(progress: Float): SlideResult = when {
    progress >= SLIDE_THRESHOLD -> SlideResult.Answer
    progress <= -SLIDE_THRESHOLD -> SlideResult.Decline
    else -> SlideResult.None
}

/**
 * Atender ou recusar arrastando, como no discador do Android: direita atende,
 * esquerda recusa. Um toque não faz nada, e soltar antes do fim devolve o
 * botão ao meio — com o celular no bolso ou na bolsa, os botões comuns
 * atendiam ou recusavam sem querer.
 */
@Composable
fun SlideToAnswer(onAnswer: () -> Unit, onDecline: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    // Mudado na hora, a cada movimento do dedo: por corrotina, um gesto rápido era
    // solto antes de a posição chegar, e a chamada não era atendida.
    var offset by remember { mutableFloatStateOf(0f) }
    suspend fun backToCenter() = animate(offset, 0f) { value, _ -> offset = value }
    var fired by remember { mutableStateOf(SlideResult.None) }

    // Recusada, a próxima da fila pode ocupar esta mesma tela: volta ao meio.
    LaunchedEffect(fired) {
        if (fired != SlideResult.None) {
            delay(1500)
            backToCenter()
            fired = SlideResult.None
        }
    }

    fun fire(result: SlideResult) {
        if (fired != SlideResult.None || result == SlideResult.None) return
        fired = result
        if (result == SlideResult.Answer) onAnswer() else onDecline()
    }

    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .height(88.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Chamada recebida. Arraste para a direita para atender ou para a esquerda para recusar"
                // Leitor de tela: as duas ações no menu, sem precisar arrastar.
                customActions = listOf(
                    CustomAccessibilityAction("Atender") { fire(SlideResult.Answer); true },
                    CustomAccessibilityAction("Recusar") { fire(SlideResult.Decline); true },
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val knob = 72.dp
        val reach = with(LocalDensity.current) { ((maxWidth - knob) / 2 - 8.dp).toPx() }.coerceAtLeast(1f)
        val progress = (offset / reach).coerceIn(-1f, 1f)
        val side = if (progress >= 0) Rrp.Green else Rrp.Red
        val armed = slideResult(progress)

        LaunchedEffect(armed) {
            if (armed != SlideResult.None) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }

        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(lerp(Rrp.Panel, side, abs(progress) * 0.6f))
                .border(1.dp, Rrp.Border, CircleShape)
        ) {
            Text(
                "‹ Recusar", color = Rrp.TextPrimary, fontSize = 16.sp, maxLines = 1,
                modifier = Modifier.align(AbsoluteAlignment.CenterLeft).absolutePadding(left = 24.dp)
                    .alpha((1f - abs(progress) * 2).coerceAtLeast(0f))
            )
            Text(
                "Atender ›", color = Rrp.TextPrimary, fontSize = 16.sp, maxLines = 1,
                modifier = Modifier.align(AbsoluteAlignment.CenterRight).absolutePadding(right = 24.dp)
                    .alpha((1f - abs(progress) * 2).coerceAtLeast(0f))
            )
        }
        Box(
            Modifier
                .absoluteOffset { IntOffset(offset.roundToInt(), 0) }
                .size(knob)
                .clip(CircleShape)
                .background(lerp(Color.White, side, (abs(progress) * 1.3f).coerceAtMost(1f)))
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = fired == SlideResult.None,
                    state = rememberDraggableState { delta ->
                        offset = (offset + delta).coerceIn(-reach, reach)
                    },
                    onDragStopped = {
                        // Só ao soltar, e pela posição: um puxão rápido e curto não vale.
                        val result = slideResult(offset / reach)
                        if (result == SlideResult.None) backToCenter() else fire(result)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (progress < -0.15f) Icons.Default.CallEnd else Icons.Default.Call,
                contentDescription = null,
                tint = if (abs(progress) < 0.4f) Rrp.Green.takeIf { progress >= -0.15f } ?: Rrp.Red else Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}
