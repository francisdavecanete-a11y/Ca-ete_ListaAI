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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.TestState
import com.listaai.app.ui.components.DangerButton
import com.listaai.app.ui.components.InfoNote
import com.listaai.app.ui.components.LabeledField
import com.listaai.app.ui.components.ListaCard
import com.listaai.app.ui.components.NeutralButton
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.components.SectionLabel
import com.listaai.app.ui.theme.ErrorRed
import com.listaai.app.ui.theme.Green
import com.listaai.app.ui.theme.GreenBg
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.YellowTint
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val hasKey by vm.hasKey.collectAsState()
    val demo by vm.demoMode.collectAsState()
    val model by vm.model.collectAsState()
    val testState by vm.keyTest.collectAsState()
    val scope = rememberCoroutineScope()

    var keyInput by remember { mutableStateOf("") }
    var modelInput by remember { mutableStateOf(model) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete all data?", fontWeight = FontWeight.Black) },
            text = { Text("This removes every customer, utang, payment and scan on this device. It cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch { vm.deleteAllData() }
                }) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel", color = Muted) }
            },
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Settings", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Text("AI settings", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Your key is encrypted on this device with the Android Keystore.", color = Muted, fontSize = 14.sp, lineHeight = 20.sp)

            Spacer(Modifier.height(20.dp))
            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel("Gemini API key", Modifier.weight(1f))
                        Box(
                            Modifier
                                .background(if (hasKey) GreenBg else YellowTint, RoundedCornerShape(99.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp),
                        ) {
                            Text(
                                if (hasKey) "KEY SAVED" else "NO KEY",
                                color = if (hasKey) Green else Ink,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LabeledField(
                        label = "Paste key",
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        placeholder = "AIza…",
                        password = true,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            text = "Save key",
                            height = 52.dp,
                            enabled = keyInput.isNotBlank(),
                            onClick = {
                                vm.saveApiKey(keyInput)
                                keyInput = ""
                            },
                            modifier = Modifier.weight(1f),
                        )
                        NeutralButton(
                            text = "Test",
                            height = 52.dp,
                            enabled = keyInput.isNotBlank(),
                            loading = testState is TestState.Testing,
                            onClick = { vm.testApiKey(keyInput) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    when (val t = testState) {
                        is TestState.Ok -> {
                            Spacer(Modifier.height(10.dp))
                            Text("Key works — connection successful.", color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        is TestState.Fail -> {
                            Spacer(Modifier.height(10.dp))
                            Text(t.message, color = ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        is TestState.Testing -> {
                            Spacer(Modifier.height(10.dp))
                            Text("Testing connection…", color = Muted, fontSize = 13.sp)
                        }
                        else -> Unit
                    }
                    if (hasKey) {
                        Spacer(Modifier.height(12.dp))
                        DangerButton(
                            text = "Remove saved key",
                            height = 50.dp,
                            onClick = { vm.clearApiKey() },
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    InfoNote("Get a key at aistudio.google.com. This is a student project — never share your key or commit it to code.")
                }
            }

            Spacer(Modifier.height(14.dp))
            ListaCard {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Demo mode", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Use built-in sample data instead of live AI. Great for showing the flow with no key or internet.",
                            color = Muted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = demo,
                        onCheckedChange = { vm.setDemoMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Surface,
                            checkedTrackColor = Ink,
                            uncheckedThumbColor = Surface,
                            uncheckedTrackColor = Line,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    SectionLabel("Model")
                    Spacer(Modifier.height(12.dp))
                    LabeledField(
                        label = "Model id",
                        value = modelInput,
                        onValueChange = { modelInput = it },
                        placeholder = "gemini-3.8-flash",
                    )
                    Spacer(Modifier.height(12.dp))
                    NeutralButton(
                        text = "Save model",
                        height = 50.dp,
                        enabled = modelInput.isNotBlank() && modelInput != model,
                        onClick = { vm.setModel(modelInput) },
                    )
                    Spacer(Modifier.height(10.dp))
                    InfoNote("Default: gemini-3.8-flash. If a model is busy or retired, try gemini-3.5-flash-lite.")
                }
            }

            Spacer(Modifier.height(14.dp))
            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    SectionLabel("Your data")
                    Spacer(Modifier.height(10.dp))
                    InfoNote("All customers, utang and payments are stored only on this phone.")
                    Spacer(Modifier.height(12.dp))
                    NeutralButton(
                        text = "Load sample data",
                        height = 50.dp,
                        onClick = { scope.launch { vm.seedSampleData() } },
                    )
                    Spacer(Modifier.height(10.dp))
                    DangerButton(
                        text = "Delete all data",
                        height = 50.dp,
                        onClick = { confirmDelete = true },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    Text("ListaAI", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "ITMSD 1 Final Project · Track B (Computer Vision) + Track C (Embedded Process AI).\nVersion 1.0",
                        color = Muted,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
