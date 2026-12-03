package io.github.amcolorblind.kurcala

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import io.github.amcolorblind.kurcala.arayuz.Gorunum
import io.github.amcolorblind.kurcala.arayuz.Metinler
import io.github.amcolorblind.kurcala.arayuz.YaziBoyu
import io.github.amcolorblind.kurcala.cekirdek.Cevap
import io.github.amcolorblind.kurcala.cekirdek.Depo
import io.github.amcolorblind.kurcala.cekirdek.Fikir
import io.github.amcolorblind.kurcala.cekirdek.SoruBankasi
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors

sealed interface Ekran {
    data object Giris : Ekran
    data class Konular(val fikirId: String) : Ekran
    data class SoruSor(val fikirId: String, val baslikId: String, val soruId: String) : Ekran
    data class OzetGor(val fikirId: String) : Ekran
}

/** Dosya yazma tek sırada ve ana iş parçacığının dışında yapılır. */
private val yazici = Executors.newSingleThreadExecutor()

class KurcalaModel(uygulama: Application) : AndroidViewModel(uygulama) {

    val banka = SoruBankasi.oku(uygulama.assets.open("sorular.json").bufferedReader().use { it.readText() })
    private val dosya = File(uygulama.filesDir, "fikirler.json")
    private val depo = Depo(dosya)
    private val tercih = uygulama.getSharedPreferences("ayarlar", 0)

    var fikirler by mutableStateOf(depo.oku())
        private set
    var gorunum by mutableStateOf(Gorunum.entries.getOrElse(tercih.getInt("gorunum", 0)) { Gorunum.TELEFON })
        private set
    var yaziBoyu by mutableStateOf(YaziBoyu.entries.getOrElse(tercih.getInt("yazi", 0)) { YaziBoyu.NORMAL })
        private set
    var yigin by mutableStateOf(listOf<Ekran>(Ekran.Giris))
        private set

    val ekran: Ekran get() = yigin.last()

    val acikFikir: Fikir?
        get() = when (val e = ekran) {
            Ekran.Giris -> null
            is Ekran.Konular -> fikir(e.fikirId)
            is Ekran.SoruSor -> fikir(e.fikirId)
            is Ekran.OzetGor -> fikir(e.fikirId)
        }

    fun fikir(id: String): Fikir? = fikirler.firstOrNull { it.id == id }

    fun gorunumSec(g: Gorunum) {
        gorunum = g
        tercih.edit().putInt("gorunum", g.ordinal).apply()
    }

    fun yaziBoyuSec(y: YaziBoyu) {
        yaziBoyu = y
        tercih.edit().putInt("yazi", y.ordinal).apply()
    }

    fun yeniFikir(metin: String) {
        val f = Fikir(UUID.randomUUID().toString(), metin.trim(), System.currentTimeMillis())
        kaydet(listOf(f) + fikirler)
        fikirAc(f.id)
    }

    fun fikirAc(id: String) {
        yigin = listOf(Ekran.Giris, Ekran.Konular(id))
    }

    fun evGit() {
        yigin = listOf(Ekran.Giris)
    }

    fun geri() {
        if (yigin.size > 1) yigin = yigin.dropLast(1)
    }

    /** Başlıkta bakılmamış ilk sorudan, hepsi bakıldıysa baştan açar. */
    fun baslikAc(fikirId: String, baslikId: String) {
        val f = fikir(fikirId) ?: return
        val sorular = banka.baslik(baslikId)?.gorunenSorular(f) ?: return
        val hedef = sorular.firstOrNull { it.id !in f.cevaplar } ?: sorular.firstOrNull() ?: return
        soruyaGit(fikirId, baslikId, hedef.id)
    }

    fun soruyaGit(fikirId: String, baslikId: String, soruId: String) {
        yigin = yigin + Ekran.SoruSor(fikirId, baslikId, soruId)
    }

    fun ozetAc(fikirId: String) {
        // Yığında özet zaten varsa ona dönülür; geri tuşu aynı ekranları tekrar tekrar gezmez.
        val i = yigin.indexOfFirst { it is Ekran.OzetGor }
        yigin = if (i >= 0) yigin.take(i + 1) else yigin + Ekran.OzetGor(fikirId)
    }

    fun sonrakiSoru() = kaydir(1)

    fun oncekiSoru() = kaydir(-1)

    private fun kaydir(yon: Int) {
        val e = ekran as? Ekran.SoruSor ?: return
        val f = fikir(e.fikirId) ?: return
        val sorular = banka.baslik(e.baslikId)?.gorunenSorular(f) ?: return
        val hedef = sorular.getOrNull(sorular.indexOfFirst { it.id == e.soruId } + yon)
        if (hedef == null) geri() else yigin = yigin.dropLast(1) + e.copy(soruId = hedef.id)
    }

    fun cevapla(fikirId: String, soruId: String, cevap: Cevap) {
        kaydet(fikirler.map { if (it.id == fikirId) it.cevapla(soruId, cevap) else it })
    }

    fun fikirSil(id: String) {
        evGit()
        kaydet(fikirler.filterNot { it.id == id })
    }

    fun hepsiniSil() {
        evGit()
        kaydet(emptyList())
        yazici.execute { File(dosya.path + ".bozuk").delete() }
    }

    private fun kaydet(yeni: List<Fikir>) {
        fikirler = yeni
        yazici.execute {
            try {
                depo.yaz(yeni)
            } catch (e: Exception) {
                Log.e("Kurcala", "kayıt yazılamadı", e)
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(getApplication(), Metinler.KAYIT_HATASI, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
