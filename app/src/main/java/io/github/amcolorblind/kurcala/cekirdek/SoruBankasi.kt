package io.github.amcolorblind.kurcala.cekirdek

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class Kosul(val soru: String, val cevaplar: List<String>)

data class Soru(val id: String, val metin: String, val secenekler: List<String>, val kosul: Kosul? = null)

data class Baslik(val id: String, val ad: String, val simge: String, val sorular: List<Soru>) {

    /** Koşulu sağlanan sorular. Gizli bir soruya bağlı olan da gizli kalır. */
    fun gorunenSorular(fikir: Fikir): List<Soru> {
        val gorunen = mutableListOf<Soru>()
        for (soru in sorular) {
            val k = soru.kosul
            val acik = k == null ||
                (gorunen.any { it.id == k.soru } &&
                    fikir.cevaplar[k.soru]?.let { !it.bilmiyorum && it.secenek in k.cevaplar } == true)
            if (acik) gorunen += soru
        }
        return gorunen
    }

    fun ilerleme(fikir: Fikir): Ilerleme {
        val gorunen = gorunenSorular(fikir)
        return Ilerleme(
            cevaplanan = gorunen.count { fikir.cevaplar[it.id]?.tamam == true },
            bilinmeyen = gorunen.count { fikir.cevaplar[it.id]?.bilmiyorum == true },
            toplam = gorunen.size,
        )
    }
}

data class Ilerleme(val cevaplanan: Int, val bilinmeyen: Int, val toplam: Int) {
    val bos: Int get() = toplam - cevaplanan - bilinmeyen
}

data class SoruBankasi(val basliklar: List<Baslik>) {

    fun baslik(id: String): Baslik? = basliklar.firstOrNull { it.id == id }

    companion object {
        fun oku(metin: String): SoruBankasi {
            val kok = Json.parseToJsonElement(metin).jsonObject
            return SoruBankasi(kok.getValue("basliklar").jsonArray.map { b ->
                val o = b.jsonObject
                Baslik(
                    id = o.getValue("id").yazi(),
                    ad = o.getValue("ad").yazi(),
                    simge = o.getValue("simge").yazi(),
                    sorular = o.getValue("sorular").jsonArray.map { soruOku(it) },
                )
            })
        }

        private fun soruOku(e: JsonElement): Soru {
            val o = e.jsonObject
            return Soru(
                id = o.getValue("id").yazi(),
                metin = o.getValue("metin").yazi(),
                secenekler = o["secenekler"]?.jsonArray?.map { it.yazi() } ?: emptyList(),
                kosul = o["eger"]?.jsonObject?.let { k ->
                    Kosul(k.getValue("soru").yazi(), k.getValue("cevap").jsonArray.map { it.yazi() })
                },
            )
        }

        private fun JsonElement.yazi(): String = jsonPrimitive.content
    }
}
