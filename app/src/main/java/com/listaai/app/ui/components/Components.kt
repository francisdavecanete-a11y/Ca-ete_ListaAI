package com.listaai.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.listaai.app.ui.theme.Cream
import com.listaai.app.ui.theme.DangerRedBorder
import com.listaai.app.ui.theme.DarkGradient
import com.listaai.app.ui.theme.ErrorBg
import com.listaai.app.ui.theme.ErrorRed
import com.listaai.app.ui.theme.Ink
import com.listaai.app.ui.theme.Line
import com.listaai.app.ui.theme.Muted
import com.listaai.app.ui.theme.Muted2
import com.listaai.app.ui.theme.Placeholder
import com.listaai.app.ui.theme.Surface
import com.listaai.app.ui.theme.SurfaceInput
import com.listaai.app.ui.theme.SurfaceNeutral
import com.listaai.app.ui.theme.Yellow
import com.listaai.app.ui.theme.YellowGradient
import com.listaai.app.ui.theme.YellowTint
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun pesos(value: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.minimumFractionDigits = 2
    nf.maximumFractionDigits = 2
    return "₱" + nf.format(value)
}

fun moneyValue(value: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.minimumFractionDigits = 2
    nf.maximumFractionDigits = 2
    return nf.format(value)
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(millis))

fun mmddyyyy(millis: Long): String =
    SimpleDateFormat("MM/dd/yyyy", Locale.US).format(Date(millis))

fun parseMmddyyyy(text: String): Long? {
    val clean = text.trim()
    if (clean.isEmpty()) return null
    return try {
        SimpleDateFormat("MM/dd/yyyy", Locale.US).parse(clean)?.time
    } catch (e: Exception) {
        null
    }
}

@Composable
fun ListaLogo(size: Dp = 30.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val left = w * 0.18f
        val top = h * 0.06f
        val right = w * 0.86f
        val bottom = h * 0.94f
        val radius = CornerRadius(w * 0.12f, w * 0.12f)

        drawRoundRect(
            color = Ink,
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top),
            cornerRadius = radius,
        )
        val spineWidth = w * 0.16f
        drawRoundRect(
            color = Yellow,
            topLeft = Offset(left, top),
            size = Size(spineWidth, bottom - top),
            cornerRadius = radius,
        )
        val lineLeft = left + spineWidth + w * 0.12f
        val lineWidth = (right - w * 0.12f) - lineLeft
        val lineHeight = h * 0.085f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(lineLeft, top + h * 0.24f),
            size = Size(lineWidth, lineHeight),
            cornerRadius = CornerRadius(lineHeight / 2, lineHeight / 2),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(lineLeft, top + h * 0.44f),
            size = Size(lineWidth, lineHeight),
            cornerRadius = CornerRadius(lineHeight / 2, lineHeight / 2),
        )
        val eyeY = bottom - h * 0.22f
        drawCircle(Color.White, radius = w * 0.05f, center = Offset(lineLeft + w * 0.06f, eyeY))
        drawCircle(Color.White, radius = w * 0.05f, center = Offset(lineLeft + w * 0.24f, eyeY))
    }
}

@Composable
fun BrandRow(markSize: Dp = 30.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ListaLogo(markSize)
        Spacer(Modifier.width(10.dp))
        Text(
            text = "ListaAI",
            color = Ink,
            fontSize = 21.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
fun DemoBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "⚠  DEMO MODE — NOT LIVE AI",
            color = Yellow,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.3.sp,
        )
    }
}

@Composable
fun HomeTopBar(onHistory: () -> Unit, onSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandRow()
        Spacer(Modifier.weight(1f))
        HeaderIconButton(Icons.Filled.History, "Scan history", onHistory)
        Spacer(Modifier.width(8.dp))
        HeaderIconButton(Icons.Filled.Settings, "Settings", onSettings)
    }
}

