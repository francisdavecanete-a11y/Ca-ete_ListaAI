package com.listaai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.EntryDraft
import com.listaai.app.ui.components.CheckBadge
import com.listaai.app.ui.components.InfoNote
import com.listaai.app.ui.components.ListaField
import com.listaai.app.ui.components.NeutralButton
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.components.formatDate
import com.listaai.app.ui.theme.Cream
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.Yellow
import kotlinx.coroutines.launch

@Composable
fun ReviewScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val drafts by vm.scanDraft.collectAsState()
    val warning by vm.scanWarning.collectAsState()
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val validCount = drafts.count { it.name.isNotBlank() && (it.amount.toDoubleOrNull() ?: 0.0) > 0.0 }

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Review entries", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Check before saving", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Fix any names or amounts the AI may have misread.", color = Muted, fontSize = 14.sp)

            if (warning.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Cream, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        Modifier
                            .padding(top = 5.dp)
                            .size(8.dp)
                            .background(Yellow, RoundedCornerShape(2.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(warning, color = Ink, fontSize = 13.5.sp, lineHeight = 19.sp)
                }
            }

            Spacer(Modifier.height(18.dp))
            if (drafts.isEmpty()) {
                Text("No entries found on that page. Add one below or go back and try another photo.", color = Muted, fontSize = 14.sp)
            }
            drafts.forEachIndexed { index, draft ->
                DraftCard(
                    index = index,
                    draft = draft,
                    onName = { v -> vm.updateDraft(draft.key) { it.copy(name = v) }; error = "" },
                    onItem = { v -> vm.updateDraft(draft.key) { it.copy(item = v) } },
                    onAmount = { v -> vm.updateDraft(draft.key) { it.copy(amount = v.filter { c -> c.isDigit() || c == '.' }) }; error = "" },
                    onRemove = { vm.removeDraft(draft.key) },
                )
                Spacer(Modifier.height(12.dp))
            }

            NeutralButton(
                text = "Add another entry",
                height = 52.dp,
                onClick = { vm.addDraft() },
                leading = {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                },
            )

            if (error.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(error, color = com.listaai.app.ui.theme.ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = if (validCount == 1) "Save 1 entry" else "Save $validCount entries",
                height = 58.dp,
                enabled = validCount > 0,
                loading = saving,
                onClick = {
                    saving = true
                    scope.launch {
                        val id = vm.saveDraft()
                        saving = false
                        onSaved(id)
                    }
                },
            )
            Spacer(Modifier.height(14.dp))
            InfoNote("Entries with a blank name or zero amount are skipped. Everything here is saved on this device.")
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun DraftCard(
    index: Int,
    draft: EntryDraft,
    onName: (String) -> Unit,
    onItem: (String) -> Unit,
    onAmount: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(com.listaai.app.ui.theme.SurfaceNeutral, RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ENTRY ${index + 1}", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
            if (draft.needsCheck) {
                Spacer(Modifier.width(8.dp))
                CheckBadge()
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(32.dp)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Remove entry", tint = Muted, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        ListaField(
            value = draft.name,
            onValueChange = onName,
            placeholder = "Customer name",
            minHeight = 50.dp,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ListaField(
                value = draft.amount,
                onValueChange = onAmount,
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                minHeight = 50.dp,
                modifier = Modifier.weight(0.42f),
            )
            ListaField(
                value = draft.item,
                onValueChange = onItem,
                placeholder = "Item / note",
                minHeight = 50.dp,
                modifier = Modifier.weight(0.58f),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(formatDate(draft.dateMillis), color = Muted, fontSize = 12.sp)
    }
}
