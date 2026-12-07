package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BrutalTokens
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.brutalShadow
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintSoft
import com.example.ui.theme.BrutalRoseSoft
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.BrutalYellowSoft
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver

private data class FaqItem(
    val question: String,
    val answer: String
)

private val vlynciaFaqItems = listOf(
    FaqItem(
        question = "Bagaimana cara mencatat transaksi baru dan kategori kustom?",
        answer = "Ketuk tombol merah (+) di pojok kanan bawah atau tombol cepat di Beranda. Pilih tab Pengeluaran, Pemasukan, atau Transfer, masukkan nominal, pilih dompet, tanggal, serta kategori. Jika memilih kategori \"Lainnya\", kolom keterangan kategori kustom akan muncul otomatis agar Anda dapat menuliskan nama kategori sesuai kebutuhan."
    ),
    FaqItem(
        question = "Bagaimana cara mengelola dompet Tunai, Bank, dan E-Wallet?",
        answer = "Buka bagian \"Dompet Saya\" di Beranda lalu ketuk \"Kelola Dompet\" atau ketuk kartu dompet tertentu. Anda dapat memilih seluruh bank di Indonesia lengkap dengan logo dan Nomor Rekening, atau memilih e-wallet populer (GoPay, OVO, DANA, ShopeePay, LinkAja, dll.) lengkap dengan fitur pencarian dan Nomor HP/Akun."
    ),
    FaqItem(
        question = "Bagaimana cara mencatat Transfer antar Bank atau E-Wallet?",
        answer = "Pada form Catat Transaksi Baru, pilih tab \"Transfer\". Masukkan Nominal Transfer terlebih dahulu, pilih dompet asal (Bank, E-Wallet, atau Tunai), lalu lengkapi Bank/E-Wallet tujuan, Nomor Rekening atau Nomor HP tujuan, dan Nama Penerima. Saldo dompet akan langsung terhitung otomatis."
    ),
    FaqItem(
        question = "Di mana data keuangan saya disimpan? Apakah aman & offline?",
        answer = "Seluruh data transaksi, dompet, anggaran, dan target tabungan Vlyncia Money Tracker disimpan 100% lokal secara offline di database perangkat Anda (SQLite/Room). Data pribadi Anda tidak pernah dikirim ke server pihak ketiga dan tetap dapat diakses tanpa koneksi internet."
    ),
    FaqItem(
        question = "Bagaimana cara melihat grafik & membandingkan Tren Tahunan?",
        answer = "Buka tab Statistik untuk melihat Distribusi Kategori, Tren Arus Kas 6 Bulan (dapat beralih antara diagram Batang dan Garis), Tren Bulanan Januari–Desember, hingga Tren Tahunan (YoY). Di bagian Tren Tahunan, ketuk tombol \"Pilih Tahun\" untuk memilih atau menambahkan tahun mana saja secara bebas."
    ),
    FaqItem(
        question = "Bagaimana cara export laporan keuangan ke PDF?",
        answer = "Gulir ke bagian paling bawah halaman Statistik lalu ketuk tombol \"Export ke PDF\". Masukkan Nama Pemilik Laporan (misalnya Valencia) dan tentukan rentang periode secara bebas (1 bulan, 1 tahun penuh, atau lintas tahun). File PDF siap cetak akan otomatis merangkum total pemasukan, pengeluaran, arus kas bersih, rincian kategori, dan tabel seluruh transaksi."
    ),
    FaqItem(
        question = "Bagaimana cara mengatur Anggaran & Target Tabungan?",
        answer = "Buka tab Rencana. Di sub-tab Anggaran, tetapkan batas pengeluaran bulanan per kategori untuk memantau status aman/waspada. Di sub-tab Target Tabungan, buat target impian dan unggah foto barang atau tujuan impian Anda langsung dari galeri perangkat."
    ),
    FaqItem(
        question = "Bagaimana cara kerja fitur Kartu Bank & Biaya Admin Bulanan?",
        answer = "Saat menambah atau mengubah dompet bertipe Bank, pilih bank Indonesia, jenis kartu debit (GPN/Mastercard/Visa), lalu atur nominal dan tanggal potong biaya admin bulanan. Semua kartu bank tampil rapi di tab Kartu pada Kelola Dompet, dan potongan biaya admin otomatis tercatat secara offline tanpa ganda serta langsung mengurangi saldo kartu dan Total Saldo Bersih."
    )
)

private const val INSTAGRAM_URL = "https://www.instagram.com/mynameisliwirya"
private const val GITHUB_URL = "https://github.com/liwirya"

