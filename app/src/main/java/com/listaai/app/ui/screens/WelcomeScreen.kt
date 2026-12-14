package com.listaai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.ListaCard
import com.listaai.app.ui.components.ListaLogo
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.SurfaceCream
import com.listaai.app.ui.theme.Yellow
import com.listaai.app.ui.theme.YellowTint

private data class Step(val number: Int, val title: String, val body: String)

@Composable
fun WelcomeScreen(vm: AppViewModel, onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("ITMSD 1 · FINAL PROJECT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
            Text("TRACK B + C", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
        }

        Spacer(Modifier.height(30.dp))
        ListaLogo(64.dp)
        Spacer(Modifier.height(20.dp))
        Text("ListaAI", color = Ink, fontSize = 46.sp, fontWeight = FontWeight.Black, lineHeight = 48.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            "Your sari-sari store utang notebook, made digital.",
            color = Muted,
            fontSize = 18.sp,
            lineHeight = 25.sp,
            modifier = Modifier.fillMaxWidth(0.72f),
        )

        Spacer(Modifier.height(26.dp))
        ListaCard {
            Column(Modifier.padding(16.dp)) {
                val steps = listOf(
                    Step(1, "Scan the page", "Photograph a page of your handwritten utang list."),
                    Step(2, "Check every entry", "Fix names and amounts before anything is saved."),
                    Step(3, "Track and remind", "Record payments and write a polite paningil message."),
                )
                steps.forEachIndexed { index, step ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(YellowTint, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("${step.number}", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(step.title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.height(3.dp))
                            Text(step.body, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                    if (index != steps.lastIndex) Spacer(Modifier.height(18.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        ListaCard {
            Column(Modifier.padding(16.dp)) {
                Text("YOUR PRIVACY", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.3.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Scanned photos, and the name, balance, language and tone you choose for a message, are sent to Google's Gemini API only when you tap Analyze or Generate. Nothing is sent automatically.",
                    color = Ink.copy(alpha = 0.85f),
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(text = "Start", onClick = onStart, height = 64.dp)
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Ink.copy(alpha = 0.07f))
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "Manual entries work offline. You can add your Gemini key later in Settings.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(28.dp))
    }
}
