package com.example.data.model

data class IndonesianEWallet(
    val id: String,
    val name: String,
    val subtitle: String,
    val domain: String,
    val brandHex: Long,
    val monogram: String,
    val isPopular: Boolean = false,
    val isOther: Boolean = false
) {
    val iconKey: String get() = "$EWALLET_ICON_PREFIX$id"

    val logoUrl: String?
        get() = if (domain.isNotBlank()) {
            "https://www.google.com/s2/favicons?domain=$domain&sz=128"
        } else null

    companion object {
        const val EWALLET_ICON_PREFIX = "ewallet:"
    }
}

object IndonesianEWalletCatalog {
    val allEWallets: List<IndonesianEWallet> = listOf(
        IndonesianEWallet(
            id = "gopay",
            name = "GoPay",
            subtitle = "PT Dompet Anak Bangsa (GoTo Financial)",
            domain = "gopay.co.id",
            brandHex = 0xFF00AED6,
            monogram = "GP",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "ovo",
            name = "OVO",
            subtitle = "PT Visionet Internasional",
            domain = "ovo.id",
            brandHex = 0xFF4C3494,
            monogram = "OVO",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "dana",
            name = "DANA",
            subtitle = "PT Espay Debit Indonesia Koe",
            domain = "dana.id",
            brandHex = 0xFF118EEA,
            monogram = "DN",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "shopeepay",
            name = "ShopeePay",
            subtitle = "PT Airpay International Indonesia",
            domain = "shopeepay.co.id",
            brandHex = 0xFFEE4D2D,
            monogram = "SP",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "linkaja",
            name = "LinkAja",
            subtitle = "PT Fintek Karya Nusantara",
            domain = "linkaja.id",
            brandHex = 0xFFE82529,
            monogram = "LA",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "astrapay",
            name = "AstraPay",
            subtitle = "PT Astra Digital Arta",
            domain = "astrapay.com",
            brandHex = 0xFF0047AB,
            monogram = "AP",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "isaku",
            name = "i.saku",
            subtitle = "PT Inti Dunia Sukses (Indomaret)",
            domain = "i-saku.com",
            brandHex = 0xFF0055A5,
            monogram = "iS",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "doku",
            name = "DOKU",
            subtitle = "PT Nusa Satu Inti Artha",
            domain = "doku.com",
            brandHex = 0xFFE1251B,
            monogram = "DK",
            isPopular = true
        ),
        IndonesianEWallet(
            id = "sakuku",
            name = "Sakuku",
            subtitle = "PT Bank Central Asia Tbk",
            domain = "bca.co.id",
            brandHex = 0xFF0066AE,
            monogram = "SK",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "motionpay",
            name = "MotionPay",
            subtitle = "PT MNC Teknologi Nusantara",
            domain = "motionpay.id",
            brandHex = 0xFF1D4ED8,
            monogram = "MP",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "kaspro",
            name = "KasPro",
            subtitle = "PT Solusi Pasti Indonesia",
            domain = "kaspro.id",
            brandHex = 0xFF16A34A,
            monogram = "KP",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "jakonepay",
            name = "JakOne Pay",
            subtitle = "PT Bank DKI",
            domain = "bankdki.co.id",
            brandHex = 0xFFDC2626,
            monogram = "JK",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "virgo",
            name = "Virgo",
            subtitle = "PT Capital Net Indonesia (Alfamart)",
            domain = "virgoku.id",
            brandHex = 0xFF7C3AED,
            monogram = "VG",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "paypro",
            name = "PayPro",
            subtitle = "PT PayPro Indonesia",
            domain = "paypro.id",
            brandHex = 0xFF0284C7,
            monogram = "PP",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "flip",
            name = "Flip",
            subtitle = "PT Fliptech Lentera Inspirasi Pertiwi",
            domain = "flip.id",
            brandHex = 0xFFFD6542,
            monogram = "FL",
            isPopular = false
        ),
        IndonesianEWallet(
            id = "other",
            name = "Lainnya",
            subtitle = "Dompet digital atau e-wallet lainnya",
            domain = "",
            brandHex = 0xFF34E59B,
            monogram = "EW",
            isPopular = false,
            isOther = true
        )
    )

    private val byId: Map<String, IndonesianEWallet> = allEWallets.associateBy { it.id }

    fun findById(id: String): IndonesianEWallet? = byId[id]

    fun findByIconKey(iconKey: String): IndonesianEWallet? {
        if (!iconKey.startsWith(IndonesianEWallet.EWALLET_ICON_PREFIX)) return null
        return byId[iconKey.removePrefix(IndonesianEWallet.EWALLET_ICON_PREFIX)]
    }
}
