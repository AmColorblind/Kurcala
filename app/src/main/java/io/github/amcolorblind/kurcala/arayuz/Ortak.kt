package io.github.amcolorblind.kurcala.arayuz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UstSerit(baslik: String, menu: () -> Unit, geri: (() -> Unit)?, ozet: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().background(Brush.horizontalGradient(Tasarim.ustSerit))
            .statusBarsPadding().heightIn(min = 64.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeritDugmesi("☰", Metinler.MENU, menu)
        if (geri != null) SeritDugmesi("‹", Metinler.GERI, geri)
        Text(
            baslik, Modifier.weight(1f).padding(horizontal = 6.dp), color = Color.White,
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        if (ozet != null) {
            Button(
                onClick = ozet,
                modifier = Modifier.padding(end = 6.dp).testTag("ozetDugmesi"),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF3B0764)),
            ) { Text(Metinler.OZET, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun SeritDugmesi(simge: String, aciklama: String, tikla: () -> Unit) {
    TextButton(onClick = tikla, modifier = Modifier.semantics { contentDescription = aciklama }) {
        Text(simge, color = Color.White, fontSize = 26.sp)
    }
}

/** Renk geçişli, dokunulabilir kutu. İçindeki yazılar beyazdır. */
@Composable
fun RenkliKutu(
    renkler: List<Color>,
    modifier: Modifier = Modifier,
    tikla: (() -> Unit)? = null,
    icerik: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.clip(RoundedCornerShape(Tasarim.kose)).background(Brush.linearGradient(renkler))
            .then(if (tikla != null) Modifier.clickable(role = Role.Button, onClick = tikla) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = icerik,
    )
}

@Composable
fun DuzKutu(modifier: Modifier = Modifier, tikla: (() -> Unit)? = null, icerik: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(Tasarim.kose), shadowElevation = 2.dp) {
        Column(
            (if (tikla != null) Modifier.clickable(role = Role.Button, onClick = tikla) else Modifier).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = icerik,
        )
    }
}

@Composable
fun RenkliDugme(yazi: String, modifier: Modifier = Modifier, etkin: Boolean = true, tikla: () -> Unit) {
    Box(
        modifier.alpha(if (etkin) 1f else 0.45f).clip(RoundedCornerShape(Tasarim.kose))
            .background(Brush.horizontalGradient(Tasarim.ustSerit))
            .clickable(enabled = etkin, role = Role.Button, onClick = tikla)
            .heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(yazi, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
