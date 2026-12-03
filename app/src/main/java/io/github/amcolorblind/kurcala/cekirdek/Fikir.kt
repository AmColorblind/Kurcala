package io.github.amcolorblind.kurcala.cekirdek

data class Cevap(val secenek: String? = null, val not: String = "", val bilmiyorum: Boolean = false) {
    val bos: Boolean get() = secenek == null && not.isBlank() && !bilmiyorum
    val tamam: Boolean get() = !bilmiyorum && (secenek != null || not.isNotBlank())
}

data class Fikir(
    val id: String,
    val metin: String,
    val olusturma: Long,
    val cevaplar: Map<String, Cevap> = emptyMap(),
) {
    fun cevapla(soruId: String, cevap: Cevap): Fikir =
        copy(cevaplar = if (cevap.bos) cevaplar - soruId else cevaplar + (soruId to cevap))
}
