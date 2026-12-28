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
    val customQrPath: String? = null,
    val rawQrPayload: String? = null
)

data class QrImportResult(
    val info: QrPaymentInfo,
    val scannedSuccessfully: Boolean,
    val autoFilledFields: List<String>
)

class QrPaymentStore(private val context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): QrPaymentInfo = QrPaymentInfo(
        bankName = prefs.getString(KEY_BANK, "KỸ THƯƠNG VIỆT NAM") ?: "KỸ THƯƠNG VIỆT NAM",
        bankShortName = prefs.getString(KEY_SHORT, "TCB") ?: "TCB",
        accountHolder = prefs.getString(KEY_HOLDER, "NGUYEN VAN A") ?: "NGUYEN VAN A",
        accountNumber = prefs.getString(KEY_NUMBER, "0123456789") ?: "0123456789",
        customQrPath = prefs.getString(KEY_PATH, null),
        rawQrPayload = prefs.getString(KEY_RAW_PAYLOAD, null)
    )

    fun save(info: QrPaymentInfo) {
        prefs.edit()
            .putString(KEY_BANK, info.bankName.trim())
            .putString(KEY_SHORT, info.bankShortName.trim())
            .putString(KEY_HOLDER, info.accountHolder.trim())
            .putString(KEY_NUMBER, info.accountNumber.trim())
            .putString(KEY_PATH, info.customQrPath)
            .putString(KEY_RAW_PAYLOAD, info.rawQrPayload)
            .apply()
    }

    /**
     * Imports a user-selected QR screenshot/photo:
     * 1. Decodes QR via ZXing and parses VietQR (EMVCo TLV) metadata.
     * 2. Auto-fills Bank Name, Short Code, Account Number, and Account Holder if found.
     * 3. Re-renders a razor-sharp 1:1 square QR image (from decoded payload) OR center-crops
     *    the image into a clean 1:1 square if decoding fails.
     */
    fun importQrImage(uri: Uri): QrImportResult? {
        return runCatching {
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: return@runCatching null

            val parsed = VietQrParser.scanAndParse(rawBitmap)
            val dir = File(context.filesDir, "qr").apply { mkdirs() }
            val dest = File(dir, "custom_qr.png")
            val current = load()

            val filled = mutableListOf<String>()
            val finalSquareBmp: Bitmap
            val updatedInfo: QrPaymentInfo

            if (parsed != null) {
                // Regenerate a perfectly crisp 1:1 square QR from the decoded payload
                finalSquareBmp = generateQrBitmap(parsed.rawPayload, 640)
                val newBank = parsed.bankName ?: current.bankName
                val newShort = parsed.bankShortName ?: current.bankShortName
                val newNumber = parsed.accountNumber ?: current.accountNumber
                val newHolder = parsed.accountHolder ?: current.accountHolder

                if (parsed.bankName != null || parsed.bankShortName != null) filled.add("Ngân hàng")
                if (parsed.accountNumber != null) filled.add("STK")
                if (parsed.accountHolder != null) filled.add("Tên")

                updatedInfo = current.copy(
                    bankName = newBank,
                    bankShortName = newShort,
                    accountNumber = newNumber,
                    accountHolder = newHolder,
                    customQrPath = dest.absolutePath,
                    rawQrPayload = parsed.rawPayload
                )
            } else {
                // Fallback: center-crop into a clean square so it never stretches
                finalSquareBmp = VietQrParser.centerCropSquare(rawBitmap, 640)
                updatedInfo = current.copy(
                    customQrPath = dest.absolutePath,
                    rawQrPayload = null
                )
            }

            FileOutputStream(dest).use { out ->
                finalSquareBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            save(updatedInfo)

            QrImportResult(
                info = updatedInfo,
                scannedSuccessfully = parsed != null,
                autoFilledFields = filled
            )
        }.getOrNull()
    }

    fun clearCustomImage() {
        val current = load()
        current.customQrPath?.let { runCatching { File(it).delete() } }
        save(current.copy(customQrPath = null, rawQrPayload = null))
    }

    fun loadQrBitmap(sizePx: Int = 512): Bitmap {
        val info = load()
        // If we have a decoded raw QR payload, regenerate at exact target square size for maximum sharpness
        if (!info.rawQrPayload.isNullOrBlank()) {
            runCatching { return generateQrBitmap(info.rawQrPayload, sizePx) }
        }
        val path = info.customQrPath
        if (!path.isNullOrBlank() && File(path).exists()) {
            val decoded = BitmapFactory.decodeFile(path)
            if (decoded != null) return VietQrParser.centerCropSquare(decoded, sizePx)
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
        private const val KEY_RAW_PAYLOAD = "raw_qr_payload"

        fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap {
            val hints = mapOf(
                EncodeHintType.MARGIN to 2,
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
