package io.github.amcolorblind.kurcala

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import io.github.amcolorblind.kurcala.arayuz.Gorunum
import io.github.amcolorblind.kurcala.arayuz.KurcalaTema
import io.github.amcolorblind.kurcala.arayuz.KurcalaUygulamasi

class MainActivity : ComponentActivity() {

    private val model: KurcalaModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val koyu = when (model.gorunum) {
                Gorunum.TELEFON -> isSystemInDarkTheme()
                Gorunum.ACIK -> false
                Gorunum.KOYU -> true
            }
            LaunchedEffect(koyu) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = if (koyu) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                )
            }
            KurcalaTema(koyu, model.yaziBoyu) { KurcalaUygulamasi(model, koyu) }
        }
    }
}
