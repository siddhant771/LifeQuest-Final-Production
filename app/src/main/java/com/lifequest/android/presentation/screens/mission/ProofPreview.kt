package com.lifequest.android.presentation.screens.mission

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lifequest.android.data.remote.dto.MissionDto
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class PreviewPage(val bitmap: Bitmap, val count: Int)

@Composable
fun ProofPreview(mission: MissionDto, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val encoded = mission.proofFileBase64
    var page by remember(encoded) { mutableIntStateOf(0) }
    val result by produceState<Result<PreviewPage>?>(null, encoded, page) {
        value = null
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bytes = Base64.decode(requireNotNull(encoded), Base64.DEFAULT)
                if (mission.proofFileType == "application/pdf") {
                    renderPdfPage(context, bytes, page)
                } else {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    var sample = 1
                    while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sample }
                    PreviewPage(requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)), 1)
                }
            }
        }
    }
    val preview = result?.getOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(mission.proofFileName ?: "Proof") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    result == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    preview == null -> Text("Could not display this file.")
                    else -> {
                        Image(preview.bitmap.asImageBitmap(), contentDescription = "Proof preview",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp))
                        if (preview.count > 1) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { page-- }, enabled = page > 0) { Text("Previous") }
                                Text((page + 1).toString() + " / " + preview.count)
                                TextButton(onClick = { page++ }, enabled = page + 1 < preview.count) { Text("Next") }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

private fun renderPdfPage(context: Context, bytes: ByteArray, page: Int): PreviewPage {
    val temp = File.createTempFile("proof-preview-", ".pdf", context.cacheDir)
    try {
        temp.writeBytes(bytes)
        return ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                renderer.openPage(page).use { pdfPage ->
                    val scale = minOf(1200.0 / pdfPage.width, 1600.0 / pdfPage.height)
                    val bitmap = Bitmap.createBitmap(
                        maxOf(1, (pdfPage.width * scale).toInt()),
                        maxOf(1, (pdfPage.height * scale).toInt()), Bitmap.Config.ARGB_8888
                    )
                    bitmap.eraseColor(Color.WHITE)
                    pdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    PreviewPage(bitmap, renderer.pageCount)
                }
            }
        }
    } finally { temp.delete() }
}
