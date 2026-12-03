package io.github.amcolorblind.kurcala

import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class UygulamaTest {

    @get:Rule val kural = createEmptyComposeRule()

    private val arac = InstrumentationRegistry.getInstrumentation()
    private val baglam = arac.targetContext
    private val kayit = File(baglam.filesDir, "fikirler.json")
    private lateinit var ekran: ActivityScenario<MainActivity>

    @Before fun temizBasla() {
        kayit.delete()
        baglam.getSharedPreferences("ayarlar", 0).edit().clear().commit()
        ekran = ActivityScenario.launch(MainActivity::class.java)
    }

    @After fun kapat() = ekran.close()

    private fun fikirGir() {
        kural.onNodeWithTag("fikirGirisi").performTextInput("Kafe açmak istiyorum")
        kural.onNodeWithTag("girisIzgarasi").performScrollToNode(hasTestTag("basla"))
        kural.onNodeWithTag("basla").performClick()
    }

    private fun paraSorusunuAc() {
        kural.onNodeWithTag("konuIzgarasi").performScrollToNode(hasText("Para"))
        kural.onNodeWithText("Para").performClick()
    }

    private fun goruntu(ad: String) {
        kural.waitForIdle()
        Thread.sleep(500)
        val klasor = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        val resim = arac.uiAutomation.takeScreenshot() ?: return
        File(klasor, "$ad.png").outputStream().use { resim.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun fikirdenOzeteAkis() {
        goruntu("1-acilis")
        fikirGir()
        kural.onNodeWithText("Amaç").assertIsDisplayed()
        goruntu("2-konular")
        paraSorusunuAc()
        kural.onNodeWithText("Hesapladım").performScrollTo().performClick()
        goruntu("3-soru")
        kural.onNodeWithText("Devam ›").performScrollTo().performClick()
        kural.onNodeWithText("Bilmiyorum").performScrollTo().performClick()
        // Sorular bitmeden özet açılabilmeli.
        kural.onNodeWithTag("ozetDugmesi").performClick()
        kural.onNodeWithTag("ozetListesi").performScrollToNode(hasText("❓ Bilmediklerin (1)"))
        goruntu("4-ozet")
        kural.onNodeWithTag("ozetListesi").performScrollToNode(hasText("✓ Cevapların (1)"))
        kural.onNodeWithTag("ozetListesi").performScrollToNode(hasText("Hesapladım"))
    }

    @Test fun ozettenSoruyaGidipDonunceYiginBirikmez() {
        fikirGir()
        kural.onNodeWithTag("ozetDugmesi").performClick()
        kural.onNodeWithTag("ozetListesi").performScrollToNode(hasText("💰 Para: 5 soru", substring = true))
        kural.onNodeWithText("💰 Para: 5 soru", substring = true).performClick()
        kural.onNodeWithTag("ozetDugmesi").performClick()
        kural.onNodeWithContentDescription("Geri").performClick()
        kural.onNodeWithText("Bir konu seç").assertIsDisplayed()
    }

    @Test fun fikirKapatipAcincaDurur() {
        fikirGir()
        kural.waitUntil(5_000) { kayit.exists() && kayit.readText().contains("Kafe") }
        ekran.close()
        ekran = ActivityScenario.launch(MainActivity::class.java)
        // Her açılışta önce fikir sorulur, eskiler altında durur.
        kural.onNodeWithText("Ne yapmak istiyorsun?").assertIsDisplayed()
        kural.onNodeWithTag("girisIzgarasi").performScrollToNode(hasText("Kafe açmak istiyorum"))
        // Aynı yazı kapalı menüde de durduğu için yalnız ana ekrandaki kutu seçilir.
        kural.onNode(hasText("Kafe açmak istiyorum") and hasAnyAncestor(hasTestTag("girisIzgarasi"))).performClick()
        kural.onNodeWithText("Bir konu seç").assertIsDisplayed()
    }

    @Test fun menudenKoyuVeBuyukYazi() {
        fikirGir()
        kural.onNodeWithContentDescription("Menü").performClick()
        kural.onNodeWithText("Görünüm ve yazı boyutu").performScrollTo().performClick()
        kural.onNodeWithText("Koyu").performClick()
        kural.onNodeWithTag("yazi_COK_BUYUK").performScrollTo().performClick()
        kural.onNodeWithText("Tamam").performClick()
        goruntu("5-koyu-buyuk")
        paraSorusunuAc()
        kural.onNodeWithText("Devam ›").performScrollTo().assertIsDisplayed()
        goruntu("6-koyu-soru")
    }

    @Test fun menuAcikGorunur() {
        kural.onNodeWithContentDescription("Menü").performClick()
        kural.onNodeWithText("Hakkında").assertIsDisplayed()
        goruntu("7-menu")
        assertTrue(kural.onAllNodesWithText("＋ Yeni fikir").fetchSemanticsNodes().isNotEmpty())
    }

    @Test fun hicbirIzinIstemez() {
        val bilgi = baglam.packageManager.getPackageInfo(baglam.packageName, PackageManager.GET_PERMISSIONS)
        val sistem = bilgi.requestedPermissions.orEmpty().filter { it.startsWith("android.permission.") }
        assertTrue("istenen izinler: $sistem", sistem.isEmpty())
    }
}
