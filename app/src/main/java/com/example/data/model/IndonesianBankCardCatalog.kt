package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class CardNetwork(val label: String) {
    GPN("GPN"),
    MASTERCARD("Mastercard"),
    VISA("Visa"),
    NONE("Lainnya")
}

enum class CardVisualTheme(
    val key: String,
    val startColor: Color,
    val midColor: Color,
    val endColor: Color,
    val accentColor: Color,
    val onCardText: Color = Color(0xFFFFFFFF)
) {
    BCA_BLUE("bca_blue", Color(0xFF0A4DA2), Color(0xFF0D6ECD), Color(0xFF00367A), Color(0xFF7DD3FC)),
    BCA_GOLD("bca_gold", Color(0xFFB58220), Color(0xFFDAA520), Color(0xFF7D530E), Color(0xFFFFF3B0)),
    BCA_PLATINUM("bca_platinum", Color(0xFF14171F), Color(0xFF282E3D), Color(0xFF0B0D12), Color(0xFFE2E8F0)),
    BCA_XPRESI("bca_xpresi", Color(0xFF00838F), Color(0xFF00ACC1), Color(0xFF004D61), Color(0xFFFFEB3B)),
    MANDIRI_SILVER("mandiri_silver", Color(0xFF003B73), Color(0xFF165B9E), Color(0xFF00244D), Color(0xFFFFC107)),
    MANDIRI_GOLD("mandiri_gold", Color(0xFF8C6214), Color(0xFFC59328), Color(0xFF002D5C), Color(0xFFFFE066)),
    MANDIRI_PLATINUM("mandiri_platinum", Color(0xFF171C26), Color(0xFF2C3547), Color(0xFF0E121A), Color(0xFFFACC15)),
    BRI_BLUE("bri_blue", Color(0xFF004C97), Color(0xFF0B6CD4), Color(0xFF002F6C), Color(0xFFF97316)),
    BRI_GOLD("bri_gold", Color(0xFF1C2029), Color(0xFF3A3022), Color(0xFF12141A), Color(0xFFF5B731)),
    BNI_ORANGE("bni_orange", Color(0xFF006677), Color(0xFF00838F), Color(0xFF004452), Color(0xFFFF6F00)),
    BNI_GOLD("bni_gold", Color(0xFF9A6B16), Color(0xFFC7932E), Color(0xFF5D3E08), Color(0xFFFFD84D)),
    BNI_PLATINUM("bni_platinum", Color(0xFF181C24), Color(0xFF2E3440), Color(0xFF0F1218), Color(0xFFFF8A3D)),
    CIMB_RED("cimb_red", Color(0xFFA40E1A), Color(0xFFD91E2A), Color(0xFF69060E), Color(0xFFFFD84D)),
    CIMB_DARK("cimb_dark", Color(0xFF1F1417), Color(0xFF4A131C), Color(0xFF140B0D), Color(0xFFFF6B81)),
    BSI_TEAL("bsi_teal", Color(0xFF007A74), Color(0xFF00A39D), Color(0xFF00524E), Color(0xFFF7B529)),
    BSI_GOLD("bsi_gold", Color(0xFF065E59), Color(0xFF9C761B), Color(0xFF033B38), Color(0xFFFFE066)),
    DANAMON_ORANGE("danamon_orange", Color(0xFFD4550E), Color(0xFFF37021), Color(0xFF8C3205), Color(0xFFFFE082)),
    PERMATA_GREEN("permata_green", Color(0xFF2F7D18), Color(0xFF53A829), Color(0xFF1B4F0D), Color(0xFFD9F99D)),
    OCBC_RED("ocbc_red", Color(0xFFB31217), Color(0xFFE52D27), Color(0xFF6B090C), Color(0xFFFFE082)),
    BTN_BLUE("btn_blue", Color(0xFF004E92), Color(0xFF0072CE), Color(0xFF002B5C), Color(0xFFFFD100)),
    MEGA_AMBER("mega_amber", Color(0xFFBC5A08), Color(0xFFF58220), Color(0xFF703103), Color(0xFFFFEB3B)),
    MAYBANK_GOLD("maybank_gold", Color(0xFF212121), Color(0xFF3A331C), Color(0xFF121212), Color(0xFFFFC600)),
    PANIN_BLUE("panin_blue", Color(0xFF004987), Color(0xFF006BB6), Color(0xFF002C54), Color(0xFF93C5FD)),
    UOB_NAVY("uob_navy", Color(0xFF002266), Color(0xFF003B99), Color(0xFF00143D), Color(0xFFFF4D6D)),
    SINARMAS_RED("sinarmas_red", Color(0xFFB7142C), Color(0xFFE31837), Color(0xFF730A1A), Color(0xFFFFD84D)),
    DBS_DARK("dbs_dark", Color(0xFF1C1C22), Color(0xFF3D1920), Color(0xFF121216), Color(0xFFFF3333)),
    HSBC_DARK("hsbc_dark", Color(0xFF1E1E24), Color(0xFF383842), Color(0xFF111115), Color(0xFFDB0011)),
    MUAMALAT_PURPLE("muamalat_purple", Color(0xFF4C1D95), Color(0xFF7E22CE), Color(0xFF2E1065), Color(0xFFE9D5FF)),
    BPD_BLUE("bpd_blue", Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF082F49), Color(0xFFBAE6FD)),
    JAGO_AMBER("jago_amber", Color(0xFF261C12), Color(0xFF473314), Color(0xFF17110B), Color(0xFFF5A623)),
    SEABANK_ORANGE("seabank_orange", Color(0xFFD9480F), Color(0xFFFF6B00), Color(0xFF8C2D04), Color(0xFFFFE8CC)),
    BLU_CYAN("blu_cyan", Color(0xFF006D9C), Color(0xFF00AEEF), Color(0xFF004466), Color(0xFFB2F5EA)),
    JENIUS_SKY("jenius_sky", Color(0xFF0077B6), Color(0xFF00B4D8), Color(0xFF023E8A), Color(0xFFFFD166)),
    BNC_GOLD("bnc_gold", Color(0xFF232014), Color(0xFF453D1A), Color(0xFF14120B), Color(0xFFFACC15)),
    ALLO_VIOLET("allo_violet", Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFF2E1065), Color(0xFFDDD6FE)),
    SUPERBANK_GREEN("superbank_green", Color(0xFF14532D), Color(0xFF16A34A), Color(0xFF052E16), Color(0xFF86EFAC)),
    KROM_INDIGO("krom_indigo", Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF1E1B4B), Color(0xFFC7D2FE)),
    LINE_GREEN("line_green", Color(0xFF00695C), Color(0xFF009B77), Color(0xFF003D33), Color(0xFFA7F3D0)),
    SAQU_EMERALD("saqu_emerald", Color(0xFF065F46), Color(0xFF00A859), Color(0xFF022C22), Color(0xFFFDE047)),
    CLASSIC_SLATE("classic_slate", Color(0xFF1E293B), Color(0xFF334155), Color(0xFF0F172A), Color(0xFFFFD84D));

    companion object {
        fun fromKey(key: String, fallbackBankId: String? = null): CardVisualTheme {
            entries.firstOrNull { it.key == key }?.let { return it }
            return when (fallbackBankId) {
                "bca", "bca_syariah" -> BCA_BLUE
                "mandiri", "mantap" -> MANDIRI_SILVER
                "bri", "raya" -> BRI_BLUE
                "bni" -> BNI_ORANGE
                "cimb" -> CIMB_RED
                "bsi" -> BSI_TEAL
                "danamon" -> DANAMON_ORANGE
                "permata" -> PERMATA_GREEN
                "ocbc" -> OCBC_RED
                "btn" -> BTN_BLUE
                "mega", "mega_syariah" -> MEGA_AMBER
                "maybank" -> MAYBANK_GOLD
                "panin", "panin_syariah" -> PANIN_BLUE
                "uob" -> UOB_NAVY
                "sinarmas" -> SINARMAS_RED
                "dbs" -> DBS_DARK
                "hsbc" -> HSBC_DARK
                "muamalat" -> MUAMALAT_PURPLE
                "jago" -> JAGO_AMBER
                "seabank" -> SEABANK_ORANGE
                "blu" -> BLU_CYAN
                "jenius" -> JENIUS_SKY
                "bnc" -> BNC_GOLD
                "allo" -> ALLO_VIOLET
                "superbank" -> SUPERBANK_GREEN
                "krom" -> KROM_INDIGO
                "hana" -> LINE_GREEN
                "saqu" -> SAQU_EMERALD
                else -> CLASSIC_SLATE
            }
        }
    }
}

