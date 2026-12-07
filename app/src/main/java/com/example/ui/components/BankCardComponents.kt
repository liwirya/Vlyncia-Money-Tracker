package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankCardPreset
import com.example.data.model.CardNetwork
import com.example.data.model.CardVisualTheme
import com.example.data.model.IndonesianBank
import com.example.data.model.IndonesianBankCardCatalog
import com.example.data.model.IndonesianBankCatalog
import com.example.data.model.WalletEntity
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MutedSilver
import com.example.util.CurrencyFormatter
import com.example.util.DateTimeHelper

/**
 * Realistic Indonesian Bank Debit Card rendered with Neo-Brutalist crisp borders & hard offset shadow.
 * Uses an opaque 3-stop bank/tier gradient so brutalShadow never bleeds through.
 */
@Composable
fun RealisticBankDebitCard(
    wallet: WalletEntity,
    globalBalanceHidden: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bank = remember(wallet.iconKey) { IndonesianBankCatalog.findByIconKey(wallet.iconKey) }
    val theme = remember(wallet.cardThemeKey, bank?.id) {
        CardVisualTheme.fromKey(wallet.cardThemeKey, bank?.id)
    }
    var localMasked by remember(wallet.id, globalBalanceHidden) {
        mutableStateOf(globalBalanceHidden)
    }
    val shape = RoundedCornerShape(16.dp)
    val gradientBrush = remember(theme) {
        Brush.linearGradient(
            colors = listOf(theme.startColor, theme.midColor, theme.endColor),
            start = Offset(0f, 0f),
            end = Offset(900f, 520f)
        )
    }
    val cardTitle = wallet.displayCardTitle()
    val holderName = wallet.cardHolderName.ifBlank { wallet.name }.uppercase()
    val networkLabel = wallet.cardNetwork.ifBlank { "DEBIT" }
    val adminScheduleText = remember(
        wallet.autoDeductAdminFee,
        wallet.monthlyAdminFee,
        wallet.adminFeeDeductionDay,
        wallet.lastAdminFeeDeductedPeriod
    ) {
        DateTimeHelper.nextAdminFeeScheduleText(
            autoDeductEnabled = wallet.autoDeductAdminFee,
            monthlyFee = wallet.monthlyAdminFee,
            configuredDay = wallet.adminFeeDeductionDay,
            lastDeductedPeriod = wallet.lastAdminFeeDeductedPeriod
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .brutalShadow(cornerRadius = 16.dp, shadowOffset = BrutalTokens.ShadowCard)
            .clip(shape)
            .background(theme.startColor)
            .background(gradientBrush)
            .border(BrutalTokens.BorderCard, BrutalInk, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("bank_debit_card_${wallet.id}")
    ) {
        // Subtle geometric sheen circles for realistic bank card depth
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = theme.accentColor.copy(alpha = 0.14f),
                radius = size.height * 0.65f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.height * 0.55f,
                center = Offset(size.width * 0.14f, size.height * 0.96f)
            )
            drawArc(
                color = theme.accentColor.copy(alpha = 0.22f),
                startAngle = 195f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(size.width * 0.45f, -size.height * 0.25f),
                size = Size(size.width * 0.72f, size.height * 1.15f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Row 1: Bank Logo + Card Title + Network Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bank != null) {
                        BankLogoBadge(bank = bank, size = 36.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(BrutalWhite)
                                .border(1.5.dp, BrutalInk, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = BrutalInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = cardTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            ),
                            color = theme.onCardText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val bankSub = if (wallet.name.equals(cardTitle, ignoreCase = true)) {
                            bank?.fullName ?: "Kartu Debit Bank"
                        } else {
                            wallet.name
                        }
                        Text(
                            text = bankSub,
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.onCardText.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                CardNetworkEmblem(networkLabel = networkLabel, accentColor = theme.accentColor)
            }

            // Row 2: Metallic EMV Chip + Contactless + Account Number + Eye Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EmvChipGraphic()
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = theme.onCardText.copy(alpha = 0.78f),
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(90f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = DateTimeHelper.formatAccountNumber(
                            raw = wallet.accountNumber,
                            hidden = localMasked
                        ),
                        style = MonoBodyStyle.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = theme.onCardText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.dp, theme.onCardText.copy(alpha = 0.45f), CircleShape)
                            .clickable { localMasked = !localMasked }
                            .testTag("card_mask_toggle_${wallet.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (localMasked) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = "Tampilkan atau sembunyikan nomor rekening & saldo",
                            tint = theme.onCardText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Row 3: Cardholder Name + Live Balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "PEMILIK KARTU",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = theme.onCardText.copy(alpha = 0.68f),
                        maxLines = 1
                    )
                    Text(
                        text = holderName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = theme.onCardText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "SALDO AKTIF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = theme.onCardText.copy(alpha = 0.68f),
                        maxLines = 1
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(wallet.balance, hidden = localMasked),
                        style = MonoTitleStyle.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (wallet.balance < 0L) Color(0xFFFFB4B4) else theme.accentColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Row 4: Monthly Admin Fee Footer Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0E1117).copy(alpha = 0.42f),
                border = BorderStroke(1.dp, theme.onCardText.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventRepeat,
                            contentDescription = null,
                            tint = theme.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = adminScheduleText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = theme.onCardText.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (wallet.monthlyAdminFee > 0L) {
                            "${CurrencyFormatter.formatRupiah(wallet.monthlyAdminFee)}/bln"
                        } else {
                            "Gratis"
                        },
                        style = MonoSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (wallet.monthlyAdminFee > 0L) theme.accentColor else Color(0xFF86EFAC),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun EmvChipGraphic() {
    Canvas(
        modifier = Modifier
            .width(38.dp)
            .height(27.dp)
    ) {
        val chipBrush = Brush.linearGradient(
            colors = listOf(Color(0xFFF6D365), Color(0xFFD4A237), Color(0xFFFDE68A)),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
        drawRoundRect(
            brush = chipBrush,
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF5A3E0A),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        val lineColor = Color(0xFF6B4A0E).copy(alpha = 0.72f)
        val stroke = 1.dp.toPx()
        // Horizontal chip traces
        drawLine(lineColor, Offset(0f, size.height * 0.36f), Offset(size.width * 0.34f, size.height * 0.36f), stroke)
        drawLine(lineColor, Offset(0f, size.height * 0.64f), Offset(size.width * 0.34f, size.height * 0.64f), stroke)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.36f), Offset(size.width, size.height * 0.36f), stroke)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.64f), Offset(size.width, size.height * 0.64f), stroke)
        // Center contact rectangle
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.34f, size.height * 0.16f),
            size = Size(size.width * 0.32f, size.height * 0.68f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke)
        )
    }
}

@Composable
private fun CardNetworkEmblem(
    networkLabel: String,
    accentColor: Color
) {
    val normalized = networkLabel.trim().uppercase()
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0E1117).copy(alpha = 0.52f),
        border = BorderStroke(1.25.dp, Color.White.copy(alpha = 0.35f))
    ) {
        when {
            normalized.contains("MASTERCARD") -> {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Canvas(modifier = Modifier.width(22.dp).height(14.dp)) {
                        val r = size.height / 2f
                        drawCircle(Color(0xFFEB001B), radius = r, center = Offset(r, r))
                        drawCircle(Color(0xFFF79E1B).copy(alpha = 0.9f), radius = r, center = Offset(size.width - r, r))
                    }
                    Text(
                        text = "MC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
            normalized.contains("VISA") -> {
                Text(
                    text = "VISA",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.2.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    maxLines = 1
                )
            }
            normalized.contains("GPN") -> {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                    )
                    Text(
                        text = "GPN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
            else -> {
                Text(
                    text = normalized.ifBlank { "DEBIT" }.take(10),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Searchable picker sheet for selecting an Indonesian Bank Debit Card preset (or Custom card).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankCardPresetPickerSheet(
    bank: IndonesianBank?,
    selectedPresetId: String,
    onDismiss: () -> Unit,
    onSelectPreset: (BankCardPreset) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    val allPresets = remember(bank?.id) {
        IndonesianBankCardCatalog.presetsForBank(bank)
    }
    val filteredPresets = remember(allPresets, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            allPresets
        } else {
            allPresets.filter { preset ->
                preset.isCustom ||
                    preset.cardName.lowercase().contains(q) ||
                    preset.defaultNetwork.label.lowercase().contains(q) ||
                    preset.feeNote.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrutalCanvas,
        contentColor = BrutalInk,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (bank != null) "Pilih Jenis Kartu ${bank.shortName}" else "Pilih Jenis Kartu Bank",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Nominal biaya admin terisi otomatis dan tetap bisa diedit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = BrutalInk
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari kartu (Blue, Gold, Platinum, GPN…)", color = MutedSilver) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = BrutalInk
                    )
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus", tint = MutedSilver)
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrutalWhite,
                    unfocusedContainerColor = BrutalWhite,
                    focusedBorderColor = BrutalInk,
                    unfocusedBorderColor = BrutalInk,
                    cursorColor = CrimsonPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_preset_search_input")
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPresets, key = { it.id }) { preset ->
                    val isSelected = selectedPresetId == preset.id
                    VlynciaSurfaceCard(
                        onClick = { onSelectPreset(preset) },
                        containerColor = if (isSelected) BrutalYellow else BrutalWhite,
                        shadowOffset = BrutalTokens.ShadowControl,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_preset_${preset.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Mini Debit Card Swatch
                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(preset.theme.startColor, preset.theme.midColor, preset.theme.endColor)
                                        )
                                    )
                                    .border(1.5.dp, BrutalInk, RoundedCornerShape(7.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CreditCard,
                                    contentDescription = null,
                                    tint = preset.theme.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = preset.cardName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrutalInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(5.dp),
                                        color = BrutalSand,
                                        border = BorderStroke(1.dp, BrutalInk)
                                    ) {
                                        Text(
                                            text = preset.defaultNetwork.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = BrutalInk,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    Text(
                                        text = if (preset.isCustom) {
                                            "Atur manual"
                                        } else if (preset.defaultAdminFee > 0L) {
                                            "${CurrencyFormatter.formatRupiah(preset.defaultAdminFee)}/bln"
                                        } else {
                                            "Bebas Biaya Admin"
                                        },
                                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                        color = if (preset.defaultAdminFee == 0L && !preset.isCustom) {
                                            Color(0xFF0D7A4D)
                                        } else {
                                            MutedSilver
                                        },
                                        maxLines = 1
                                    )
                                }
                                if (preset.feeNote.isNotBlank()) {
                                    Text(
                                        text = preset.feeNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(BrutalMintFill)
                                        .border(1.5.dp, BrutalInk, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Terpilih",
                                        tint = BrutalInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
