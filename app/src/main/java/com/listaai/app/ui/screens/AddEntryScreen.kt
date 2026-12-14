package com.listaai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.Chip
import com.listaai.app.ui.components.InfoNote
import com.listaai.app.ui.components.LabeledField
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.components.mmddyyyy
import com.listaai.app.ui.components.parseMmddyyyy
import com.listaai.app.ui.theme.ErrorRed
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import kotlinx.coroutines.launch

@Composable
fun AddEntryScreen(vm: AppViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var item by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(mmddyyyy(System.currentTimeMillis())) }
    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val customers by vm.customers.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Add entry", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Text("New utang", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Add it manually, even without internet.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(22.dp))

            LabeledField(
                label = "Customer name",
                value = name,
                onValueChange = { name = it; error = "" },
                placeholder = "e.g. Nang Maria",
            )

            val existingNames = customers.map { it.customer.name }.distinct()
            val suggestions = (if (name.isBlank()) existingNames
                else existingNames.filter { it.contains(name.trim(), ignoreCase = true) }).take(20)
            if (suggestions.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Existing customers - tap to reuse",
                    color = Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestions.forEach { existing ->
                        Chip(
                            text = existing,
                            selected = existing.equals(name.trim(), ignoreCase = true),
                            onClick = { name = existing; error = "" },
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            LabeledField(
                label = "Item / note",
                value = item,
                onValueChange = { item = it },
                placeholder = "e.g. 1 kilo bugas",
            )
            Spacer(Modifier.height(16.dp))
            LabeledField(
                label = "Amount",
                value = amount,
                onValueChange = { new ->
                    amount = new.filter { it.isDigit() || it == '.' }
                    error = ""
                },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
            )
            Spacer(Modifier.height(16.dp))
            LabeledField(
                label = "Date",
                value = date,
                onValueChange = { date = it },
                placeholder = "MM/DD/YYYY",
                keyboardType = KeyboardType.Number,
            )

            if (error.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(error, color = ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = "Save entry",
                height = 58.dp,
                loading = saving,
                onClick = {
                    val value = amount.toDoubleOrNull() ?: 0.0
                    if (name.isBlank()) {
                        error = "Please enter the customer's name."
                        return@PrimaryButton
                    }
                    if (value <= 0.0) {
                        error = "Please enter an amount greater than zero."
                        return@PrimaryButton
                    }
                    saving = true
                    scope.launch {
                        val saved = vm.addManualEntry(
                            name = name,
                            item = item,
                            amount = value,
                            dateMillis = parseMmddyyyy(date) ?: System.currentTimeMillis(),
                        )
                        saving = false
                        if (saved) onSaved() else error = "Could not save that entry. Please try again."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            InfoNote("Saving adds this amount to the customer's existing balance. This works fully offline.")
            Spacer(Modifier.height(28.dp))
        }
    }
}