data class BankCardPreset(
    val id: String,
    val bankId: String,
    val cardName: String,
    val supportedNetworks: List<CardNetwork>,
    val defaultNetwork: CardNetwork,
    val defaultAdminFee: Long,
    val theme: CardVisualTheme,
    val feeNote: String = ""
) {
    val isCustom: Boolean get() = id == CUSTOM_PRESET_ID

    companion object {
        const val CUSTOM_PRESET_ID = "custom_card"
    }
}

object IndonesianBankCardCatalog {
    val allPresets: List<BankCardPreset> = listOf(
        // === 1. BCA ===
        BankCardPreset("bca_blue_gpn", "bca", "Paspor BCA Blue", listOf(CardNetwork.GPN), CardNetwork.GPN, 14_000L, CardVisualTheme.BCA_BLUE, "Tarif reguler GPN"),
        BankCardPreset("bca_blue_mc", "bca", "Paspor BCA Blue", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.BCA_BLUE, "Tarif reguler Mastercard"),
        BankCardPreset("bca_gold_gpn", "bca", "Paspor BCA Gold", listOf(CardNetwork.GPN), CardNetwork.GPN, 16_000L, CardVisualTheme.BCA_GOLD, "Tarif Gold GPN"),
        BankCardPreset("bca_gold_mc", "bca", "Paspor BCA Gold", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 17_000L, CardVisualTheme.BCA_GOLD, "Tarif Gold Mastercard"),
        BankCardPreset("bca_platinum_gpn", "bca", "Paspor BCA Platinum", listOf(CardNetwork.GPN), CardNetwork.GPN, 19_000L, CardVisualTheme.BCA_PLATINUM, "Tarif Platinum GPN"),
        BankCardPreset("bca_platinum_mc", "bca", "Paspor BCA Platinum", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 20_000L, CardVisualTheme.BCA_PLATINUM, "Tarif Platinum Mastercard"),
        BankCardPreset("bca_xpresi", "bca", "Tahapan Xpresi BCA", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 10_000L, CardVisualTheme.BCA_XPRESI, "Cocok untuk anak muda"),
        BankCardPreset("bca_tapres", "bca", "Tapres BCA", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 17_000L, CardVisualTheme.BCA_GOLD, "Tabungan Prestasi"),
        BankCardPreset("bca_simpel", "bca", "Tahapan BCA SimPel", listOf(CardNetwork.GPN), CardNetwork.GPN, 0L, CardVisualTheme.BCA_XPRESI, "Bebas biaya admin pelajar"),

        // === 2. BANK MANDIRI ===
        BankCardPreset("mandiri_silver_gpn", "mandiri", "Mandiri Debit Silver", listOf(CardNetwork.GPN), CardNetwork.GPN, 14_500L, CardVisualTheme.MANDIRI_SILVER, "Tabungan + kartu GPN"),
        BankCardPreset("mandiri_silver_visa", "mandiri", "Mandiri Debit Silver", listOf(CardNetwork.VISA), CardNetwork.VISA, 17_000L, CardVisualTheme.MANDIRI_SILVER, "Tabungan + kartu Visa"),
        BankCardPreset("mandiri_gold_gpn", "mandiri", "Mandiri Debit Gold", listOf(CardNetwork.GPN), CardNetwork.GPN, 17_000L, CardVisualTheme.MANDIRI_GOLD, "Tabungan + kartu Gold GPN"),
        BankCardPreset("mandiri_gold_visa", "mandiri", "Mandiri Debit Gold", listOf(CardNetwork.VISA), CardNetwork.VISA, 19_000L, CardVisualTheme.MANDIRI_GOLD, "Tabungan + kartu Gold Visa"),
        BankCardPreset("mandiri_platinum_gpn", "mandiri", "Mandiri Debit Platinum", listOf(CardNetwork.GPN), CardNetwork.GPN, 20_000L, CardVisualTheme.MANDIRI_PLATINUM, "Tabungan + Platinum GPN"),
        BankCardPreset("mandiri_platinum_visa", "mandiri", "Mandiri Debit Platinum", listOf(CardNetwork.VISA), CardNetwork.VISA, 21_000L, CardVisualTheme.MANDIRI_PLATINUM, "Tabungan + Platinum Visa"),
        BankCardPreset("mandiri_now", "mandiri", "Mandiri Tabungan NOW", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 5_000L, CardVisualTheme.MANDIRI_SILVER, "Rekening digital Livin'"),
        BankCardPreset("mandiri_mithra_simpel", "mandiri", "Mandiri Tabungan Mithra / SimPel", listOf(CardNetwork.GPN), CardNetwork.GPN, 0L, CardVisualTheme.MANDIRI_SILVER, "Bebas admin bulanan"),

        // === 3. BRI ===
        BankCardPreset("bri_simpedes", "bri", "BRI Simpedes", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_500L, CardVisualTheme.BRI_BLUE, "Tabungan rakyat populer"),
        BankCardPreset("bri_britama_classic", "bri", "BRI BritAma Classic", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 12_000L, CardVisualTheme.BRI_BLUE, "Tarif reguler BritAma"),
        BankCardPreset("bri_britama_gold", "bri", "BRI BritAma Gold / Black", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 18_500L, CardVisualTheme.BRI_GOLD, "Limit transaksi lebih tinggi"),
        BankCardPreset("bri_britama_x", "bri", "BRI BritAma X / Muda", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 6_000L, CardVisualTheme.BRI_BLUE, "Khusus generasi muda"),
        BankCardPreset("bri_britama_bisnis", "bri", "BRI BritAma Bisnis", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 0L, CardVisualTheme.BRI_GOLD, "Gratis jika saldo min. terpenuhi (bisa diedit)"),
        BankCardPreset("bri_junio", "bri", "BRI Junio", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.BRI_BLUE, "Tabungan anak & remaja"),

        // === 4. BNI ===
        BankCardPreset("bni_taplus_muda", "bni", "BNI Taplus Muda", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 5_000L, CardVisualTheme.BNI_ORANGE, "Usia 17–35 tahun"),
        BankCardPreset("bni_taplus_silver", "bni", "BNI Taplus Silver", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.BNI_ORANGE, "Tabungan + kartu Silver"),
        BankCardPreset("bni_taplus_gold", "bni", "BNI Taplus Gold", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 18_000L, CardVisualTheme.BNI_GOLD, "Tabungan + kartu Gold"),
        BankCardPreset("bni_taplus_platinum", "bni", "BNI Taplus Platinum", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 21_000L, CardVisualTheme.BNI_PLATINUM, "Tabungan + kartu Platinum"),
        BankCardPreset("bni_taplus_bisnis", "bni", "BNI Taplus Bisnis", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 10_000L, CardVisualTheme.BNI_GOLD, "Rekening usaha & bisnis"),

        // === 5. CIMB NIAGA ===
        BankCardPreset("cimb_octo_savers", "cimb", "OCTO Savers", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 0L, CardVisualTheme.CIMB_RED, "Bebas admin sesuai saldo min. (bisa diedit)"),
        BankCardPreset("cimb_octo_savers_jr", "cimb", "OCTO Savers Jr", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 0L, CardVisualTheme.CIMB_RED, "Bebas biaya admin"),
        BankCardPreset("cimb_xtra_classic", "cimb", "Xtra Savers Classic", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 17_500L, CardVisualTheme.CIMB_RED, "Tabungan reguler CIMB"),
        BankCardPreset("cimb_xtra_gold", "cimb", "Xtra Savers Gold / Preferred", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 17_500L, CardVisualTheme.CIMB_DARK, "Kartu Gold / Preferred"),
        BankCardPreset("cimb_syariah_xtra", "cimb", "CIMB Niaga Syariah Xtra Mudharabah", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 0L, CardVisualTheme.CIMB_DARK, "Syariah bebas admin (bisa diedit)"),

        // === 6. BSI (BANK SYARIAH INDONESIA) ===
        BankCardPreset("bsi_wadiah", "bsi", "BSI Easy Wadiah", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 0L, CardVisualTheme.BSI_TEAL, "Akad Wadiah bebas admin (bisa diedit)"),
        BankCardPreset("bsi_mudharabah_silver", "bsi", "BSI Easy Mudharabah Silver", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 10_000L, CardVisualTheme.BSI_TEAL, "Akad Mudharabah Silver"),
        BankCardPreset("bsi_mudharabah_gold", "bsi", "BSI Easy Mudharabah Gold", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 12_000L, CardVisualTheme.BSI_GOLD, "Akad Mudharabah Gold"),
        BankCardPreset("bsi_mudharabah_platinum", "bsi", "BSI Easy Mudharabah Platinum", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 15_000L, CardVisualTheme.BCA_PLATINUM, "Akad Mudharabah Platinum"),

        // === 7. BANK DANAMON ===
        BankCardPreset("danamon_lebih", "danamon", "Danamon Lebih / Lebih PRO", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 0L, CardVisualTheme.DANAMON_ORANGE, "Bebas admin bersyarat (bisa diedit)"),
        BankCardPreset("danamon_classic", "danamon", "Danamon Debit Classic", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.GPN, 12_500L, CardVisualTheme.DANAMON_ORANGE, "Kartu Debit Classic"),
        BankCardPreset("danamon_gold_plat", "danamon", "Danamon Debit Gold / Platinum", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.BCA_GOLD, "Kartu Gold / Platinum"),

        // === 8. PERMATA BANK ===
        BankCardPreset("permata_me", "permata", "PermataME", listOf(CardNetwork.VISA, CardNetwork.GPN), CardNetwork.VISA, 0L, CardVisualTheme.PERMATA_GREEN, "Bebas admin digital (bisa diedit)"),
        BankCardPreset("permata_bebas", "permata", "PermataTabungan Bebas", listOf(CardNetwork.VISA, CardNetwork.GPN), CardNetwork.VISA, 17_500L, CardVisualTheme.PERMATA_GREEN, "Tabungan reguler"),
        BankCardPreset("permata_preferred", "permata", "PermataPreferred / Priority", listOf(CardNetwork.VISA), CardNetwork.VISA, 0L, CardVisualTheme.BCA_PLATINUM, "Nasabah Preferred / Priority"),

        // === 9. OCBC ===
        BankCardPreset("ocbc_nyala", "ocbc", "Nyala OCBC", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 0L, CardVisualTheme.OCBC_RED, "Bebas admin Nyala (bisa diedit)"),
        BankCardPreset("ocbc_tanda360", "ocbc", "Tanda 360 Plus", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.OCBC_RED, "Rekening multi-valas"),

        // === 10. BTN ===
        BankCardPreset("btn_batara_classic", "btn", "BTN Batara Classic", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 14_500L, CardVisualTheme.BTN_BLUE, "Tabungan BTN Batara"),
        BankCardPreset("btn_batara_gold", "btn", "BTN Batara Gold", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 17_000L, CardVisualTheme.BCA_GOLD, "Limit lebih tinggi"),
        BankCardPreset("btn_batara_platinum", "btn", "BTN Batara Platinum", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 20_000L, CardVisualTheme.BCA_PLATINUM, "Kartu Platinum BTN"),
        BankCardPreset("btn_ebatarapos", "btn", "BTN e'BATARAPOS", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.BTN_BLUE, "Tabungan hemat Pos"),

        // === 11. BANK MEGA, MAYBANK, PANIN, UOB, SINARMAS, DBS, HSBC, MUAMALAT, BCA SYARIAH, BPD ===
        BankCardPreset("mega_dana", "mega", "Bank Mega Mega Dana", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 15_000L, CardVisualTheme.MEGA_AMBER, "Tabungan reguler Mega"),
        BankCardPreset("mega_maxi", "mega", "Bank Mega Mega Maxi", listOf(CardNetwork.VISA), CardNetwork.VISA, 17_500L, CardVisualTheme.MEGA_AMBER, "Limit transaksi besar"),
        BankCardPreset("maybank_u", "maybank", "Maybank U / U iB", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 0L, CardVisualTheme.MAYBANK_GOLD, "Bebas admin digital (bisa diedit)"),
        BankCardPreset("maybank_reguler", "maybank", "Maybank Tabungan Reguler", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.MAYBANK_GOLD, "Tabungan konvensional"),
        BankCardPreset("panin_tabungan", "panin", "Panin Tabungan Panin", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.PANIN_BLUE, "Tabungan reguler Panin"),
        BankCardPreset("uob_tmrw", "uob", "UOB TMRW Everyday", listOf(CardNetwork.MASTERCARD), CardNetwork.MASTERCARD, 0L, CardVisualTheme.UOB_NAVY, "Bebas admin digital (bisa diedit)"),
        BankCardPreset("uob_one", "uob", "UOB One Account", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 15_000L, CardVisualTheme.UOB_NAVY, "Rekening reguler UOB"),
        BankCardPreset("sinarmas_simas", "sinarmas", "Tabungan Simas Gold / Silver", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 10_000L, CardVisualTheme.SINARMAS_RED, "Tabungan Bank Sinarmas"),
        BankCardPreset("sinarmas_digisave", "sinarmas", "Simas Digi Savings", listOf(CardNetwork.GPN), CardNetwork.GPN, 0L, CardVisualTheme.SINARMAS_RED, "Bebas admin digital"),
        BankCardPreset("dbs_digibank", "dbs", "digibank by DBS Savings", listOf(CardNetwork.VISA, CardNetwork.GPN), CardNetwork.VISA, 0L, CardVisualTheme.DBS_DARK, "Gratis jika saldo min. Rp5 jt (bisa diedit)"),
        BankCardPreset("hsbc_advance", "hsbc", "HSBC Advance Debit", listOf(CardNetwork.VISA), CardNetwork.VISA, 15_000L, CardVisualTheme.HSBC_DARK, "Debit HSBC Advance"),
        BankCardPreset("hsbc_premier", "hsbc", "HSBC Premier Debit", listOf(CardNetwork.VISA), CardNetwork.VISA, 0L, CardVisualTheme.HSBC_DARK, "Bebas admin nasabah Premier"),
        BankCardPreset("muamalat_wadiah", "muamalat", "Tabungan iB Hijrah Wadiah", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 0L, CardVisualTheme.MUAMALAT_PURPLE, "Akad Wadiah bebas admin"),
        BankCardPreset("muamalat_mudharabah", "muamalat", "Tabungan iB Hijrah Mudharabah", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.VISA, 10_000L, CardVisualTheme.MUAMALAT_PURPLE, "Akad Mudharabah"),
        BankCardPreset("bca_syariah_tahapan", "bca_syariah", "Tahapan iB BCA Syariah", listOf(CardNetwork.GPN, CardNetwork.MASTERCARD), CardNetwork.GPN, 10_000L, CardVisualTheme.BCA_BLUE, "Tabungan syariah BCA"),
        BankCardPreset("kb_bukopin_siaga", "kb_bukopin", "KB Bank Tabungan SiAga", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 10_000L, CardVisualTheme.MAYBANK_GOLD, "Tabungan reguler KB Bank"),

        // BPD Populer
        BankCardPreset("dki_jakone", "dki", "Bank DKI JakOne / Monas", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.OCBC_RED, "BPD DKI Jakarta"),
        BankCardPreset("bjb_tandamata", "bjb", "bank bjb Tandamata", listOf(CardNetwork.GPN), CardNetwork.GPN, 7_500L, CardVisualTheme.BPD_BLUE, "BPD Jawa Barat & Banten"),
        BankCardPreset("jateng_bima", "jateng", "Bank Jateng Tabungan Bima", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.BPD_BLUE, "BPD Jawa Tengah"),
        BankCardPreset("jatim_siklus", "jatim", "Bank Jatim Tabungan Siklus", listOf(CardNetwork.GPN), CardNetwork.GPN, 6_000L, CardVisualTheme.CIMB_RED, "BPD Jawa Timur"),
        BankCardPreset("bpd_bali_sibapa", "bpd_bali", "Bank BPD Bali Sibapa", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.BSI_TEAL, "BPD Bali"),
        BankCardPreset("sumut_martabe", "sumut", "Bank Sumut Tabungan Martabe", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.BPD_BLUE, "BPD Sumatera Utara"),
        BankCardPreset("nagari_sikoci", "nagari", "Bank Nagari Tabungan Sikoci", listOf(CardNetwork.GPN), CardNetwork.GPN, 5_000L, CardVisualTheme.BPD_BLUE, "BPD Sumatera Barat"),

        // === 12. BANK DIGITAL INDONESIA ===
        BankCardPreset("jago_visa", "jago", "Bank Jago Visa Debit (Fisik / Virtual)", listOf(CardNetwork.VISA, CardNetwork.GPN), CardNetwork.VISA, 0L, CardVisualTheme.JAGO_AMBER, "Bebas biaya admin bulanan"),
        BankCardPreset("seabank_std", "seabank", "SeaBank Indonesia", listOf(CardNetwork.GPN, CardNetwork.NONE), CardNetwork.GPN, 0L, CardVisualTheme.SEABANK_ORANGE, "Bebas biaya admin bulanan"),
        BankCardPreset("blu_debit", "blu", "blu by BCA Digital (bluDebit)", listOf(CardNetwork.MASTERCARD, CardNetwork.GPN), CardNetwork.MASTERCARD, 0L, CardVisualTheme.BLU_CYAN, "Bebas biaya admin bulanan"),
        BankCardPreset("jenius_card", "jenius", "Jenius by SMBC (m-Card / x-Card / e-Card)", listOf(CardNetwork.VISA, CardNetwork.GPN), CardNetwork.VISA, 10_000L, CardVisualTheme.JENIUS_SKY, "Feesible Rp10.000/bln (bisa diedit)"),
        BankCardPreset("bnc_neo", "bnc", "Bank Neo Commerce (BNC)", listOf(CardNetwork.GPN, CardNetwork.NONE), CardNetwork.GPN, 0L, CardVisualTheme.BNC_GOLD, "Bebas biaya admin bulanan"),
        BankCardPreset("allo_bank", "allo", "Allo Bank (Allo Prime)", listOf(CardNetwork.GPN, CardNetwork.NONE), CardNetwork.GPN, 0L, CardVisualTheme.ALLO_VIOLET, "Bebas biaya admin bulanan"),
        BankCardPreset("superbank_std", "superbank", "Superbank Indonesia", listOf(CardNetwork.GPN, CardNetwork.NONE), CardNetwork.GPN, 0L, CardVisualTheme.SUPERBANK_GREEN, "Bebas biaya admin bulanan"),
        BankCardPreset("krom_std", "krom", "Krom Bank Indonesia", listOf(CardNetwork.GPN, CardNetwork.NONE), CardNetwork.GPN, 0L, CardVisualTheme.KROM_INDIGO, "Bebas biaya admin bulanan"),
        BankCardPreset("hana_line_visa", "hana", "LINE Bank by Hana Bank", listOf(CardNetwork.VISA, CardNetwork.GPN), CardNetwork.VISA, 0L, CardVisualTheme.LINE_GREEN, "Bebas biaya admin bulanan"),
        BankCardPreset("saqu_std", "saqu", "Bank Saqu Indonesia", listOf(CardNetwork.GPN, CardNetwork.NONE), CardNetwork.GPN, 0L, CardVisualTheme.SAQU_EMERALD, "Bebas biaya admin bulanan"),
        BankCardPreset("aladin_std", "aladin", "Bank Aladin Syariah", listOf(CardNetwork.GPN), CardNetwork.GPN, 0L, CardVisualTheme.CIMB_RED, "Bebas biaya admin bulanan"),
        BankCardPreset("raya_std", "raya", "Bank Raya Digital", listOf(CardNetwork.GPN, CardNetwork.VISA), CardNetwork.GPN, 0L, CardVisualTheme.BRI_BLUE, "Bebas biaya admin bulanan")
    )

