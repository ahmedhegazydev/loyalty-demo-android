package com.ahmedhegazy.loyaltydemo.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.MultiFormatWriter
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer

object Barcodes {

    /** Draws a Code 128 barcode, the same kind the POS prints on receipts. */
    fun code128(text: String, width: Int = 900, height: Int = 260): Bitmap {
        val matrix = MultiFormatWriter().encode(text, BarcodeFormat.CODE_128, width, height)
        val pixels = IntArray(width * height) { i ->
            if (matrix[i % width, i / width]) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }

    /** Reads the receipt barcode from a photo; null when none is found. */
    fun decode(bitmap: Bitmap): String? {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
        val hints = mapOf(
            DecodeHintType.TRY_HARDER to true,
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.CODE_128, BarcodeFormat.CODE_39, BarcodeFormat.EAN_13, BarcodeFormat.QR_CODE,
            ),
        )
        return runCatching {
            MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)), hints).text
        }.getOrNull()
    }
}
