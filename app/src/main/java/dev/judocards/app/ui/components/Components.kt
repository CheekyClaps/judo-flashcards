package dev.judocards.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.R
import dev.judocards.app.data.Belt
import dev.judocards.app.ui.theme.Judo

/**
 * The press-squish shared by every tappable thing. Controls give way before they
 * commit — copied from the Dirty Sets app.
 */
@Composable
fun squishScale(pressed: Boolean): Float = animateFloatAsState(
    targetValue = if (pressed) 0.94f else 1f,
    animationSpec = tween(durationMillis = 170, easing = EaseOutBack),
    label = "squish-scale",
).value

@Composable
fun rememberPressed(): Pair<Boolean, MutableInteractionSource> {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    return pressed to source
}

/** Card with the owned content inset — material3 1.5.0-rc01 Card has none. */
@Composable
fun CardShell(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = shape,
        border = border,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    // Title with a hairline rule on the same line, fading out to the right:
    // a clear section division without a heavy band.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0f),
                        ),
                    ),
                ),
        )
    }
}

/** Selectable filter chip: gold ring + squish when selected, quiet outline when not. */
@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (pressed, interaction) = rememberPressed()
    val scheme = MaterialTheme.colorScheme
    val ring by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.outlineVariant,
        label = "chip-ring",
    )
    val fill by animateColorAsState(
        targetValue = if (selected) scheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent,
        label = "chip-fill",
    )
    Box(
        modifier = modifier
            .scale(squishScale(pressed))
            .clip(Judo.Chip)
            .background(fill)
            .border(width = if (selected) 2.dp else 1.dp, color = ring, shape = Judo.Chip)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) scheme.primary else scheme.onSurfaceVariant,
        )
    }
}

/** The filled action button — gold, squishy, the one that matters. */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val (pressed, interaction) = rememberPressed()
    val scheme = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .scale(squishScale(pressed)),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        interactionSource = interaction,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
            disabledContainerColor = scheme.surfaceVariant,
            disabledContentColor = scheme.outline,
        ),
        border = BorderStroke(2.dp, scheme.onPrimary.copy(alpha = 0.16f)),
    ) {
        Text(
            label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(vertical = 6.dp),
        )
    }
}

/** Outline twin — secondary actions. */
@Composable
fun GhostButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (pressed, interaction) = rememberPressed()
    val scheme = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.scale(squishScale(pressed)),
        shape = MaterialTheme.shapes.largeIncreased,
        interactionSource = interaction,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = scheme.onSurface,
        ),
        border = BorderStroke(1.5.dp, scheme.outline),
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
    }
}

/** Belt colour as a dot. White needs a ring so it doesn't vanish on dark cards. */
fun beltColor(belt: Belt): Color = when (belt) {
    Belt.WHITE -> Color(0xFFF2F0EA)
    Belt.YELLOW -> Color(0xFFF6C24B)
    Belt.ORANGE -> Color(0xFFE8862E)
    Belt.GREEN -> Color(0xFF3E9B4F)
    Belt.BLUE -> Color(0xFF3B6FD4)
    Belt.BROWN -> Color(0xFF8A5A33)
    Belt.BLACK -> Color(0xFF1A1A1A)
    Belt.NONE -> Color(0xFF6F6B7A)
}

@Composable
fun BeltDot(belt: Belt, size: Dp = 12.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(beltColor(belt))
            .border(
                width = 1.dp,
                color = if (belt == Belt.WHITE || belt == Belt.BLACK) {
                    MaterialTheme.colorScheme.outline
                } else {
                    Color.Transparent
                },
                shape = CircleShape,
            ),
    )
}

/** Small belt label with its colour dot, e.g. "● brown · 1e kyu". */
@Composable
fun BeltBadge(belt: Belt, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        BeltDot(belt)
        Text(
            text = if (belt == Belt.NONE) {
                stringResource(R.string.belt_none)
            } else {
                "${stringResource(belt.labelRes)} · ${belt.kyu}"
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A small rounded tag (category, flag). */
@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color? = null) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background((color ?: scheme.tertiaryContainer).copy(alpha = 0.6f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color ?: scheme.onTertiaryContainer,
        )
    }
}
/** Hands a link to the browser / the YouTube app. */
fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
