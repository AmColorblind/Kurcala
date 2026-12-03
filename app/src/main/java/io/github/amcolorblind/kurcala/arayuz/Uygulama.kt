package io.github.amcolorblind.kurcala.arayuz

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.amcolorblind.kurcala.Ekran
import io.github.amcolorblind.kurcala.KurcalaModel
import io.github.amcolorblind.kurcala.cekirdek.Fikir
import io.github.amcolorblind.kurcala.cekirdek.ozetMetni
import kotlinx.coroutines.launch

private enum class Pencere { YOK, GORUNUM, FIKIR_SIL, HEPSINI_SIL, HAKKINDA }

@Composable
fun KurcalaUygulamasi(model: KurcalaModel, koyu: Boolean) {
    val menu = rememberDrawerState(DrawerValue.Closed)
    val kapsam = rememberCoroutineScope()
    val odak = LocalFocusManager.current
    val baglam = LocalContext.current
    var pencere by remember { mutableStateOf(Pencere.YOK) }
    val fikir = model.acikFikir

    fun kopyala(f: Fikir) {
        val pano = baglam.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        pano.setPrimaryClip(ClipData.newPlainText(Metinler.OZET, ozetMetni(model.banka, f)))
        Toast.makeText(baglam, Metinler.KOPYALANDI, Toast.LENGTH_SHORT).show()
    }

    fun paylas(f: Fikir) {
        val gonder = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, ozetMetni(model.banka, f))
        baglam.startActivity(Intent.createChooser(gonder, Metinler.PAYLAS))
    }

    fun sec(is_: () -> Unit) {
        kapsam.launch { menu.close() }
        is_()
    }

    BackHandler(enabled = model.yigin.size > 1) { model.geri() }

    ModalNavigationDrawer(
        drawerState = menu,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    RenkliKutu(Tasarim.ustSerit, Modifier.fillMaxWidth()) {
                        Text(Metinler.UYGULAMA, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    MenuSatiri(Metinler.YENI_FIKIR) { sec { model.evGit() } }
                    if (fikir != null) {
                        MenuSatiri("📋 ${Metinler.OZET}") { sec { model.ozetAc(fikir.id) } }
                        MenuSatiri(Metinler.KOPYALA) { sec { kopyala(fikir) } }
                        MenuSatiri(Metinler.PAYLAS) { sec { paylas(fikir) } }
                        MenuSatiri(Metinler.BU_FIKRI_SIL) { sec { pencere = Pencere.FIKIR_SIL } }
                    }
                    HorizontalDivider()
                    MenuSatiri(Metinler.GORUNUM) { sec { pencere = Pencere.GORUNUM } }
                    MenuSatiri(Metinler.HEPSINI_SIL) { sec { pencere = Pencere.HEPSINI_SIL } }
                    MenuSatiri(Metinler.HAKKINDA) { sec { pencere = Pencere.HAKKINDA } }
                    if (model.fikirler.isNotEmpty()) {
                        HorizontalDivider()
                        Text(Metinler.KAYITLI, Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                        model.fikirler.forEach { f ->
                            MenuSatiri(f.metin, secili = f.id == fikir?.id) { sec { model.fikirAc(f.id) } }
                        }
                    }
                }
            }
        },
    ) {
        Surface(
            Modifier.fillMaxSize().background(Brush.verticalGradient(if (koyu) Tasarim.koyuZemin else Tasarim.acikZemin)),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Column {
                UstSerit(
                    baslik = if (model.ekran is Ekran.OzetGor) Metinler.OZET else Metinler.UYGULAMA,
                    menu = {
                        odak.clearFocus()
                        kapsam.launch { menu.open() }
                    },
                    geri = if (model.yigin.size > 1) ({ odak.clearFocus(); model.geri() }) else null,
                    ozet = if (fikir != null && model.ekran !is Ekran.OzetGor) {
                        { odak.clearFocus(); model.ozetAc(fikir.id) }
                    } else null,
                )
                Box(Modifier.weight(1f).fillMaxWidth().navigationBarsPadding().imePadding()) {
                    val e = model.ekran
                    when {
                        fikir == null -> GirisEkrani(model)
                        e is Ekran.Konular -> KonularEkrani(model, fikir)
                        e is Ekran.SoruSor -> key(e.soruId) { SoruEkrani(model, fikir, e) }
                        else -> OzetEkrani(model, fikir, { kopyala(fikir) }, { paylas(fikir) })
                    }
                }
            }
        }
    }

    // Menü açıkken geri tuşu önce menüyü kapatır.
    BackHandler(enabled = menu.isOpen) { kapsam.launch { menu.close() } }

    val kapat = { pencere = Pencere.YOK }
    when (pencere) {
        Pencere.YOK -> Unit
        Pencere.GORUNUM -> GorunumPenceresi(model, kapat)
        Pencere.FIKIR_SIL -> Onay(Metinler.BU_FIKRI_SIL, kapat) { fikir?.let { model.fikirSil(it.id) } }
        Pencere.HEPSINI_SIL -> Onay(Metinler.HEPSINI_SIL, kapat) { model.hepsiniSil() }
        Pencere.HAKKINDA -> AlertDialog(
            onDismissRequest = kapat,
            confirmButton = { TextButton(onClick = kapat) { Text(Metinler.TAMAM) } },
            title = { Text(Metinler.UYGULAMA) },
            text = { Text(Metinler.HAKKINDA_METNI, Modifier.verticalScroll(rememberScrollState())) },
        )
    }
}

@Composable
private fun MenuSatiri(yazi: String, secili: Boolean = false, tikla: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(yazi, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        selected = secili,
        onClick = tikla,
    )
}

@Composable
private fun Onay(baslik: String, kapat: () -> Unit, onayla: () -> Unit) {
    AlertDialog(
        onDismissRequest = kapat,
        title = { Text(baslik) },
        text = { Text(Metinler.SILINSIN_MI) },
        confirmButton = { TextButton(onClick = { onayla(); kapat() }) { Text(Metinler.SIL) } },
        dismissButton = { TextButton(onClick = kapat) { Text(Metinler.VAZGEC) } },
    )
}

@Composable
private fun GorunumPenceresi(model: KurcalaModel, kapat: () -> Unit) {
    AlertDialog(
        onDismissRequest = kapat,
        confirmButton = { TextButton(onClick = kapat) { Text(Metinler.TAMAM) } },
        title = { Text(Metinler.GORUNUM) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Gorunum.entries.forEach { g -> Secim(g.ad, model.gorunum == g) { model.gorunumSec(g) } }
                HorizontalDivider()
                YaziBoyu.entries.forEach { y -> Secim(y.ad, model.yaziBoyu == y, "yazi_${y.name}") { model.yaziBoyuSec(y) } }
            }
        },
    )
}

@Composable
private fun Secim(yazi: String, secili: Boolean, etiket: String = yazi, tikla: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().testTag(etiket).selectable(secili, role = Role.RadioButton, onClick = tikla).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(secili, onClick = null)
        Text(yazi, Modifier.padding(start = 12.dp))
    }
}
