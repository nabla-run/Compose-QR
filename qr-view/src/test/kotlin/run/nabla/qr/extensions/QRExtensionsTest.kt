package run.nabla.qr.extensions

import com.google.zxing.WriterException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import run.nabla.qr.QRType

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class QRExtensionsTest {

    @Test
    fun rendersRequestedSizeWithQuietZone() {
        val bitmap = "demo".generateQR().renderImage(QRType.SQUARE, 290, 290, quietZone = 4)

        assertEquals(290, bitmap.width)
        assertEquals(290, bitmap.height)
        // Quiet zone stays empty.
        assertEquals(0, bitmap.getPixel(0, 0))
        assertEquals(0, bitmap.getPixel(bitmap.width - 1, bitmap.height - 1))
    }

    @Test
    fun roundStyleRoundsFinderCorners() {
        val square = "demo".generateQR().renderImage(QRType.SQUARE, 290, 290, quietZone = 4)
        val round = "demo".generateQR().renderImage(QRType.ROUND, 290, 290, quietZone = 4)

        // 290px for a 21-module code + 8 quiet modules => 10px modules, 40px padding.
        // Pixel (41, 41) is just inside the finder's square corner and outside the rounded one.
        assertNotEquals(square.getPixel(41, 41), round.getPixel(41, 41))
    }

    @Test
    fun tooLongTextThrows() {
        assertThrows(WriterException::class.java) {
            "a".repeat(5000).generateQR()
        }
    }
}
