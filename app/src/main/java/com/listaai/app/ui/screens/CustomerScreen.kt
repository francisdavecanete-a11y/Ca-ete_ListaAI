package com.listaai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.data.Txn
import com.listaai.app.data.TYPE_PAYMENT
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.CenteredHint
import com.listaai.app.ui.components.Chip
import com.listaai.app.ui.components.DangerButton
import com.listaai.app.ui.components.DarkButton
import com.listaai.app.ui.components.InfoNote
import com.listaai.app.ui.components.LabeledField
import com.listaai.app.ui.components.ListaCard
import com.listaai.app.ui.components.NeutralButton
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.components.SectionLabel
import com.listaai.app.ui.components.formatDate
import com.listaai.app.ui.components.mmddyyyy
import com.listaai.app.ui.components.parseMmddyyyy
import com.listaai.app.ui.components.pesos
import com.listaai.app.ui.theme.Cream
import com.listaai.app.ui.theme.ErrorBg
import com.listaai.app.ui.theme.ErrorRed
import com.listaai.app.ui.theme.Green
import com.listaai.app.ui.theme.GreenBg
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.SurfaceNeutral
import com.listaai.app.ui.theme.SurfaceInput
import kotlinx.coroutines.launch

@Composable
fun CustomerScreen(
    vm: AppViewModel,
    customerId: Long,
    onBack: () -> Unit,
    onPaningil: (Long, String, Double) -> Unit,
) {
    val detailFlow = remember(customerId) { vm.observeCustomerDetail(customerId) }
    val detail by detailFlow.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    var showPayment by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var payAmount by remember { mutableStateOf("") }
    var payDate by remember { mutableStateOf(mmddyyyy(System.currentTimeMillis())) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = detail?.customer?.name ?: "Customer", onBack = onBack)
        if (detail == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading…", color = Muted, fontSize = 14.sp)
            }
            return@Column
        }
        val d = detail!!

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Cream, RoundedCornerShape(24.dp))
                    .border(1.dp, Line, RoundedCornerShape(24.dp))
                    .padding(20.dp),
            ) {
                Text("CURRENT BALANCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                Spacer(Modifier.height(6.dp))
                Text(pesos(d.balance), color = Ink, fontSize = 40.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(12.dp))
                Row {
                    Column(Modifier.weight(1f)) {
                        Text("Total utang", color = Muted, fontSize = 12.sp)
                        Text(pesos(d.utangTotal), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Total paid", color = Muted, fontSize = 12.sp)
                        Text(pesos(d.paymentsTotal), color = Green, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "Write paningil message",
                height = 56.dp,
                onClick = { onPaningil(d.customer.id, d.customer.name, d.balance) },
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DarkButton(
                    text = if (showPayment) "Close" else "Record payment",
                    onClick = { showPayment = !showPayment },
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
                NeutralButton(
                    text = "Fully paid",
                    onClick = { scope.launch { vm.markFullyPaid(d.customer.id) } },
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                    enabled = d.balance > 0.004,
                )
            }

            if (d.balance <= 0.004) {
                Spacer(Modifier.height(10.dp))
                DangerButton(
                    text = "Delete customer",
                    onClick = { showDelete = true },
                    height = 52.dp,
                )
            }

            if (showPayment) {
                Spacer(Modifier.height(14.dp))
                ListaCard {
                    Column(Modifier.padding(16.dp)) {
                        LabeledField(
                            label = "Payment amount",
                            value = payAmount,
                            onValueChange = { payAmount = it.filter { c -> c.isDigit() || c == '.' } },
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Decimal,
                        )
                        Spacer(Modifier.height(12.dp))
                        LabeledField(
                            label = "Date",
                            value = payDate,
                            onValueChange = { payDate = it },
                            placeholder = "MM/DD/YYYY",
                            keyboardType = KeyboardType.Number,
                        )
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton(
                            text = "Record payment",
                            height = 52.dp,
                            enabled = (payAmount.toDoubleOrNull() ?: 0.0) > 0.0,
                            onClick = {
                                val value = payAmount.toDoubleOrNull() ?: 0.0
                                if (value > 0.0) {
                                    scope.launch {
                                        vm.addPayment(
                                            d.customer.id,
                                            value,
                                            parseMmddyyyy(payDate) ?: System.currentTimeMillis(),
                                        )
                                        payAmount = ""
                                        showPayment = false
                                    }
                                }
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionLabel("History", Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))

            if (d.transactions.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(SurfaceNeutral, RoundedCornerShape(18.dp))
                        .padding(20.dp),
                ) {
                    CenteredHint("No transactions yet.")
                }
            } else {
                d.transactions.forEach { txn ->
                    TxnRow(txn)
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            InfoNote("Tap a customer on Home to record payments. Balances update instantly.")
            Spacer(Modifier.height(28.dp))
        }

        if (showDelete) {
            AlertDialog(
                onDismissRequest = { showDelete = false },
                title = { Text("Delete ${d.customer.name}?") },
                text = {
                    Text(
                        "This customer is fully paid. Deleting removes their record and all history permanently.",
                        fontSize = 14.sp,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDelete = false
                            scope.launch {
                                vm.deleteCustomer(d.customer.id)
                                onBack()
                            }
                        },
                    ) {
                        Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDelete = false }) {
                        Text("Cancel", color = Muted, fontWeight = FontWeight.Bold)
                    }
                },
            )
        }
    }
}

@Composable
private fun TxnRow(txn: Txn) {
    val isPayment = txn.type == TYPE_PAYMENT
    Row(
        Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .background(if (isPayment) GreenBg else ErrorBg, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                if (isPayment) "PAID" else "UTANG",
                color = if (isPayment) Green else ErrorRed,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (txn.item.isNotBlank()) txn.item else if (isPayment) "Payment" else "Utang",
                color = Ink,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(formatDate(txn.dateMillis), color = Muted, fontSize = 12.sp)
        }
        Text(
            (if (isPayment) "−" else "+") + pesos(txn.amount),
            color = if (isPayment) Green else Ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
fun PaningilScreen(vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.paningil.collectAsState()
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Paningil message", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Cream, RoundedCornerShape(20.dp))
                    .padding(16.dp),
            ) {
                Text(state.name, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(2.dp))
                Text("Balance ${pesos(state.balance)}", color = Muted, fontSize = 14.sp)
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel("Language", Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Bisaya", "Tagalog", "English").forEach { lang ->
                    Chip(
                        text = lang,
                        selected = state.language == lang,
                        onClick = {
                            vm.setPaningilLanguage(lang)
                            copied = false
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionLabel("Tone", Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Friendly", "Firm").forEach { tone ->
                    Chip(
                        text = tone,
                        selected = state.tone == tone,
                        onClick = {
                            vm.setPaningilTone(tone)
                            copied = false
                        },
                    )
                }
            }

            if (state.error != null) {
                Spacer(Modifier.height(14.dp))
                Text(state.error ?: "", color = ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(18.dp))
            if (state.message == null) {
                PrimaryButton(
                    text = "Generate message",
                    height = 58.dp,
                    loading = state.generating,
                    onClick = { vm.generatePaningil() },
                )
                Spacer(Modifier.height(14.dp))
                InfoNote("The customer's name, balance, language and tone are sent to Gemini only when you tap Generate.")
            } else {
                Text("MESSAGE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(SurfaceInput, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Text(state.message ?: "", color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = if (copied) "Copied!" else "Copy message",
                    height = 56.dp,
                    onClick = {
                        clipboard.setText(AnnotatedString(state.message ?: ""))
                        copied = true
                    },
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeutralButton(
                        text = "Regenerate",
                        height = 52.dp,
                        loading = state.generating,
                        onClick = {
                            copied = false
                            vm.generatePaningil()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    NeutralButton(
                        text = "Open SMS",
                        height = 52.dp,
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, state.message ?: "")
                            }
                            runCatching {
                                vm.getApplication<android.app.Application>().startActivity(
                                    android.content.Intent.createChooser(intent, "Send paningil")
                                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(12.dp))
                InfoNote("Regenerate as many times as you like - each new message avoids every earlier one, so you always get a fresh reminder.")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
