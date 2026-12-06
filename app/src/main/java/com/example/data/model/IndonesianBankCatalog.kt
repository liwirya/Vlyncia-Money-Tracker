package com.example.data.model

enum class BankGroup(val label: String) {
    POPULAR("Populer"),
    BUMN("BUMN"),
    DIGITAL("Digital"),
    PRIVATE("Swasta"),
    SYARIAH("Syariah"),
    BPD("BPD"),
    FOREIGN("Asing")
}

data class IndonesianBank(
    val id: String,
    val code: String,
    val shortName: String,
    val fullName: String,
    val group: BankGroup,
    val domain: String,
    val brandHex: Long,
    val isPopular: Boolean = false
) {
    val iconKey: String get() = "$BANK_ICON_PREFIX$id"

    val logoUrl: String
        get() = "https://www.google.com/s2/favicons?domain=$domain&sz=128"

    val monogram: String
        get() {
            val cleaned = shortName
                .replace("Bank ", "", ignoreCase = true)
                .replace("BPD ", "", ignoreCase = true)
                .trim()
            return if (cleaned.length <= 4) cleaned.uppercase()
            else cleaned.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
                .ifEmpty { cleaned.take(3).uppercase() }
        }

    companion object {
        const val BANK_ICON_PREFIX = "bank:"
    }
}

