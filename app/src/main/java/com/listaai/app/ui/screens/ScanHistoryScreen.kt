package com.listaai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.listaai.app.data.ScanRecord
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.CenteredHint
import com.listaai.app.ui.components.ListaCard
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.components.formatDate
import com.listaai.app.ui.theme.Cream
import com.listaai.app.ui.theme.Green
import com.listaai.app.ui.theme.GreenBg
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.SurfaceNeutral
import com.listaai.app.ui.theme.YellowTint
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ScanHistoryScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onScan: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenDraft: () -> Unit,
) {
    val scans by vm.scans.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Scan history", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Text("Your scans", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Tap a scan to review it again.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(18.dp))

            if (scans.isEmpty()) {
                ListaCard {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(64.dp)
                                .background(YellowTint, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = Ink, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("No scans yet", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(6.dp))
                        CenteredHint("Scan a page from your utang notebook and it will show up here.")
                        Spacer(Modifier.height(16.dp))
                        PrimaryButton(text = "Scan notebook", height = 54.dp, onClick = onScan)
                    }
                }
            } else {
                scans.forEach { scan ->
                    ScanRow(
                        scan = scan,
                        onClick = {
                            vm.openScanForReview(scan)
                            if (scan.saved) onOpenSaved() else onOpenDraft()
                        },
                        onDelete = { scope.launch { vm.deleteScan(scan) } },
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ScanRow(scan: ScanRecord, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(18.dp))
            .border(1.dp, Line, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceNeutral),
            contentAlignment = Alignment.Center,
        ) {
            if (scan.imagePath.isNotBlank() && File(scan.imagePath).exists()) {
                AsyncImage(
                    model = File(scan.imagePath),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Filled.Description, contentDescription = null, tint = Muted, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(formatDate(scan.createdAt), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (scan.entryCount == 1) "1 entry" else "${scan.entryCount} entries",
                    color = Muted,
                    fontSize = 12.5.sp,
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .background(if (scan.saved) GreenBg else Cream, RoundedCornerShape(99.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        if (scan.saved) "SAVED" else "DRAFT",
                        color = if (scan.saved) Green else Ink,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                    )
                }
            }
        }
        Box(
            Modifier
                .size(40.dp)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete scan", tint = Muted, modifier = Modifier.size(20.dp))
        }
    }
}
