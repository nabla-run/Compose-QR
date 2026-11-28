package run.nabla.qr.extensions

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder
import com.google.zxing.qrcode.encoder.QRCode
import run.nabla.qr.QRType
import kotlin.math.max
import kotlin.math.min

internal fun String.generateQR(): QRCode {
    val hints = mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H)
    return Encoder.encode(this, ErrorCorrectionLevel.H, hints)
}

internal fun QRCode.renderImage(
    type: QRType,
    width: Int,
    height: Int,
    quietZone: Int
): Bitmap {
    val input = this.matrix ?: throw IllegalStateException("QR code matrix is null")
    val qrWidth = input.width + quietZone * 2
    val qrHeight = input.height + quietZone * 2
    val outputWidth = max(width, qrWidth)
    val outputHeight = max(height, qrHeight)

    val bitmap = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        isAntiAlias = true
        color = Color.BLACK
    }

    val multiple = min(outputWidth / qrWidth, outputHeight / qrHeight)
    val leftPadding = (outputWidth - input.width * multiple) / 2
    val topPadding = (outputHeight - input.height * multiple) / 2

    for (inputY in 0 until input.height) {
        val top = (topPadding + multiple * inputY).toFloat()
        val bottom = top + multiple
        for (inputX in 0 until input.width) {
            if (input.get(inputX, inputY) != 1.toByte() ||
                (inputX <= 7 && inputY <= 7) ||
                (inputX >= input.width - 7 && inputY <= 7) ||
                (inputX <= 7 && inputY >= input.height - 7)
            ) {
                continue
            }
            val left = (leftPadding + multiple * inputX).toFloat()
            val right = left + multiple
            when (type) {
                QRType.ROUND -> canvas.drawOval(left, top, right, bottom, paint)
                QRType.SQUARE -> canvas.drawRect(left, top, right, bottom, paint)
            }
        }
    }

    drawFinderPatternStyle(
        type,
        canvas,
        paint,
        leftPadding,
        topPadding,
        multiple
    )
    drawFinderPatternStyle(
        type,
        canvas,
        paint,
        leftPadding + (input.width - 7) * multiple,
        topPadding,
        multiple
    )
    drawFinderPatternStyle(
        type,
        canvas,
        paint,
        leftPadding,
        topPadding + (input.height - 7) * multiple,
        multiple
    )

    return bitmap
}

private fun drawFinderPatternStyle(
    type: QRType,
    canvas: Canvas,
    paint: Paint,
    x: Int,
    y: Int,
    multiple: Int
) {
    val outerSize = 7 * multiple
    val whiteSize = 5 * multiple
    val middleDotSize = 3 * multiple
    // Radii scale with the module size so the style looks the same at any render size.
    val outerRadius = if (type == QRType.ROUND) 0.8f * multiple else 0f
    val whiteRadius = if (type == QRType.ROUND) 0.55f * multiple else 0f

    paint.color = Color.BLACK
    canvas.drawRoundRect(
        x.toFloat(),
        y.toFloat(),
        (x + outerSize).toFloat(),
        (y + outerSize).toFloat(),
        outerRadius,
        outerRadius,
        paint
    )

    paint.color = Color.WHITE
    canvas.drawRoundRect(
        (x + multiple).toFloat(),
        (y + multiple).toFloat(),
        (x + multiple + whiteSize).toFloat(),
        (y + multiple + whiteSize).toFloat(),
        whiteRadius,
        whiteRadius,
        paint
    )

    paint.color = Color.BLACK
    canvas.drawOval(
        (x + 2 * multiple).toFloat(),
        (y + 2 * multiple).toFloat(),
        (x + 2 * multiple + middleDotSize).toFloat(),
        (y + 2 * multiple + middleDotSize).toFloat(),
        paint
    )
}
