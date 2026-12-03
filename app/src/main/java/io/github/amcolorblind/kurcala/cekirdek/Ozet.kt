package io.github.amcolorblind.kurcala.cekirdek

data class OzetSatiri(val baslik: Baslik, val soru: Soru, val cevap: Cevap)

data class Ozet(
    val bilinmeyenler: List<OzetSatiri>,
    val cevaplananlar: List<OzetSatiri>,
    /** Henüz cevaplanmamış sorusu olan başlıklar ve sayıları. */
    val bosBasliklar: List<Pair<Baslik, Int>>,
)

fun ozetCikar(banka: SoruBankasi, fikir: Fikir): Ozet {
    val satirlar = banka.basliklar.flatMap { b ->
        b.gorunenSorular(fikir).mapNotNull { s -> fikir.cevaplar[s.id]?.let { OzetSatiri(b, s, it) } }
    }
    return Ozet(
        bilinmeyenler = satirlar.filter { it.cevap.bilmiyorum },
        cevaplananlar = satirlar.filter { it.cevap.tamam },
        bosBasliklar = banka.basliklar.map { it to it.ilerleme(fikir).bos }.filter { it.second > 0 },
    )
}

fun ozetMetni(banka: SoruBankasi, fikir: Fikir): String {
    val ozet = ozetCikar(banka, fikir)
    return buildString {
        appendLine("Kurcala özeti")
        appendLine("Fikir: ${fikir.metin}")
        if (ozet.bilinmeyenler.isNotEmpty()) {
            appendLine()
            appendLine("BİLMEDİKLERİM")
            ozet.bilinmeyenler.forEach {
                appendLine("- [${it.baslik.ad}] ${it.soru.metin}")
                if (it.cevap.not.isNotBlank()) appendLine("  Not: ${it.cevap.not.trim()}")
            }
        }
        if (ozet.bosBasliklar.isNotEmpty()) {
            appendLine()
            appendLine("HENÜZ BAKILMAYANLAR")
            ozet.bosBasliklar.forEach { (b, n) -> appendLine("- ${b.ad}: $n soru") }
        }
        if (ozet.cevaplananlar.isNotEmpty()) {
            appendLine()
            appendLine("CEVAPLARIM")
            ozet.cevaplananlar.forEach {
                appendLine("- [${it.baslik.ad}] ${it.soru.metin}")
                it.cevap.secenek?.let { s -> appendLine("  $s") }
                if (it.cevap.not.isNotBlank()) appendLine("  Not: ${it.cevap.not.trim()}")
            }
        }
    }.trim()
}
