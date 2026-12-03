package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors
import com.example.ui.theme.MatteGold

/**
 * Modern minimalist geometric Mihrab arch + open Mushaf emblem in matte gold inside a dark emerald rounded square.
 */
@Composable
fun RabiaBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val ext = LocalRabiaColors.current
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.27f))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0E2920), Color(0xFF071712))
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(MatteGold.copy(alpha = 0.8f), ext.success.copy(alpha = 0.4f))),
                shape = RoundedCornerShape(size * 0.27f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = w * 0.055f

            // Clean geometric pointed Mihrab arch
            val archPath = Path().apply {
                moveTo(w * 0.16f, h * 0.84f)
                lineTo(w * 0.16f, h * 0.44f)
                cubicTo(w * 0.16f, h * 0.25f, w * 0.34f, h * 0.15f, w * 0.50f, h * 0.08f)
                cubicTo(w * 0.66f, h * 0.15f, w * 0.84f, h * 0.25f, w * 0.84f, h * 0.44f)
                lineTo(w * 0.84f, h * 0.84f)
            }
            drawPath(
                path = archPath,
                color = MatteGold,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Open Mushaf left & right pages
            val bookPath = Path().apply {
                moveTo(w * 0.50f, h * 0.77f)
                lineTo(w * 0.50f, h * 0.46f)
                // Left page curve
                moveTo(w * 0.50f, h * 0.48f)
                cubicTo(w * 0.41f, h * 0.42f, w * 0.30f, h * 0.43f, w * 0.24f, h * 0.47f)
                lineTo(w * 0.24f, h * 0.74f)
                cubicTo(w * 0.32f, h * 0.71f, w * 0.42f, h * 0.72f, w * 0.50f, h * 0.77f)
                // Right page curve
                moveTo(w * 0.50f, h * 0.48f)
                cubicTo(w * 0.59f, h * 0.42f, w * 0.70f, h * 0.43f, w * 0.76f, h * 0.47f)
                lineTo(w * 0.76f, h * 0.74f)
                cubicTo(w * 0.68f, h * 0.71f, w * 0.58f, h * 0.72f, w * 0.50f, h * 0.77f)
            }
            drawPath(
                path = bookPath,
                color = MatteGold,
                style = Stroke(width = strokeW * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Crossed Rehal stand lines
            drawLine(
                color = MatteGold.copy(alpha = 0.85f),
                start = Offset(w * 0.33f, h * 0.86f),
                end = Offset(w * 0.50f, h * 0.78f),
                strokeWidth = strokeW * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = MatteGold.copy(alpha = 0.85f),
                start = Offset(w * 0.67f, h * 0.86f),
                end = Offset(w * 0.50f, h * 0.78f),
                strokeWidth = strokeW * 0.85f,
                cap = StrokeCap.Round
            )

            // Soft emerald apex star dot
            drawCircle(
                color = Color(0xFF6EE7B7),
                radius = w * 0.055f,
                center = Offset(w * 0.50f, h * 0.28f)
            )
        }
    }
}

@Composable
fun RabiaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalRabiaColors.current.cardBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)
    } else {
        modifier
    }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (LocalRabiaColors.current.isDark) 0.dp else 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun OfflineSyncPill(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val ext = LocalRabiaColors.current
    val s = LocalAppStrings.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = ext.success.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, ext.success.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = s.offlineReady,
                tint = ext.success,
                modifier = Modifier.size(16.dp)
            )
            if (!compact) {
                Text(
                    text = s.offlineReady,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.success
                )
            }
        }
    }
}

