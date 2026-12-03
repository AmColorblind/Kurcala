package io.github.amcolorblind.kurcala.arayuz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.amcolorblind.kurcala.Ekran
import io.github.amcolorblind.kurcala.KurcalaModel
import io.github.amcolorblind.kurcala.cekirdek.Cevap
import io.github.amcolorblind.kurcala.cekirdek.Fikir
import io.github.amcolorblind.kurcala.cekirdek.OzetSatiri
import io.github.amcolorblind.kurcala.cekirdek.ozetCikar

private val kenar = PaddingValues(16.dp)
private val aralikli = Arrangement.spacedBy(Tasarim.aralik)
private val cumleBasi = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)

@Composable
fun GirisEkrani(model: KurcalaModel) {
    var metin by rememberSaveable { mutableStateOf("") }
    LazyVerticalGrid(
        GridCells.Fixed(2), Modifier.fillMaxSize().testTag("girisIzgarasi"),
        contentPadding = kenar, verticalArrangement = aralikli, horizontalArrangement = aralikli,
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = aralikli) {
                DuzKutu {
                    Text(Metinler.FIKIR_SORUSU, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        metin, { metin = it.take(500) },
                        Modifier.fillMaxWidth().testTag("fikirGirisi"),
                        placeholder = { Text(Metinler.FIKIR_ORNEGI) },
                        minLines = 3, keyboardOptions = cumleBasi,
                    )
                }
                RenkliDugme(Metinler.BASLA, Modifier.fillMaxWidth().testTag("basla"), etkin = metin.isNotBlank()) {
                    model.yeniFikir(metin)
                    metin = ""
                }
                if (model.fikirler.isNotEmpty()) {
                    Text(Metinler.ESKI_FIKIRLER, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
        itemsIndexed(model.fikirler, key = { _, f -> f.id }) { i, f ->
            RenkliKutu(
                Tasarim.kutular[i % Tasarim.kutular.size],
                Modifier.fillMaxWidth().heightIn(min = Tasarim.kutuYuksekligi),
                { model.fikirAc(f.id) },
            ) {
                Text(f.metin, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                val cevap = f.cevaplar.values.count { it.tamam }
                val bilinmeyen = f.cevaplar.values.count { it.bilmiyorum }
                Text("✓ $cevap cevap · ❓ $bilinmeyen", color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun FikirKutusu(fikir: Fikir) {
    RenkliKutu(Tasarim.ustSerit, Modifier.fillMaxWidth()) {
        Text(fikir.metin, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun KonularEkrani(model: KurcalaModel, fikir: Fikir) {
    LazyVerticalGrid(
        GridCells.Fixed(2), Modifier.fillMaxSize().testTag("konuIzgarasi"),
        contentPadding = kenar, verticalArrangement = aralikli, horizontalArrangement = aralikli,
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = aralikli) {
                FikirKutusu(fikir)
                Text(Metinler.KONU_SEC, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        itemsIndexed(model.banka.basliklar, key = { _, b -> b.id }) { i, b ->
            val d = b.ilerleme(fikir)
            RenkliKutu(
                Tasarim.kutular[i % Tasarim.kutular.size],
                Modifier.fillMaxWidth().heightIn(min = Tasarim.kutuYuksekligi),
                { model.baslikAc(fikir.id, b.id) },
            ) {
                Text(b.simge, fontSize = 30.sp)
                Text(b.ad, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val durum = if (d.cevaplanan == d.toplam) "✓ Tamam" else "${d.cevaplanan}/${d.toplam} cevaplandı"
                Text(durum, color = Color.White, style = MaterialTheme.typography.bodySmall)
                if (d.bilinmeyen > 0) {
                    Text("❓ ${d.bilinmeyen} bilinmiyor", color = Color.White, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun SoruEkrani(model: KurcalaModel, fikir: Fikir, yer: Ekran.SoruSor) {
    val baslik = model.banka.baslik(yer.baslikId) ?: return
    val sorular = baslik.gorunenSorular(fikir)
    val sira = sorular.indexOfFirst { it.id == yer.soruId }
    val soru = sorular.getOrNull(sira) ?: return
    val cevap = fikir.cevaplar[soru.id] ?: Cevap()
    val renkler = Tasarim.kutular[model.banka.basliklar.indexOf(baslik) % Tasarim.kutular.size]
    fun yaz(yeni: Cevap) = model.cevapla(fikir.id, soru.id, yeni)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = aralikli,
    ) {
        Text("${baslik.simge} ${baslik.ad} · Soru ${sira + 1}/${sorular.size}")
        LinearProgressIndicator(progress = { (sira + 1f) / sorular.size }, modifier = Modifier.fillMaxWidth())
        RenkliKutu(renkler, Modifier.fillMaxWidth()) {
            Text(soru.metin, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        soru.secenekler.forEach { s ->
            val secili = cevap.secenek == s && !cevap.bilmiyorum
            Surface(
                Modifier.fillMaxWidth().selectable(secili, role = Role.RadioButton) {
                    yaz(cevap.copy(secenek = if (secili) null else s, bilmiyorum = false))
                },
                shape = RoundedCornerShape(Tasarim.kose),
                border = BorderStroke(if (secili) 0.dp else 1.dp, MaterialTheme.colorScheme.primary),
            ) {
                Text(
                    if (secili) "✓ $s" else s,
                    (if (secili) Modifier.background(Brush.linearGradient(renkler)) else Modifier)
                        .fillMaxWidth().padding(16.dp),
                    color = if (secili) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
        OutlinedTextField(
            cevap.not, { yaz(cevap.copy(not = it.take(2000))) },
            Modifier.fillMaxWidth().testTag("not"),
            label = { Text(Metinler.NOT) }, minLines = 2, keyboardOptions = cumleBasi,
        )
        OutlinedButton(
            onClick = {
                yaz(cevap.copy(secenek = null, bilmiyorum = true))
                model.sonrakiSoru()
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (cevap.bilmiyorum) Metinler.BILMIYORUM_SECILI else Metinler.BILMIYORUM) }
        Row(horizontalArrangement = aralikli) {
            OutlinedButton(onClick = model::oncekiSoru, modifier = Modifier.weight(1f).heightIn(min = 54.dp)) {
                Text(Metinler.ONCEKI)
            }
            RenkliDugme(if (sira == sorular.lastIndex) Metinler.BITIR else Metinler.DEVAM, Modifier.weight(1f)) {
                model.sonrakiSoru()
            }
        }
    }
}

@Composable
fun OzetEkrani(model: KurcalaModel, fikir: Fikir, kopyala: () -> Unit, paylas: () -> Unit) {
    val ozet = ozetCikar(model.banka, fikir)
    val git = { s: OzetSatiri -> model.soruyaGit(fikir.id, s.baslik.id, s.soru.id) }
    LazyColumn(Modifier.fillMaxSize().testTag("ozetListesi"), contentPadding = kenar, verticalArrangement = aralikli) {
        item { FikirKutusu(fikir) }
        item {
            Column(verticalArrangement = aralikli) {
                RenkliDugme(Metinler.KOPYALA, Modifier.fillMaxWidth(), tikla = kopyala)
                RenkliDugme(Metinler.PAYLAS, Modifier.fillMaxWidth(), tikla = paylas)
            }
        }
        if (ozet.bilinmeyenler.isEmpty() && ozet.cevaplananlar.isEmpty()) item { Text(Metinler.HENUZ_CEVAP_YOK) }
        if (ozet.bilinmeyenler.isNotEmpty()) {
            item { Bolum("${Metinler.BILMEDIKLERIN} (${ozet.bilinmeyenler.size})") }
            items(ozet.bilinmeyenler, key = { "b" + it.soru.id }) { Satir(it) { git(it) } }
        }
        if (ozet.bosBasliklar.isNotEmpty()) {
            item { Bolum(Metinler.BAKILMAYANLAR) }
            items(ozet.bosBasliklar, key = { "k" + it.first.id }) { (b, n) ->
                DuzKutu(tikla = { model.baslikAc(fikir.id, b.id) }) { Text("${b.simge} ${b.ad}: $n soru") }
            }
        }
        if (ozet.cevaplananlar.isNotEmpty()) {
            item { Bolum("${Metinler.CEVAPLARIN} (${ozet.cevaplananlar.size})") }
            items(ozet.cevaplananlar, key = { "c" + it.soru.id }) { Satir(it) { git(it) } }
        }
    }
}

@Composable
private fun Bolum(yazi: String) {
    Text(yazi, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun Satir(s: OzetSatiri, tikla: () -> Unit) {
    DuzKutu(tikla = tikla) {
        Text("${s.baslik.simge} ${s.baslik.ad}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(s.soru.metin)
        s.cevap.secenek?.let { Text(it, fontWeight = FontWeight.Bold) }
        if (s.cevap.not.isNotBlank()) Text("📝 ${s.cevap.not}", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
