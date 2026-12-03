package io.github.amcolorblind.kurcala.arayuz

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/** Görünümü değiştirmek için yalnız bu dosyayı düzenlemek yeter. */
object Tasarim {
    val ustSerit = listOf(Color(0xFF4338CA), Color(0xFF7E22CE), Color(0xFFBE185D))

    /** Konu kutularının geçişleri; başlık sırasıyla kullanılır. Üstlerine beyaz yazı gelir. */
    val kutular = listOf(
        listOf(Color(0xFF4338CA), Color(0xFF7C3AED)),
        listOf(Color(0xFF1D4ED8), Color(0xFF0369A1)),
        listOf(Color(0xFF0F766E), Color(0xFF155E75)),
        listOf(Color(0xFFC2410C), Color(0xFF9A3412)),
        listOf(Color(0xFFBE185D), Color(0xFF86198F)),
        listOf(Color(0xFF475569), Color(0xFF1E293B)),
        listOf(Color(0xFFB91C1C), Color(0xFF7F1D1D)),
        listOf(Color(0xFF6D28D9), Color(0xFF1E40AF)),
    )

    val acikZemin = listOf(Color(0xFFEEF2FF), Color(0xFFFDF2F8))
    val koyuZemin = listOf(Color(0xFF0F0D1F), Color(0xFF21132F))

    val kose = 22.dp
    val aralik = 12.dp
    val kutuYuksekligi = 132.dp

    val acik = lightColorScheme(
        primary = Color(0xFF5B21B6), onPrimary = Color.White,
        background = Color(0xFFF5F3FF), onBackground = Color(0xFF1E1B2E),
        surface = Color.White, onSurface = Color(0xFF1E1B2E), onSurfaceVariant = Color(0xFF4B4760),
    )
    val koyu = darkColorScheme(
        primary = Color(0xFFC4B5FD), onPrimary = Color(0xFF2E1065),
        background = Color(0xFF14111F), onBackground = Color(0xFFEDE9FE),
        surface = Color(0xFF221D33), onSurface = Color(0xFFEDE9FE), onSurfaceVariant = Color(0xFFC9C3DD),
    )
}

enum class Gorunum(val ad: String) { TELEFON("Telefona uy"), ACIK("Açık"), KOYU("Koyu") }

enum class YaziBoyu(val ad: String, val carpan: Float) {
    NORMAL("Normal", 1f), BUYUK("Büyük", 1.2f), COK_BUYUK("Çok büyük", 1.4f)
}

@Composable
fun KurcalaTema(koyu: Boolean, yazi: YaziBoyu, icerik: @Composable () -> Unit) {
    val yogunluk = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(yogunluk.density, yogunluk.fontScale * yazi.carpan)) {
        MaterialTheme(colorScheme = if (koyu) Tasarim.koyu else Tasarim.acik, content = icerik)
    }
}
