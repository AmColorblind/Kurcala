package io.github.amcolorblind.kurcala

import io.github.amcolorblind.kurcala.cekirdek.Cevap
import io.github.amcolorblind.kurcala.cekirdek.Depo
import io.github.amcolorblind.kurcala.cekirdek.Fikir
import io.github.amcolorblind.kurcala.cekirdek.SoruBankasi
import io.github.amcolorblind.kurcala.cekirdek.ozetCikar
import io.github.amcolorblind.kurcala.cekirdek.ozetMetni
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CekirdekTest {

    @get:Rule val klasor = TemporaryFolder()

    private val banka = SoruBankasi.oku(File("src/main/assets/sorular.json").readText())
    private val bos = Fikir("1", "Kafe açmak istiyorum", 0)
    private val para = banka.baslik("para")!!

    @Test fun onayliSekizBaslikVar() {
        assertEquals(
            listOf("Amaç", "Kimin için", "Para", "Zaman", "İzin ve kurallar", "Gerekenler", "Riskler", "İlk adım"),
            banka.basliklar.map { it.ad },
        )
        banka.basliklar.forEach { b -> assertTrue(b.ad, b.sorular.count { it.kosul == null } >= 5) }
    }

    @Test fun soruDosyasiTutarli() {
        val idler = banka.basliklar.flatMap { b -> b.sorular.map { it.id } }
        assertEquals("tekrarlanan id", idler.size, idler.toSet().size)
        banka.basliklar.forEach { b ->
            b.sorular.forEachIndexed { i, s ->
                val k = s.kosul ?: return@forEachIndexed
                val hedef = b.sorular.take(i).firstOrNull { it.id == k.soru }
                assertTrue("${s.id}: koşul sorusu yukarıda yok", hedef != null)
                assertTrue("${s.id}: koşul cevabı seçeneklerde yok", hedef!!.secenekler.containsAll(k.cevaplar))
            }
        }
    }

    @Test fun kosulluSoruYalnizDogruCevaptaAcilir() {
        fun acikMi(f: Fikir) = para.gorunenSorular(f).any { it.id == "para2a" }
        assertTrue(!acikMi(bos))
        assertTrue(acikMi(bos.cevapla("para2", Cevap("Borç ya da kredi"))))
        assertTrue(!acikMi(bos.cevapla("para2", Cevap("Birikimim"))))
        assertTrue(!acikMi(bos.cevapla("para2", Cevap("Borç ya da kredi", bilmiyorum = true))))
    }

    @Test fun ilerlemeBilinmeyeniAyriSayar() {
        val f = bos.cevapla("para1", Cevap("Hesapladım")).cevapla("para3", Cevap(bilmiyorum = true))
        val i = para.ilerleme(f)
        assertEquals(1, i.cevaplanan)
        assertEquals(1, i.bilinmeyen)
        assertEquals(i.toplam - 2, i.bos)
    }

    @Test fun bosCevapSilinir() {
        val f = bos.cevapla("para1", Cevap(not = "x")).cevapla("para1", Cevap(not = "  "))
        assertTrue(f.cevaplar.isEmpty())
    }

    @Test fun ozetYarimkenDeCikar() {
        val f = bos.cevapla("para1", Cevap("Hesapladım", "50 bin")).cevapla("risk2", Cevap(bilmiyorum = true))
        val o = ozetCikar(banka, f)
        assertEquals(1, o.cevaplananlar.size)
        assertEquals(1, o.bilinmeyenler.size)
        assertEquals(8, o.bosBasliklar.size)
        val metin = ozetMetni(banka, f)
        assertTrue(metin.contains("Kafe açmak istiyorum"))
        assertTrue(metin.contains("50 bin"))
        assertTrue(metin.indexOf("BİLMEDİKLERİM") < metin.indexOf("CEVAPLARIM"))
    }

    @Test fun kayitGeriOkunur() {
        val depo = Depo(File(klasor.root, "f.json"))
        val fikirler = listOf(
            bos.cevapla("para1", Cevap("Hesapladım", "satır 1\n\"tırnak\"")).cevapla("para3", Cevap(bilmiyorum = true)),
            Fikir("2", "İkinci", 5),
        )
        depo.yaz(fikirler)
        depo.yaz(fikirler)
        assertEquals(fikirler, depo.oku())
    }

    @Test fun bozukKayitYedeklenir() {
        val dosya = File(klasor.root, "f.json").apply { writeText("{bozuk") }
        assertTrue(Depo(dosya).oku().isEmpty())
        assertEquals("{bozuk", File(dosya.path + ".bozuk").readText())
    }
}
