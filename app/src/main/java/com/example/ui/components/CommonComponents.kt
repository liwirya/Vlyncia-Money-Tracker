package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CategoryCatalog
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

/**
 * Consistent Neo-Brutalism design tokens for borders, radii, and hard offset shadows.
 */
object BrutalTokens {
    val BorderCard: Dp = 2.dp
    val BorderControl: Dp = 1.5.dp
    val RadiusCard: Dp = 14.dp
    val RadiusControl: Dp = 10.dp
    val RadiusButton: Dp = 12.dp
    val ShadowCard: Dp = 4.dp
    val ShadowControl: Dp = 2.dp
    val ShadowMedium: Dp = 3.dp
}

/**
 * Signature Neo-Brutalism modifier that reserves exact end/bottom space and draws a crisp
 * solid pitch-black hard shadow strictly matching the inner visual container bounds.
 * IMPORTANT: Always apply directly to a Box whose clip/background/border immediately follow,
 * never to a Material 3 clickable Surface (which inserts minimumInteractiveComponentSize
 * after the caller's modifier and causes the shadow to bleed outside the visible border).
 */
fun Modifier.brutalShadow(
    cornerRadius: Dp = BrutalTokens.RadiusCard,
    shadowOffset: Dp = BrutalTokens.ShadowCard,
    shadowColor: Color = BrutalInk
): Modifier = if (shadowOffset <= 0.dp) {
    this
} else {
    this
        .padding(end = shadowOffset, bottom = shadowOffset)
        .drawBehind {
            val offsetPx = shadowOffset.toPx()
            val radiusPx = cornerRadius.toPx()
            drawRoundRect(
                color = shadowColor,
                topLeft = Offset(offsetPx, offsetPx),
                size = size,
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
        }
}

@Composable
fun VlynciaSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = BrutalWhite,
    contentColor: Color = BrutalInk,
    borderColor: Color = BrutalInk,
    cornerRadius: Dp = BrutalTokens.RadiusCard,
    shadowOffset: Dp = BrutalTokens.ShadowCard,
    borderWidth: Dp = BrutalTokens.BorderCard,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .brutalShadow(
                cornerRadius = cornerRadius,
                shadowOffset = shadowOffset,
                shadowColor = borderColor
            )
            .clip(shape)
            .background(BrutalWhite)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Column(content = content)
        }
    }
}