object IndonesianBankCatalog {
    val allBanks: List<IndonesianBank> = listOf(
        // === BUMN / HIMBARA ===
        IndonesianBank("bri", "002", "BRI", "Bank Rakyat Indonesia (BRI)", BankGroup.BUMN, "bri.co.id", 0xFF00529C, isPopular = true),
        IndonesianBank("mandiri", "008", "Bank Mandiri", "Bank Mandiri", BankGroup.BUMN, "bankmandiri.co.id", 0xFF003D79, isPopular = true),
        IndonesianBank("bni", "009", "BNI", "Bank Negara Indonesia (BNI)", BankGroup.BUMN, "bni.co.id", 0xFFF15A22, isPopular = true),
        IndonesianBank("btn", "200", "BTN", "Bank Tabungan Negara (BTN)", BankGroup.BUMN, "btn.co.id", 0xFF0066B3, isPopular = true),

        // === BANK SWASTA UTAMA & POPULER ===
        IndonesianBank("bca", "014", "BCA", "Bank Central Asia (BCA)", BankGroup.PRIVATE, "bca.co.id", 0xFF0066AE, isPopular = true),
        IndonesianBank("cimb", "022", "CIMB Niaga", "Bank CIMB Niaga", BankGroup.PRIVATE, "cimbniaga.co.id", 0xFFD91E2A, isPopular = true),
        IndonesianBank("danamon", "011", "Danamon", "Bank Danamon Indonesia", BankGroup.PRIVATE, "danamon.co.id", 0xFFF37021, isPopular = true),
        IndonesianBank("permata", "013", "PermataBank", "Bank Permata", BankGroup.PRIVATE, "permatabank.com", 0xFF65B32E, isPopular = true),
        IndonesianBank("ocbc", "028", "OCBC", "Bank OCBC Indonesia", BankGroup.PRIVATE, "ocbc.id", 0xFFED1C24, isPopular = true),
        IndonesianBank("maybank", "016", "Maybank", "Maybank Indonesia", BankGroup.PRIVATE, "maybank.co.id", 0xFFFFC600, isPopular = true),
        IndonesianBank("jenius", "213", "Jenius / SMBC", "Bank SMBC Indonesia (BTPN / Jenius)", BankGroup.PRIVATE, "jenius.com", 0xFF00AEEF, isPopular = true),
        IndonesianBank("mega", "426", "Bank Mega", "Bank Mega", BankGroup.PRIVATE, "bankmega.com", 0xFFF58220, isPopular = true),
        IndonesianBank("panin", "019", "Panin Bank", "Bank Panin", BankGroup.PRIVATE, "panin.co.id", 0xFF006BB6),
        IndonesianBank("uob", "023", "UOB Indonesia", "Bank UOB Indonesia", BankGroup.PRIVATE, "uob.co.id", 0xFF0033A0),
        IndonesianBank("sinarmas", "153", "Bank Sinarmas", "Bank Sinarmas", BankGroup.PRIVATE, "banksinarmas.com", 0xFFE31837),
        IndonesianBank("kb_bukopin", "441", "KB Bank", "KB Bank Indonesia (Bukopin)", BankGroup.PRIVATE, "kbbank.co.id", 0xFFFFBC00),
        IndonesianBank("mayapada", "097", "Bank Mayapada", "Bank Mayapada Internasional", BankGroup.PRIVATE, "bankmayapada.com", 0xFFE31E24),
        IndonesianBank("artha_graha", "037", "Artha Graha", "Bank Artha Graha Internasional", BankGroup.PRIVATE, "arthagraha.com", 0xFF1D4ED8),
        IndonesianBank("bumi_arta", "076", "Bank Bumi Arta", "Bank Bumi Arta", BankGroup.PRIVATE, "bankbba.co.id", 0xFF16A34A),
        IndonesianBank("capital", "054", "Bank Capital", "Bank Capital Indonesia", BankGroup.PRIVATE, "bankcapital.co.id", 0xFF2563EB),
        IndonesianBank("jtrust", "095", "J Trust Bank", "Bank JTrust Indonesia", BankGroup.PRIVATE, "jtrustbank.co.id", 0xFF0EA5E9),
        IndonesianBank("mestika", "151", "Bank Mestika", "Bank Mestika Dharma", BankGroup.PRIVATE, "bankmestika.co.id", 0xFF0284C7),
        IndonesianBank("shinhan", "152", "Shinhan Bank", "Bank Shinhan Indonesia", BankGroup.PRIVATE, "shinhan.co.id", 0xFF0046FF),
        IndonesianBank("maspion", "157", "Bank Maspion", "Bank Maspion Indonesia", BankGroup.PRIVATE, "bankmaspion.co.id", 0xFFE11D48),
        IndonesianBank("ganesha", "161", "Bank Ganesha", "Bank Ganesha", BankGroup.PRIVATE, "bankganesha.co.id", 0xFFDC2626),
        IndonesianBank("icbc", "164", "ICBC Indonesia", "Bank ICBC Indonesia", BankGroup.PRIVATE, "icbc.co.id", 0xFFC8102E),
        IndonesianBank("qnb", "167", "QNB Indonesia", "Bank QNB Indonesia", BankGroup.PRIVATE, "qnb.co.id", 0xFF6B21A8),
        IndonesianBank("woori", "212", "Woori Saudara", "Bank Woori Saudara Indonesia", BankGroup.PRIVATE, "bankwoorisaudara.com", 0xFF0284C7),
        IndonesianBank("hana", "484", "LINE / KEB Hana", "Bank KEB Hana Indonesia (LINE Bank)", BankGroup.PRIVATE, "hanabank.co.id", 0xFF009B77, isPopular = true),
        IndonesianBank("mnc", "485", "MotionBank MNC", "Bank MNC Internasional (MotionBank)", BankGroup.PRIVATE, "mncbank.co.id", 0xFF1D4ED8),
        IndonesianBank("nobu", "503", "Nobu Bank", "Bank Nationalnobu", BankGroup.PRIVATE, "nobubank.com", 0xFF0369A1),
        IndonesianBank("ina", "513", "Bank Ina", "Bank Ina Perdana", BankGroup.PRIVATE, "bankina.co.id", 0xFF1D4ED8),
        IndonesianBank("sampoerna", "523", "Bank Sampoerna", "Bank Sahabat Sampoerna", BankGroup.PRIVATE, "banksampoerna.com", 0xFF15803D),
        IndonesianBank("oke", "526", "Bank Oke", "Bank Oke Indonesia", BankGroup.PRIVATE, "okbank.co.id", 0xFFEA580C),
        IndonesianBank("mas", "548", "Bank MAS", "Bank Multiarta Sentosa", BankGroup.PRIVATE, "bankmas.co.id", 0xFF0F766E),
        IndonesianBank("hibank", "553", "hibank", "Bank Hibank Indonesia (Mayora)", BankGroup.PRIVATE, "hibank.co.id", 0xFF0EA5E9),
        IndonesianBank("index", "555", "Bank Index", "Bank Index Selindo", BankGroup.PRIVATE, "bankindex.co.id", 0xFF1E40AF),
        IndonesianBank("mantap", "564", "Bank Mandiri Taspen", "Bank Mandiri Taspen (Mantap)", BankGroup.PRIVATE, "bankmandiritaspen.co.id", 0xFF003D79),
        IndonesianBank("victoria", "566", "Bank Victoria", "Bank Victoria International", BankGroup.PRIVATE, "victoriabank.co.id", 0xFFB91C1C),
        IndonesianBank("amar", "531", "Amar Bank", "Bank Amar Indonesia (Tunaiku)", BankGroup.PRIVATE, "amarbank.co.id", 0xFF0284C7),
        IndonesianBank("prima", "520", "Prima Master", "Prima Master Bank", BankGroup.PRIVATE, "primamasterbank.co.id", 0xFF475569),
        IndonesianBank("raya", "494", "Bank Raya", "Bank Raya Indonesia (BRI Agro)", BankGroup.PRIVATE, "bankraya.co.id", 0xFF1D4ED8),

        // === BANK DIGITAL ===
        IndonesianBank("jago", "542", "Bank Jago", "Bank Jago", BankGroup.DIGITAL, "jago.com", 0xFFF5A623, isPopular = true),
        IndonesianBank("seabank", "535", "SeaBank", "SeaBank Indonesia", BankGroup.DIGITAL, "seabank.co.id", 0xFFFF6B00, isPopular = true),
        IndonesianBank("blu", "501", "blu by BCA", "Bank Digital BCA (blu)", BankGroup.DIGITAL, "blubybcadigital.id", 0xFF00AEEF, isPopular = true),
        IndonesianBank("bnc", "490", "Bank Neo (BNC)", "Bank Neo Commerce (neobank)", BankGroup.DIGITAL, "bankneocommerce.co.id", 0xFFFACC15, isPopular = true),
        IndonesianBank("allo", "567", "Allo Bank", "Allo Bank Indonesia", BankGroup.DIGITAL, "allobank.com", 0xFF7C3AED, isPopular = true),
        IndonesianBank("superbank", "562", "Superbank", "Superbank Indonesia", BankGroup.DIGITAL, "superbank.id", 0xFF22C55E, isPopular = true),
        IndonesianBank("krom", "459", "Krom Bank", "Krom Bank Indonesia", BankGroup.DIGITAL, "krom.id", 0xFF6366F1),
        IndonesianBank("saqu", "472", "Bank Saqu", "Bank Saqu (Bank Jasa Jakarta)", BankGroup.DIGITAL, "banksaqu.co.id", 0xFF00A859),
        IndonesianBank("aladin", "947", "Bank Aladin", "Bank Aladin Syariah", BankGroup.DIGITAL, "aladinbank.id", 0xFFEC4899),

        // === BANK UMUM SYARIAH ===
        IndonesianBank("bsi", "451", "BSI", "Bank Syariah Indonesia (BSI)", BankGroup.SYARIAH, "bankbsi.co.id", 0xFF00A39D, isPopular = true),
        IndonesianBank("muamalat", "147", "Bank Muamalat", "Bank Muamalat Indonesia", BankGroup.SYARIAH, "bankmuamalat.co.id", 0xFF7E22CE),
        IndonesianBank("bca_syariah", "536", "BCA Syariah", "Bank BCA Syariah", BankGroup.SYARIAH, "bcasyariah.co.id", 0xFF0066AE),
        IndonesianBank("mega_syariah", "506", "Mega Syariah", "Bank Mega Syariah", BankGroup.SYARIAH, "megasyariah.co.id", 0xFF059669),
        IndonesianBank("kb_syariah", "521", "KB Bukopin Syariah", "Bank KB Bukopin Syariah", BankGroup.SYARIAH, "kbbukopinsyariah.com", 0xFF10B981),
        IndonesianBank("panin_syariah", "517", "Panin Dubai Syariah", "Bank Panin Dubai Syariah", BankGroup.SYARIAH, "pdsb.co.id", 0xFF0284C7),
        IndonesianBank("btpn_syariah", "547", "BTPN Syariah", "Bank BTPN Syariah", BankGroup.SYARIAH, "btpnsyariah.com", 0xFFF97316),
        IndonesianBank("bjb_syariah", "425", "bjb syariah", "Bank BJB Syariah", BankGroup.SYARIAH, "bjbsyariah.co.id", 0xFF0369A1),
        IndonesianBank("victoria_syariah", "405", "Victoria Syariah", "Bank Victoria Syariah", BankGroup.SYARIAH, "bankvictoriasyariah.co.id", 0xFF16A34A),

        // === BANK PEMBANGUNAN DAERAH (27 BPD SELURUH INDONESIA) ===
        IndonesianBank("bjb", "110", "bank bjb", "Bank BJB (Jawa Barat & Banten)", BankGroup.BPD, "bankbjb.co.id", 0xFF005DAA),
        IndonesianBank("dki", "111", "Bank DKI", "Bank DKI (DKI Jakarta)", BankGroup.BPD, "bankdki.co.id", 0xFFDC2626),
        IndonesianBank("diy", "112", "Bank BPD DIY", "Bank BPD DIY (Yogyakarta)", BankGroup.BPD, "bpddiy.co.id", 0xFF0284C7),
        IndonesianBank("jateng", "113", "Bank Jateng", "Bank Jateng (Jawa Tengah)", BankGroup.BPD, "bankjateng.co.id", 0xFF1D4ED8),
        IndonesianBank("jatim", "114", "Bank Jatim", "Bank Jatim (Jawa Timur)", BankGroup.BPD, "bankjatim.co.id", 0xFFE11D48),
        IndonesianBank("jambi", "115", "Bank Jambi", "Bank Jambi", BankGroup.BPD, "bankjambi.co.id", 0xFF0369A1),
        IndonesianBank("aceh", "116", "Bank Aceh Syariah", "Bank Aceh Syariah", BankGroup.BPD, "bankaceh.co.id", 0xFF15803D),
        IndonesianBank("sumut", "117", "Bank Sumut", "Bank Sumut (Sumatera Utara)", BankGroup.BPD, "banksumut.co.id", 0xFF0284C7),
        IndonesianBank("nagari", "118", "Bank Nagari", "Bank Nagari (Sumatera Barat)", BankGroup.BPD, "banknagari.co.id", 0xFF2563EB),
        IndonesianBank("brk_syariah", "119", "BRK Syariah", "Bank Riau Kepri Syariah", BankGroup.BPD, "brksyariah.co.id", 0xFF16A34A),
        IndonesianBank("sumselbabel", "120", "Bank Sumsel Babel", "Bank Sumsel Babel", BankGroup.BPD, "banksumselbabel.com", 0xFF0284C7),
        IndonesianBank("lampung", "121", "Bank Lampung", "Bank Lampung", BankGroup.BPD, "banklampung.co.id", 0xFF1D4ED8),
        IndonesianBank("kalsel", "122", "Bank Kalsel", "Bank Kalsel (Kalimantan Selatan)", BankGroup.BPD, "bankkalsel.co.id", 0xFF0EA5E9),
        IndonesianBank("kalbar", "123", "Bank Kalbar", "Bank Kalbar (Kalimantan Barat)", BankGroup.BPD, "bankkalbar.co.id", 0xFF0284C7),
        IndonesianBank("kaltimtara", "124", "Bankaltimtara", "Bankaltimtara (Kaltim & Kaltara)", BankGroup.BPD, "bankaltimtara.co.id", 0xFF15803D),
        IndonesianBank("kalteng", "125", "Bank Kalteng", "Bank Kalteng (Kalimantan Tengah)", BankGroup.BPD, "bankkalteng.co.id", 0xFF059669),
        IndonesianBank("sulselbar", "126", "Bank Sulselbar", "Bank Sulselbar (Sulsel & Sulbar)", BankGroup.BPD, "banksulselbar.co.id", 0xFF0369A1),
        IndonesianBank("sulutgo", "127", "Bank SulutGo", "Bank SulutGo (Sulut & Gorontalo)", BankGroup.BPD, "banksulutgo.co.id", 0xFFDC2626),
        IndonesianBank("ntb_syariah", "128", "Bank NTB Syariah", "Bank NTB Syariah", BankGroup.BPD, "bankntbsyariah.co.id", 0xFF0D9488),
        IndonesianBank("bpd_bali", "129", "Bank BPD Bali", "Bank BPD Bali", BankGroup.BPD, "bpdbali.co.id", 0xFF0F766E),
        IndonesianBank("ntt", "130", "Bank NTT", "Bank NTT (Nusa Tenggara Timur)", BankGroup.BPD, "bpdntt.co.id", 0xFF2563EB),
        IndonesianBank("maluku", "131", "Bank Maluku Malut", "Bank Maluku Malut", BankGroup.BPD, "bankmalukumalut.co.id", 0xFF0284C7),
        IndonesianBank("papua", "132", "Bank Papua", "Bank Papua", BankGroup.BPD, "bankpapua.co.id", 0xFF1D4ED8),
        IndonesianBank("bengkulu", "133", "Bank Bengkulu", "Bank Bengkulu", BankGroup.BPD, "bankbengkulu.co.id", 0xFF0369A1),
        IndonesianBank("sulteng", "134", "Bank Sulteng", "Bank Sulteng (Sulawesi Tengah)", BankGroup.BPD, "banksulteng.co.id", 0xFFDC2626),
        IndonesianBank("sultra", "135", "Bank Sultra", "Bank Sultra (Sulawesi Tenggara)", BankGroup.BPD, "banksultra.co.id", 0xFFB91C1C),
        IndonesianBank("banten", "137", "Bank Banten", "Bank Banten", BankGroup.BPD, "bankbanten.co.id", 0xFF0F766E),

        // === BANK ASING & CAMPURAN ===
        IndonesianBank("dbs", "046", "DBS Indonesia", "Bank DBS Indonesia (digibank)", BankGroup.FOREIGN, "dbs.id", 0xFFFF3333, isPopular = true),
        IndonesianBank("hsbc", "087", "HSBC Indonesia", "Bank HSBC Indonesia", BankGroup.FOREIGN, "hsbc.co.id", 0xFFDB0011),
        IndonesianBank("stanchart", "050", "Standard Chartered", "Standard Chartered Bank", BankGroup.FOREIGN, "sc.com", 0xFF0072AA),
        IndonesianBank("citibank", "031", "Citibank", "Citibank Indonesia", BankGroup.FOREIGN, "citibank.co.id", 0xFF003B70),
        IndonesianBank("mufg", "042", "MUFG Bank", "MUFG Bank Indonesia", BankGroup.FOREIGN, "mufg.jp", 0xFFD6001C),
        IndonesianBank("anz", "061", "ANZ Indonesia", "Bank ANZ Indonesia", BankGroup.FOREIGN, "anz.com", 0xFF007DBA),
        IndonesianBank("boc", "069", "Bank of China", "Bank of China (Hong Kong)", BankGroup.FOREIGN, "bankofchina.co.id", 0xFFB91C1C),
        IndonesianBank("ccb", "036", "CCB Indonesia", "Bank China Construction Bank Indonesia", BankGroup.FOREIGN, "idn.ccb.com", 0xFF005BAC),
        IndonesianBank("jpmorgan", "032", "J.P. Morgan", "JPMorgan Chase Bank Indonesia", BankGroup.FOREIGN, "jpmorgan.com", 0xFF64748B),
        IndonesianBank("bnp", "057", "BNP Paribas", "Bank BNP Paribas Indonesia", BankGroup.FOREIGN, "bnpparibas.co.id", 0xFF00915A),
        IndonesianBank("ctbc", "949", "CTBC Indonesia", "Bank CTBC Indonesia", BankGroup.FOREIGN, "ctbcbank.co.id", 0xFF0F766E),
        IndonesianBank("ibk", "945", "IBK Indonesia", "Bank IBK Indonesia", BankGroup.FOREIGN, "ibk.co.id", 0xFF1D4ED8),
        IndonesianBank("sbi", "498", "Bank SBI", "Bank SBI Indonesia", BankGroup.FOREIGN, "sbiindo.com", 0xFF2563EB),
        IndonesianBank("boi", "146", "Bank of India", "Bank of India Indonesia", BankGroup.FOREIGN, "boiindonesia.co.id", 0xFFF97316),
        IndonesianBank("resona", "047", "Resona Perdania", "Bank Resona Perdania", BankGroup.FOREIGN, "perdania.co.id", 0xFF16A34A),
        IndonesianBank("mizuho", "048", "Mizuho Indonesia", "Bank Mizuho Indonesia", BankGroup.FOREIGN, "mizuhogroup.com", 0xFF1E3A8A),
        IndonesianBank("deutsche", "067", "Deutsche Bank", "Deutsche Bank Indonesia", BankGroup.FOREIGN, "db.com", 0xFF0018A8)
    )

    private val byId: Map<String, IndonesianBank> = allBanks.associateBy { it.id }

    fun findById(id: String): IndonesianBank? = byId[id]

    fun findByIconKey(iconKey: String): IndonesianBank? {
        if (!iconKey.startsWith(IndonesianBank.BANK_ICON_PREFIX)) return null
        val id = iconKey.removePrefix(IndonesianBank.BANK_ICON_PREFIX)
        return byId[id]
    }
}