@Composable
fun InfoScreen(
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var expandedIndex by remember { mutableIntStateOf(-1) }

    val openExternalUrl: (String) -> Unit = { url ->
        val openedViaIntent = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!openedViaIntent) {
            runCatching { uriHandler.openUri(url) }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("info_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            ScreenTopHeader(
                title = stringResource(R.string.info_title),
                subtitle = stringResource(R.string.info_subtitle)
            )
        }

        // Compact App Identity Card
        item {
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                shadowOffset = BrutalTokens.ShadowMedium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.vlyncia_avatar),
                        contentDescription = stringResource(R.string.cd_vlyncia_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(BrutalTokens.BorderCard, BrutalInk, RoundedCornerShape(12.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = BrutalInk
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Offline Aplikasi",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrutalYellow)
                            .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "v1.0",
                            style = MonoSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrutalInk
                        )
                    }
                }
            }
        }

        // =====================================================================
        // BAGIAN ATAS: FAQ (FREQUENTLY ASKED QUESTIONS) — ACCORDION
        // =====================================================================
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrutalYellow)
                        .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = BrutalInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.info_faq_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = BrutalInk
                )
            }
        }

        itemsIndexed(vlynciaFaqItems) { index, faq ->
            val isExpanded = expandedIndex == index
            FaqAccordionCard(
                index = index + 1,
                item = faq,
                expanded = isExpanded,
                onToggle = {
                    expandedIndex = if (isExpanded) -1 else index
                }
            )
        }

        // =====================================================================
        // BAGIAN BAWAH: KONTAK & CREDIT PENGEMBANG
        // =====================================================================
        item {
            Spacer(Modifier.height(6.dp))
            VlynciaSurfaceCard(
                containerColor = BrutalWhite,
                shadowOffset = BrutalTokens.ShadowCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("info_developer_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.info_developer_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = BrutalInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Ikuti & kunjungi profil pengembang",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SocialLinkButton(
                            label = "Instagram",
                            containerColor = BrutalRoseSoft,
                            onClick = { openExternalUrl(INSTAGRAM_URL) },
                            testTag = "info_instagram_button",
                            modifier = Modifier.weight(1f),
                            iconContent = {
                                InstagramBrandIcon(
                                    tint = BrutalInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        )

                        SocialLinkButton(
                            label = "GitHub",
                            containerColor = BrutalMintSoft,
                            onClick = { openExternalUrl(GITHUB_URL) },
                            testTag = "info_github_button",
                            modifier = Modifier.weight(1f),
                            iconContent = {
                                GitHubBrandIcon(
                                    tint = BrutalInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        )
                    }

                    HorizontalDivider(
                        color = BrutalInk.copy(alpha = 0.2f),
                        thickness = 1.5.dp,
                        modifier = Modifier.fillMaxWidth(0.8f)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrutalYellow)
                            .border(BrutalTokens.BorderCard, BrutalInk, RoundedCornerShape(10.dp))
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                            .testTag("info_credit_text")
                    ) {
                        Text(
                            text = stringResource(R.string.info_credit_text),
                            style = MonoBodyStyle.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp
                            ),
                            color = BrutalInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FaqAccordionCard(
    index: Int,
    item: FaqItem,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "faq_chevron_$index"
    )

    VlynciaSurfaceCard(
        containerColor = if (expanded) BrutalYellowSoft else BrutalWhite,
        shadowOffset = BrutalTokens.ShadowControl,
        cornerRadius = 14.dp,
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("faq_item_$index")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (expanded) CrimsonPrimary else BrutalSand)
                        .border(BrutalTokens.BorderControl, BrutalInk, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = index.toString(),
                        style = MonoSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (expanded) BrutalWhite else BrutalInk
                    )
                }
                Text(
                    text = item.question,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 19.sp
                    ),
                    color = BrutalInk,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (expanded) BrutalWhite else BrutalSand)
                        .border(1.25.dp, BrutalInk, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "Tutup jawaban" else "Buka jawaban",
                        tint = BrutalInk,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(
                        color = BrutalInk.copy(alpha = 0.18f),
                        thickness = 1.25.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrutalWhite)
                            .border(1.25.dp, BrutalInk, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = item.answer,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                            color = BrutalInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialLinkButton(
    label: String,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .brutalShadow(cornerRadius = 13.dp, shadowOffset = 3.dp)
            .clip(shape)
            .background(BrutalWhite)
            .background(containerColor)
            .border(BrutalTokens.BorderCard, BrutalInk, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag(testTag)
            .semantics { contentDescription = "Buka $label pengembang" },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            iconContent()
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = BrutalInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InstagramBrandIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.105f
        val pad = strokeW / 2f + size.minDimension * 0.04f
        val boxSide = size.minDimension - pad * 2f

        drawRoundRect(
            color = tint,
            topLeft = Offset(pad, pad),
            size = Size(boxSide, boxSide),
            cornerRadius = CornerRadius(boxSide * 0.28f, boxSide * 0.28f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = tint,
            radius = boxSide * 0.23f,
            center = Offset(size.width / 2f, size.height / 2f),
            style = Stroke(width = strokeW)
        )
        drawCircle(
            color = tint,
            radius = strokeW * 0.62f,
            center = Offset(pad + boxSide * 0.76f, pad + boxSide * 0.24f)
        )
    }
}

@Composable
private fun GitHubBrandIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val strokeW = size.minDimension * 0.085f
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.45f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = strokeW)
        )

        val headPath = Path().apply {
            moveTo(w * 0.28f, h * 0.44f)
            lineTo(w * 0.25f, h * 0.26f)
            lineTo(w * 0.40f, h * 0.34f)
            cubicTo(w * 0.46f, h * 0.32f, w * 0.54f, h * 0.32f, w * 0.60f, h * 0.34f)
            lineTo(w * 0.75f, h * 0.26f)
            lineTo(w * 0.72f, h * 0.44f)
            cubicTo(w * 0.77f, h * 0.54f, w * 0.73f, h * 0.67f, w * 0.59f, h * 0.70f)
            lineTo(w * 0.62f, h * 0.87f)
            lineTo(w * 0.38f, h * 0.87f)
            lineTo(w * 0.41f, h * 0.70f)
            cubicTo(w * 0.27f, h * 0.67f, w * 0.23f, h * 0.54f, w * 0.28f, h * 0.44f)
            close()
        }
        drawPath(path = headPath, color = tint)

        val tailPath = Path().apply {
            moveTo(w * 0.41f, h * 0.78f)
            cubicTo(w * 0.31f, h * 0.80f, w * 0.28f, h * 0.72f, w * 0.23f, h * 0.72f)
        }
        drawPath(
            path = tailPath,
            color = tint,
            style = Stroke(width = strokeW * 0.9f, cap = StrokeCap.Round)
        )
    }
}