    private val byId: Map<String, BankCardPreset> = allPresets.associateBy { it.id }

    fun findById(id: String): BankCardPreset? = byId[id]

    /**
     * Returns all presets for a given bankId (including generic BPD Simpeda fallback for BPD banks),
     * always accompanied by a "Kartu Lainnya / Custom" option at the end.
     */
    fun presetsForBank(bank: IndonesianBank?): List<BankCardPreset> {
        if (bank == null) return listOf(customPresetFor(null))
        val direct = allPresets.filter { it.bankId == bank.id }
        val resolved = if (direct.isNotEmpty()) {
            direct
        } else if (bank.group == BankGroup.BPD) {
            listOf(
                BankCardPreset(
                    id = "${bank.id}_simpeda",
                    bankId = bank.id,
                    cardName = "${bank.shortName} Simpeda",
                    supportedNetworks = listOf(CardNetwork.GPN),
                    defaultNetwork = CardNetwork.GPN,
                    defaultAdminFee = 5_000L,
                    theme = CardVisualTheme.BPD_BLUE,
                    feeNote = "Tabungan BPD Simpeda (bisa diedit)"
                ),
                BankCardPreset(
                    id = "${bank.id}_reguler",
                    bankId = bank.id,
                    cardName = "${bank.shortName} Debit Reguler",
                    supportedNetworks = listOf(CardNetwork.GPN, CardNetwork.VISA),
                    defaultNetwork = CardNetwork.GPN,
                    defaultAdminFee = 7_500L,
                    theme = CardVisualTheme.BPD_BLUE,
                    feeNote = "Tarif estimasi BPD (bisa diedit)"
                )
            )
        } else {
            listOf(
                BankCardPreset(
                    id = "${bank.id}_debit_reguler",
                    bankId = bank.id,
                    cardName = "${bank.shortName} Debit Reguler",
                    supportedNetworks = listOf(CardNetwork.GPN, CardNetwork.MASTERCARD, CardNetwork.VISA),
                    defaultNetwork = CardNetwork.GPN,
                    defaultAdminFee = if (bank.group == BankGroup.DIGITAL) 0L else 10_000L,
                    theme = CardVisualTheme.fromKey("", bank.id),
                    feeNote = if (bank.group == BankGroup.DIGITAL) "Bank digital umumnya bebas admin" else "Nominal dapat disesuaikan manual"
                )
            )
        }
        return resolved + customPresetFor(bank)
    }

    fun customPresetFor(bank: IndonesianBank?): BankCardPreset = BankCardPreset(
        id = BankCardPreset.CUSTOM_PRESET_ID,
        bankId = bank?.id ?: "",
        cardName = "Kartu Lainnya / Custom",
        supportedNetworks = listOf(CardNetwork.GPN, CardNetwork.MASTERCARD, CardNetwork.VISA),
        defaultNetwork = CardNetwork.GPN,
        defaultAdminFee = 0L,
        theme = CardVisualTheme.fromKey("", bank?.id),
        feeNote = "Ketik nama kartu & biaya admin sendiri"
    )
}
