package com.weatherclock.vn.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

data class QrPaymentInfo(
    val bankName: String = "KỸ THƯƠNG VIỆT NAM",
    val bankShortName: String = "TCB",
    val accountHolder: String = "NGUYEN VAN A",
    val accountNumber: String = "0123456789",
    val customQrPath: String? = null
)

class QrPaymentStore(private val context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): QrPaymentInfo = QrPaymentInfo(
        bankName = prefs.getString(KEY_BANK, "KỸ THƯƠNG VIỆT NAM") ?: "KỸ THƯƠNG VIỆT NAM",
        bankShortName = prefs.getString(KEY_SHORT, "TCB") ?: "TCB",
        accountHolder = prefs.getString(KEY_HOLDER, "NGUYEN VAN A") ?: "NGUYEN VAN A",
        accountNumber = prefs.getString(KEY_NUMBER, "0123456789") ?: "0123456789",
        customQrPath = prefs.getString(KEY_PATH, null)
    )

    fun save(info: QrPaymentInfo) {
        prefs.edit()
            .putString(KEY_BANK, info.bankName.trim())
            .putString(KEY_SHORT, info.bankShortName.trim())
            .putString(KEY_HOLDER, info.accountHolder.trim())
            .putString(KEY_NUMBER, info.accountNumber.trim())
            .putString(KEY_PATH, info.customQrPath)
            .apply()
    }

    fun saveCustomImage(uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "qr").apply { mkdirs() }
            val dest = File(dir, "custom_qr.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            val current = load()
            save(current.copy(customQrPath = dest.absolutePath))
            dest.absolutePath
        }.getOrNull()
    }

    fun clearCustomImage() {
        val current = load()
        current.customQrPath?.let { runCatching { File(it).delete() } }
        save(current.copy(customQrPath = null))
    }

    fun loadQrBitmap(sizePx: Int = 512): Bitmap {
        val info = load()
        val path = info.customQrPath
        if (!path.isNullOrBlank() && File(path).exists()) {
            val decoded = BitmapFactory.decodeFile(path)
            if (decoded != null) return decoded
        }
        val payload = "BANK:${info.bankShortName}|ACC:${info.accountNumber}|NAME:${info.accountHolder}|NOTE:Chuyen khoan"
        return generateQrBitmap(payload, sizePx)
    }

    companion object {
        private const val PREFS_NAME = "weather_clock_qr"
        private const val KEY_BANK = "bank_name"
        private const val KEY_SHORT = "bank_short"
        private const val KEY_HOLDER = "account_holder"
        private const val KEY_NUMBER = "account_number"
        private const val KEY_PATH = "custom_qr_path"

        fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val pixels = IntArray(sizePx * sizePx)
            for (y in 0 until sizePx) {
                for (x in 0 until sizePx) {
                    pixels[y * sizePx + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }
            bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            return bmp
        }
    }
}
