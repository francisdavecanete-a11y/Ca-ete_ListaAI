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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.data.CustomerBalance
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.DarkButton
import com.listaai.app.ui.components.DemoBanner
import com.listaai.app.ui.components.HomeTopBar
import com.listaai.app.ui.components.NeutralButton
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.PrivacyFooter
import com.listaai.app.ui.components.SectionLabel
import com.listaai.app.ui.components.pesos
import com.listaai.app.ui.theme.Cream
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.Yellow
import com.listaai.app.ui.theme.YellowTint
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onScan: () -> Unit,
    onAdd: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onCustomer: (Long) -> Unit,
) {
    val customers by vm.customers.collectAsState()
    val demo by vm.demoMode.collectAsState()
    var query by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val filtered = remember(customers, query) {
        if (query.isBlank()) customers
        else customers.filter { it.customer.name.contains(query, ignoreCase = true) }
    }
    val total = customers.sumOf { it.balance }
    val withBalance = customers.count { it.balance > 0.004 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        if (demo) DemoBanner()
        HomeTopBar(onHistory = onHistory, onSettings = onSettings)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Cream, RoundedCornerShape(24.dp))
                    .border(1.dp, Line, RoundedCornerShape(24.dp))
                    .padding(20.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "TOTAL UNPAID UTANG",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .background(Surface.copy(alpha = 0.7f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text("$withBalance WITH BALANCE", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(pesos(total), color = Ink, fontSize = 44.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Across ${customers.size} customers · tap a tile to collect",
                    color = Muted,
                    fontSize = 13.sp,
                )
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "Scan notebook",
                onClick = onScan,
                height = 60.dp,
                leading = {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                },
            )

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DarkButton(text = "Add manually", onClick = onAdd, modifier = Modifier.weight(1f), height = 54.dp)
                NeutralButton(text = "Scan history", onClick = onHistory, modifier = Modifier.weight(1f), height = 54.dp)
            }

            Spacer(Modifier.height(16.dp))
            SearchField(value = query, onValueChange = { query = it })

            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Customers", Modifier.weight(1f))
                Box(
                    Modifier
                        .background(YellowTint, RoundedCornerShape(99.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("${filtered.size}", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(Modifier.height(12.dp))
            if (customers.isEmpty()) {
                EmptyCustomers(
                    onScan = onScan,
                    onAdd = onAdd,
                    onLoadSample = { scope.launch { vm.seedSampleData() } },
                )
            } else {
                val rows = filtered.chunked(2)
                rows.forEachIndexed { index, pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { entry ->
                            CustomerTile(entry, Modifier.weight(1f)) { onCustomer(entry.customer.id) }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    if (index != rows.lastIndex) Spacer(Modifier.height(12.dp))
                }
                if (filtered.isEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("No customer matches \"$query\".", color = Muted, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(22.dp))
            PrivacyFooter(
                "ListaAI never sends anything on its own. You review every entry before it is saved.",
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color(0x1F757580), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = Muted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text("Search customer", color = Muted, fontSize = 15.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(Yellow),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CustomerTile(entry: CustomerBalance, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .heightIn(min = 104.dp)
            .background(Surface, RoundedCornerShape(20.dp))
            .border(1.dp, Line, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            Modifier
                .size(width = 26.dp, height = 4.dp)
                .background(Yellow, RoundedCornerShape(99.dp))
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pesos(entry.balance),
                color = Ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Muted, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(entry.customer.name, color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun EmptyCustomers(onScan: () -> Unit, onAdd: () -> Unit, onLoadSample: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Cream, RoundedCornerShape(20.dp))
            .border(1.dp, Line, RoundedCornerShape(20.dp))
            .padding(20.dp),
    ) {
        Text("START HERE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .size(width = 40.dp, height = 4.dp)
                .background(Yellow, RoundedCornerShape(99.dp))
        )
        Spacer(Modifier.height(12.dp))
        Text("No customers yet", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        Text(
            "Scan a page from your utang notebook, or add a customer's utang manually. Your list will show up here.",
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = "Scan notebook",
            onClick = onScan,
            height = 54.dp,
            leading = {
                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            },
        )
        Spacer(Modifier.height(10.dp))
        NeutralButton(text = "Add manually", onClick = onAdd, height = 54.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            "Or load sample customers to try it out",
            color = Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onLoadSample)
                .padding(vertical = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}
