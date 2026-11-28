package run.nabla.qr.view

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import run.nabla.qr.QRType
import run.nabla.qr.extensions.generateQR
import run.nabla.qr.extensions.renderImage

@Composable
fun QRImage(
    text: String,
    modifier: Modifier = Modifier,
    type: QRType = QRType.SQUARE,
    size: DpSize = DpSize(300.dp, 300.dp),
    contentDescription: String? = null,
    onBitmapCreate: (Result<Bitmap>) -> Unit = {}
) {
    val density = LocalDensity.current
    val widthPx = with(density) { size.width.roundToPx() }
    val heightPx = with(density) { size.height.roundToPx() }
    val currentOnBitmapCreate by rememberUpdatedState(onBitmapCreate)

    val image by produceState<ImageBitmap?>(null, text, type, widthPx, heightPx) {
        value = null
        val result = withContext(Dispatchers.Default) {
            // runCatching inside withContext: cancellation must propagate, not be swallowed.
            runCatching {
                text.generateQR().renderImage(
                    type = type,
                    width = widthPx,
                    height = heightPx,
                    quietZone = 4
                )
            }
        }
        currentOnBitmapCreate(result)
        value = result.getOrNull()?.asImageBitmap()
    }

    val bitmap = image
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier.size(size)
        )
    } else {
        Spacer(modifier = modifier.size(size))
    }
}
