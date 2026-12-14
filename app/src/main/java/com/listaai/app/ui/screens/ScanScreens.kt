package com.listaai.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.listaai.app.ai.GeminiErrorKind
import com.listaai.app.ui.AnalyzeState
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.components.DangerButton
import com.listaai.app.ui.components.InfoNote
import com.listaai.app.ui.components.ListaCard
import com.listaai.app.ui.components.NeutralButton
import com.listaai.app.ui.components.PrimaryButton
import com.listaai.app.ui.components.ScreenTopBar
import com.listaai.app.ui.theme.Cream
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.SurfaceNeutral
import com.listaai.app.ui.theme.YellowTint
import java.io.File

@Composable
fun ScanNotebookScreen(vm: AppViewModel, onBack: () -> Unit, onImagePicked: (Uri) -> Unit) {
    val context = LocalContext.current
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var cameraError by remember { mutableStateOf(false) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) pendingUri?.let(onImagePicked)
    }
    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImagePicked(uri)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Scan notebook", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Text("One page at a time", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Keep the page flat and well-lit for a clean read.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(Cream, RoundedCornerShape(24.dp))
                    .border(1.5.dp, Line, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(96.dp)
                            .background(YellowTint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Ink, modifier = Modifier.size(46.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Point at one page of your utang list", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Avoid shadows and glare", color = Muted, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = "Take photo",
                height = 58.dp,
                onClick = {
                    val dir = File(context.cacheDir, "scan_images").apply { mkdirs() }
                    val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
                    runCatching { file.createNewFile() }
                    val uri = runCatching {
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file,
                        )
                    }.getOrNull()
                    if (uri == null) {
                        cameraError = true
                    } else {
                        cameraError = false
                        pendingUri = uri
                        runCatching { takePicture.launch(uri) }.onFailure { cameraError = true }
                    }
                },
                leading = {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                },
            )
            Spacer(Modifier.height(12.dp))
            NeutralButton(
                text = "Choose from gallery",
                height = 54.dp,
                onClick = {
                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                leading = {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                },
            )

            if (cameraError) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Couldn't open the camera app. Try \"Choose from gallery\", or make sure a camera app is installed and allowed.",
                    color = com.listaai.app.ui.theme.ErrorRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(22.dp))
            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    Text("TIPS FOR A CLEAN SCAN", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                    Spacer(Modifier.height(10.dp))
                    Tip("Lay the notebook flat on a table.")
                    Tip("Use natural light — no harsh shadows.")
                    Tip("Crop to a single page, not two.")
                    Tip("Make sure the names and numbers are in focus.")
                }
            }

            Spacer(Modifier.height(18.dp))
            InfoNote("Your photo is used only to read the page. In Demo Mode nothing is uploaded at all.")
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun Tip(text: String) {
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .background(com.listaai.app.ui.theme.Yellow, CircleShape)
        )
        Spacer(Modifier.width(10.dp))
        Text(text, color = Muted, fontSize = 13.5.sp, lineHeight = 19.sp)
    }
}

@Composable
fun PhotoPreviewScreen(vm: AppViewModel, onBack: () -> Unit, onRetake: () -> Unit, onAnalyze: () -> Unit) {
    val uri by vm.scanUri.collectAsState()
    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Photo preview", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Text("Check the photo", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Make sure every line on the page is clear and readable.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceNeutral)
                    .border(1.dp, Line, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (uri != null) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Scanned page",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text("No photo selected", color = Muted, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = "Analyze page",
                height = 58.dp,
                onClick = onAnalyze,
                leading = {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                },
            )
            Spacer(Modifier.height(12.dp))
            NeutralButton(
                text = "Retake photo",
                height = 54.dp,
                onClick = onRetake,
                leading = {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                },
            )
            Spacer(Modifier.height(18.dp))
            InfoNote("You will be able to review and fix every entry before it is saved.")
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun AnalyzingScreen(
    vm: AppViewModel,
    onSuccess: (Long) -> Unit,
    onError: (GeminiErrorKind, String) -> Unit,
    onCancel: () -> Unit,
) {
    val state by vm.analyzeState.collectAsState()
    LaunchedEffect(state) {
        when (val s = state) {
            is AnalyzeState.Success -> onSuccess(s.scanId)
            is AnalyzeState.Error -> onError(s.kind, s.message)
            else -> Unit
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text("ListaAI", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(120.dp)
                    .background(YellowTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = com.listaai.app.ui.theme.Yellow, strokeWidth = 4.dp, modifier = Modifier.size(64.dp))
            }
            Spacer(Modifier.height(28.dp))
            Text("Reading the page…", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                "Finding names, items and amounts in your handwriting.",
                color = Muted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text("This usually takes a few seconds.", color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        Box(Modifier.padding(20.dp)) {
            NeutralButton(text = "Cancel", height = 54.dp, onClick = onCancel, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ScanErrorScreen(
    vm: AppViewModel,
    onRetry: () -> Unit,
    onManual: () -> Unit,
    onChooseAnother: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by vm.analyzeState.collectAsState()
    val error = state as? AnalyzeState.Error
    val noKey = error?.kind == GeminiErrorKind.NO_KEY

    Column(
        Modifier
            .fillMaxSize()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Scan problem", onBack = onChooseAnother)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .size(84.dp)
                    .background(com.listaai.app.ui.theme.ErrorBg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = com.listaai.app.ui.theme.ErrorRed, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text(
                if (noKey) "Add your Gemini key" else "Couldn't read that page",
                color = Ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                error?.message ?: "Something went wrong while reading the page. Please try again.",
                color = Muted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(24.dp))

            if (noKey) {
                PrimaryButton(text = "Open Settings", height = 58.dp, onClick = onOpenSettings)
                Spacer(Modifier.height(12.dp))
                NeutralButton(text = "Enter manually instead", height = 54.dp, onClick = onManual)
            } else {
                PrimaryButton(text = "Try again", height = 58.dp, onClick = onRetry)
                Spacer(Modifier.height(12.dp))
                NeutralButton(text = "Choose another photo", height = 54.dp, onClick = onChooseAnother)
                Spacer(Modifier.height(12.dp))
                DangerButton(text = "Enter manually instead", height = 54.dp, onClick = onManual)
            }

            Spacer(Modifier.height(22.dp))
            ListaCard {
                Column(Modifier.padding(16.dp)) {
                    Text("STILL NOT WORKING?", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Try a brighter photo with the page flat and filling the frame. Or turn on Demo Mode in Settings to see the flow without live AI.",
                        color = Muted,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