@Composable
fun VideoGuideDialog(
    title: String,
    steps: List<Pair<String, String>>,
    onDismiss: () -> Unit
) {
    val ext = LocalRabiaColors.current
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayCircle,
                    contentDescription = title,
                    tint = ext.gold,
                    modifier = Modifier.size(28.dp)
                )
                Text(text = title, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0E2920), Color(0xFF15382C))
                            )
                        )
                        .border(1.dp, ext.gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircle,
                            contentDescription = null,
                            tint = ext.gold,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (s.isArabic) "دليل تفاعلي سريع (دقيقتان)" else "Interactive Quick Guide (2 min)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE7C86A)
                        )
                    }
                }
                steps.forEachIndexed { idx, (head, desc) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = head, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(s.close)
            }
        }
    )
}

@Composable
fun CertificatePreviewDialog(
    schoolName: String,
    directorName: String,
    studentName: String,
    halaqaName: String,
    score: Int,
    date: String,
    renderedBody: String,
    onShareText: (String) -> Unit,
    onPrintHtml: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalRabiaColors.current
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (s.isArabic) "شهادة إتقان وتفوق" else "Certificate of Excellence",
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.gold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = s.close)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0C1C17))
                    .border(2.dp, ext.gold, RoundedCornerShape(16.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RabiaBrandLogo(size = 52.dp)
                Text(
                    text = schoolName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFFE7C86A),
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(color = ext.gold.copy(alpha = 0.35f))
                Text(
                    text = if (s.isArabic) "شهادة تقدير ونجاح" else "Certificate of Achievement",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = renderedBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDDEEE7),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ext.success.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ext.success)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ext.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${s.gradeLabel(score)} · $score%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.success
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (s.isArabic) "مدير المدرسة" else "Director",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A8A1)
                        )
                        Text(
                            text = directorName,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (s.isArabic) "التاريخ" else "Date",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A8A1)
                        )
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val html = buildPrintableCertificateHtml(
                            schoolName, directorName, studentName, halaqaName, score, date, renderedBody
                        )
                        onPrintHtml(html)
                    }
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (s.isArabic) "طباعة / PDF" else "Print / PDF")
                }
                Button(
                    onClick = {
                        val text = "🏆 شهادة تقدير وتفوق\n$schoolName\n\n$renderedBody\n\nالدرجة: $score%\nالتاريخ: $date\nمدير المدرسة: $directorName"
                        onShareText(text)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.issueCertificate)
                }
            }
        }
    )
}

fun buildPrintableCertificateHtml(
    schoolName: String,
    directorName: String,
    studentName: String,
    halaqaName: String,
    score: Int,
    date: String,
    renderedBody: String
): String = """
    <!DOCTYPE html>
    <html dir="rtl" lang="ar">
    <head>
      <meta charset="UTF-8" />
      <style>
        body { font-family: sans-serif; background: #0b1210; color: #f0fdf4; padding: 32px; text-align: center; }
        .card { border: 3px solid #D4AF37; border-radius: 18px; padding: 32px; background: #131e1b; max-width: 720px; margin: auto; }
        h1 { color: #D4AF37; margin-bottom: 8px; }
        h2 { color: #6EE7B7; font-weight: 600; }
        p { font-size: 18px; line-height: 1.9; margin: 24px 0; }
        .badge { display: inline-block; padding: 8px 20px; border: 1px solid #4ADE80; color: #4ADE80; border-radius: 999px; font-weight: bold; }
        .footer { display: flex; justify-content: space-between; margin-top: 36px; border-top: 1px solid #1f302b; padding-top: 16px; font-size: 14px; color: #94a8a1; }
      </style>
    </head>
    <body>
      <div class="card">
        <h2>$schoolName</h2>
        <h1>شهادة تقدير ونجاح</h1>
        <p>$renderedBody</p>
        <div class="badge">الطالب: $studentName · الحلقة: $halaqaName · الدرجة: $score%</div>
        <div class="footer">
          <div>مدير المدرسة: $directorName</div>
          <div>التاريخ: $date</div>
        </div>
      </div>
    </body>
    </html>
""".trimIndent()

object AndroidSystemHelpers {
    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun sharePlainText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    fun printHtmlDocument(context: Context, jobName: String, html: String) {
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val adapter = view.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