@Composable
fun HeaderIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(SurfaceNeutral, RoundedCornerShape(16.dp))
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Ink, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun ScreenTopBar(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(SurfaceNeutral, RoundedCornerShape(16.dp))
                .border(1.dp, Line, RoundedCornerShape(16.dp))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 56.dp,
    leading: @Composable RowScope.() -> Unit = {},
) {
    GradientButton(
        text = text,
        onClick = onClick,
        gradient = YellowGradient,
        contentColor = Ink,
        textWeight = FontWeight.Black,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        height = height,
        borderColor = Ink.copy(alpha = 0.16f),
        leading = leading,
    )
}

@Composable
fun DarkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    leading: @Composable RowScope.() -> Unit = {},
) {
    GradientButton(
        text = text,
        onClick = onClick,
        gradient = DarkGradient,
        contentColor = Surface,
        textWeight = FontWeight.Black,
        modifier = modifier,
        enabled = enabled,
        loading = false,
        height = height,
        borderColor = Ink.copy(alpha = 0.12f),
        leading = leading,
    )
}

@Composable
fun NeutralButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 56.dp,
    leading: @Composable RowScope.() -> Unit = {},
) {
    GradientButton(
        text = text,
        onClick = onClick,
        gradient = listOf(SurfaceNeutral, SurfaceNeutral),
        contentColor = Ink,
        textWeight = FontWeight.Bold,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        height = height,
        borderColor = Line,
        leading = leading,
    )
}

@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 56.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(ErrorBg, RoundedCornerShape(16.dp))
            .border(1.dp, DangerRedBorder, RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = ErrorRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GradientButton(
    text: String,
    onClick: () -> Unit,
    gradient: List<Color>,
    contentColor: Color,
    textWeight: FontWeight,
    modifier: Modifier,
    enabled: Boolean,
    loading: Boolean,
    height: Dp,
    borderColor: Color,
    leading: @Composable RowScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.verticalGradient(gradient), shape)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            leading()
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = contentColor,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = if (enabled) contentColor else contentColor.copy(alpha = 0.5f),
                fontSize = 16.sp,
                fontWeight = textWeight,
            )
        }
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = Muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.4.sp,
      )
}

@Composable
fun ListaField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minHeight: Dp = 54.dp,
    password: Boolean = false,
    enabled: Boolean = true,
    textStyle: TextStyle = TextStyle(fontSize = 16.sp, color = Ink, fontWeight = FontWeight.Medium),
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine,
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        cursorBrush = SolidColor(Yellow),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .background(SurfaceInput, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, color = Placeholder, fontSize = 16.sp, fontWeight = FontWeight.Normal)
                }
                inner()
            }
        },
    )
}

@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    minHeight: Dp = 54.dp,
) {
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(8.dp))
        ListaField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            keyboardType = keyboardType,
            password = password,
            minHeight = minHeight,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .background(Yellow, CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text.uppercase(),
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp,
        )
    }
}

@Composable
fun CountPill(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(YellowTint, RoundedCornerShape(99.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text("$count", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun ListaCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Surface,
        border = BorderStroke(1.dp, Line),
        shadowElevation = 1.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ListaCard(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(9.dp)
                    .background(Yellow, RoundedCornerShape(3.dp))
            )
            Spacer(Modifier.width(10.dp))
            Text(title.uppercase(), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.4.sp)
        }
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun Chip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) YellowTint else SurfaceNeutral
    val border = if (selected) Yellow else Line
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .background(bg, RoundedCornerShape(14.dp))
            .border(1.5.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Ink, fontSize = 14.sp, fontWeight = if (selected) FontWeight.Black else FontWeight.Bold)
    }
}

@Composable
fun CheckBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(ErrorBg, RoundedCornerShape(99.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text("CHECK", color = ErrorRed, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
    }
}

@Composable
fun PrivacyFooter(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Muted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 18.sp,
        modifier = modifier,
    )
}

@Composable
fun InfoNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Muted,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        modifier = modifier,
    )
}

@Composable
fun CenteredHint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Muted,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun MutedCaption(text: String, modifier: Modifier = Modifier) {
    Text(text, color = Muted2, fontSize = 13.sp, modifier = modifier)
}
