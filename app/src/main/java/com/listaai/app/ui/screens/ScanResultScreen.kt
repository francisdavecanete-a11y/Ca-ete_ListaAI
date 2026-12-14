package com.listaai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.ListaCard
import com.listaai.app.ui.components.NeutralButton
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.components.SectionLabel
import com.listaai.app.ui.components.pesos
import com.listaai.app.ui.theme.Green
import com.listaai.app.ui.theme.GreenBg
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface

@Composable
fun ScanResultScreen(
    vm: AppViewModel,
    onDone: () -> Unit,
    onHistory: () -> Unit,
) {
    val drafts by vm.scanDraft.collectAsState()
    val saved = drafts.filter { it.name.isNotBlank() && (it.amount.toDoubleOrNull() ?: 0.0) > 0.0 }
    val total = saved.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Saved", onBack = onDone)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(18.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Green,
                    modifier = Modifier
                        .size(88.dp)
                        .background(GreenBg, CircleShape)
                        .padding(20.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text("All saved!", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (saved.size == 1) "1 utang entry was added to your list."
                    else "${saved.size} utang entries were added to your list.",
                    color = Muted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
            }

            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel("Saved entries", Modifier.weight(1f))
                        Text(pesos(total), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(12.dp))
                    saved.forEachIndexed { index, entry ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                if (entry.item.isNotBlank()) {
                                    Text(entry.item, color = Muted, fontSize = 12.5.sp)
                                }
                            }
                            Text(pesos(entry.amount.toDoubleOrNull() ?: 0.0), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                        if (index != saved.lastIndex) {
                            androidx.compose.foundation.layout.Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Line)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            PrimaryButton(text = "Back to home", height = 58.dp, onClick = onDone)
            Spacer(Modifier.height(12.dp))
            NeutralButton(text = "View scan history", height = 54.dp, onClick = onHistory)
            Spacer(Modifier.height(28.dp))
        }
    }
}