@Composable
fun BrutalActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CrimsonPrimary,
    contentColor: Color = BrutalWhite,
    icon: ImageVector? = null,
    shadowOffset: Dp = BrutalTokens.ShadowMedium,
    height: Dp = 48.dp
) {
    val shape = RoundedCornerShape(BrutalTokens.RadiusButton)
    Box(
        modifier = modifier
            .brutalShadow(cornerRadius = BrutalTokens.RadiusButton, shadowOffset = shadowOffset)
            .height(height)
            .clip(shape)
            .background(BrutalWhite)
            .background(containerColor)
            .border(BrutalTokens.BorderCard, BrutalInk, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact Neo-Brutalist pill button (e.g., "Kelola Dompet", "Lihat Semua") with pixel-exact
 * border/shadow containment and accessible 48.dp outer touch area.
 */
@Composable
fun BrutalPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrutalYellow,
    contentColor: Color = BrutalInk,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
    shadowOffset: Dp = BrutalTokens.ShadowControl
) {
    val shape = RoundedCornerShape(BrutalTokens.RadiusControl)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.CenterEnd
    ) {
        Box(
            modifier = Modifier
                .brutalShadow(cornerRadius = BrutalTokens.RadiusControl, shadowOffset = shadowOffset)
                .clip(shape)
                .background(containerColor)
                .border(BrutalTokens.BorderControl, BrutalInk, shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.padding(
                    start = 11.dp,
                    end = if (trailingIcon != null) 7.dp else 11.dp,
                    top = 6.dp,
                    bottom = 6.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
                )
                if (trailingIcon != null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BrutalProgressBar(
    progress: Float,
    fillColor: Color = BrutalMintFill,
    trackColor: Color = BrutalSand,
    height: Dp = 11.dp,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(trackColor)
            .border(BrutalTokens.BorderControl, BrutalInk, shape)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .background(fillColor)
            )
        }
    }
}

/**
 * Compact Neo-Brutalist month switcher pill with exact border & hard shadow containment.
 */
@Composable
fun MonthSelectorPill(
    monthKey: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(BrutalTokens.RadiusButton)
    Box(
        modifier = modifier
            .brutalShadow(cornerRadius = BrutalTokens.RadiusButton, shadowOffset = BrutalTokens.ShadowMedium)
            .height(40.dp)
            .clip(shape)
            .background(BrutalWhite)
            .border(BrutalTokens.BorderCard, BrutalInk, shape),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clickable(onClick = onPreviousMonth)
                    .testTag("prev_month_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.action_prev_month),
                    tint = BrutalInk,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = DateTimeHelper.formatMonthShort(monthKey),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clickable(onClick = onNextMonth)
                    .testTag("next_month_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.action_next_month),
                    tint = BrutalInk,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Compact Neo-Brutalist year stepper pill for 12-month analytics trends.
 */
@Composable
fun YearSelectorPill(
    year: Int,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(BrutalTokens.RadiusControl)
    Box(
        modifier = modifier
            .brutalShadow(cornerRadius = BrutalTokens.RadiusControl, shadowOffset = BrutalTokens.ShadowControl)
            .height(36.dp)
            .clip(shape)
            .background(BrutalSand)
            .border(BrutalTokens.BorderControl, BrutalInk, shape),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clickable(onClick = onPreviousYear)
                    .testTag("prev_year_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.action_prev_year),
                    tint = BrutalInk,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = year.toString(),
                style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clickable(onClick = onNextYear)
                    .testTag("next_year_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.action_next_year),
                    tint = BrutalInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ScreenTopHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = BrutalInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = BrutalInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.width(10.dp))
            BrutalPillButton(
                text = actionLabel,
                onClick = onActionClick,
                containerColor = BrutalYellow,
                contentColor = BrutalInk,
                modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier
            )
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: TransactionEntity,
    walletsById: Map<Long, WalletEntity>,
    isBalanceHidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = CategoryCatalog.find(transaction.categoryKey)
    val categoryTitle = transaction.displayCategoryLabel()
    val sourceWallet = walletsById[transaction.walletId]?.name ?: "Dompet"
    val destWallet = transaction.destinationWalletId?.let { walletsById[it]?.name }
    val subtitle = buildString {
        if (transaction.transactionType == TransactionType.TRANSFER) {
            when {
                transaction.recipientName.isNotBlank() -> {
                    append("$sourceWallet → ${transaction.recipientName}")
                    if (transaction.recipientProvider.isNotBlank()) {
                        append(" (${transaction.recipientProvider}")
                        if (transaction.recipientAccountNumber.isNotBlank()) {
                            append(" • ${transaction.recipientAccountNumber}")
                        }
                        append(")")
                    }
                }
                destWallet != null -> append("$sourceWallet → $destWallet")
                else -> append(sourceWallet)
            }
            if (transaction.adminFee > 0L) {
                append(" • Admin ${CurrencyFormatter.formatRupiah(transaction.adminFee)}")
            }
        } else {
            append(sourceWallet)
        }
        if (transaction.note.isNotBlank()) {
            append(" • ")
            append(transaction.note)
        }
    }

    val amountColor = when (transaction.transactionType) {
        TransactionType.INCOME -> EmeraldIncome
        TransactionType.EXPENSE -> RoseExpense
        TransactionType.TRANSFER -> AmberWarning
    }
    val signedAmount = when (transaction.transactionType) {
        TransactionType.INCOME -> CurrencyFormatter.formatRupiah(
            transaction.amount,
            hidden = isBalanceHidden,
            showPlusSign = true
        )
        TransactionType.EXPENSE -> CurrencyFormatter.formatRupiah(
            -transaction.amount,
            hidden = isBalanceHidden
        )
        TransactionType.TRANSFER -> CurrencyFormatter.formatRupiah(
            transaction.amount,
            hidden = isBalanceHidden
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(BrutalTokens.RadiusControl))
                .background(category.color.copy(alpha = 0.22f))
                .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(BrutalTokens.RadiusControl)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = categoryTitle,
                tint = BrutalInk,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = categoryTitle,
                style = MaterialTheme.typography.titleSmall,
                color = BrutalInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = signedAmount,
                style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = DateTimeHelper.formatTime(transaction.timestamp),
                style = MonoSmallStyle,
                color = MutedSilver,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    description: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    ctaTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    VlynciaSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = BrutalWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .brutalShadow(cornerRadius = 14.dp, shadowOffset = BrutalTokens.ShadowMedium)
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BrutalYellow)
                    .border(BrutalTokens.BorderCard, BrutalInk, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrutalInk,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = BrutalInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
                textAlign = TextAlign.Center
            )
            if (ctaLabel != null && onCtaClick != null) {
                Spacer(modifier = Modifier.height(18.dp))
                BrutalActionButton(
                    text = ctaLabel,
                    onClick = onCtaClick,
                    containerColor = CrimsonPrimary,
                    contentColor = BrutalWhite,
                    icon = Icons.Rounded.Add,
                    modifier = if (ctaTestTag != null) Modifier.testTag(ctaTestTag) else Modifier
                )
            }
        }
    }
}
