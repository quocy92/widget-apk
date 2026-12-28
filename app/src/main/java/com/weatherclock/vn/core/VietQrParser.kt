package com.weatherclock.vn.core

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.Result
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import kotlin.math.max
import kotlin.math.min

data class ParsedQrResult(
    val rawPayload: String,
    val bankName: String?,
    val bankShortName: String?,
    val accountNumber: String?,
    val accountHolder: String?,
    val isVietQr: Boolean,
    val qrBounds: Rect?
)

/**
 * Decodes QR images using ZXing and parses Vietnamese NAPAS 247 / VietQR (EMVCo TLV)
 * payloads to automatically fill bank name, short code, account number, and holder name.
 */
object VietQrParser {

    // NAPAS 247 Bank BIN -> Pair(ShortName, FullVietnameseName)
    private val BANK_BIN_MAP: Map<String, Pair<String, String>> = mapOf(
        "970407" to ("TCB" to "KỸ THƯƠNG VIỆT NAM"),
        "970436" to ("VCB" to "VIETCOMBANK"),
        "970422" to ("MB" to "MB BANK (QUÂN ĐỘI)"),
        "970415" to ("CTG" to "VIETINBANK"),
        "970418" to ("BIDV" to "BIDV"),
        "970416" to ("ACB" to "ACB (Á CHÂU)"),
        "970405" to ("VBA" to "AGRIBANK"),
        "970403" to ("STB" to "SACOMBANK"),
        "970423" to ("TPB" to "TPBANK"),
        "970432" to ("VPB" to "VPBANK"),
        "970441" to ("VIB" to "VIB (QUỐC TẾ)"),
        "970437" to ("HDB" to "HDBANK"),
        "970448" to ("OCB" to "OCB (PHƯƠNG ĐÔNG)"),
        "970426" to ("MSB" to "MSB (HÀNG HẢI)"),
        "970443" to ("SHB" to "SHB (SÀI GÒN HÀ NỘI)"),
        "970431" to ("EIB" to "EXIMBANK"),
        "970440" to ("SSB" to "SEABANK"),
        "970428" to ("NAB" to "NAM Á BANK"),
        "970449" to ("LPB" to "LPBANK"),
        "970454" to ("BVB" to "BVBANK (BẢN VIỆT)"),
        "970429" to ("SCB" to "SCB"),
        "970409" to ("BAB" to "BẮC Á BANK"),
        "970414" to ("OCEANBANK" to "OCEANBANK"),
        "970425" to ("ABB" to "ABBANK"),
        "970427" to ("VAB" to "VIETABANK"),
        "970452" to ("KLB" to "KIENLONGBANK"),
        "970438" to ("BVB" to "BAOVIETBANK"),
        "970406" to ("DAB" to "DONGA BANK"),
        "970412" to ("PVCB" to "PVCOMBANK"),
        "970419" to ("NCB" to "NCB"),
        "970424" to ("SHBVN" to "SHINHAN BANK"),
        "970433" to ("VBB" to "VIETBANK"),
        "970458" to ("UOB" to "UOB VIỆT NAM"),
        "970457" to ("WVN" to "WOORI BANK"),
        "970430" to ("PGB" to "PGBANK"),
        "970446" to ("COOPBANK" to "CO-OPBANK"),
        "970400" to ("SGB" to "SAIGONBANK"),
        "970408" to ("GPB" to "GPBANK"),
        "970421" to ("VRB" to "VRB"),
        "970439" to ("PBVN" to "PUBLIC BANK"),
        "970442" to ("HLBVN" to "HONG LEONG BANK"),
        "970444" to ("CBB" to "CBBANK"),
        "970434" to ("IVB" to "INDOVINA BANK"),
        "971005" to ("VTLMONEY" to "VIETTEL MONEY"),
        "971011" to ("VNPTMONEY" to "VNPT MONEY"),
        "963388" to ("TIMO" to "TIMO BY BVBank"),
        "546034" to ("CAKE" to "CAKE BY VPBANK"),
        "546035" to ("UBANK" to "UBANK BY VPBANK"),
        "970462" to ("KBHN" to "KOOKMIN BANK"),
        "970463" to ("HSBC" to "HSBC VIỆT NAM"),
        "970459" to ("SCVN" to "STANDARD CHARTERED"),
        "970460" to ("CITI" to "CITIBANK")
    )

    fun scanAndParse(bitmap: Bitmap): ParsedQrResult? {
        val result = decodeBitmap(bitmap) ?: return null
        val raw = result.text?.trim().orEmpty()
        if (raw.isEmpty()) return null

        val bounds = computeQrBounds(result, bitmap.width, bitmap.height)
        return parsePayload(raw, bounds)
    }

    private fun decodeBitmap(source: Bitmap): Result? {
        val scaled = scaleForScan(source, maxDim = 1400)
        val w = scaled.width
        val h = scaled.height
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        val luminance = RGBLuminanceSource(w, h, pixels)

        val hints = mapOf(
            DecodeHintType.TRY_HARDER to true,
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.CHARACTER_SET to "UTF-8"
        )
        val reader = MultiFormatReader()

        // Try HybridBinarizer first, then GlobalHistogramBinarizer for screenshots with soft contrast
        runCatching {
            val binary = BinaryBitmap(HybridBinarizer(luminance))
            return reader.decode(binary, hints)
        }
        runCatching {
            reader.reset()
            val binary = BinaryBitmap(GlobalHistogramBinarizer(luminance))
            return reader.decode(binary, hints)
        }

        // Also try cropped middle 70% region (common in tall mobile banking app screenshots)
        if (h > w * 1.15f) {
            val cropTop = (h * 0.12f).toInt()
            val cropH = (h * 0.72f).toInt().coerceAtMost(h - cropTop)
            val cropped = Bitmap.createBitmap(scaled, 0, cropTop, w, cropH)
            val cw = cropped.width
            val ch = cropped.height
            val cPixels = IntArray(cw * ch)
            cropped.getPixels(cPixels, 0, cw, 0, 0, cw, ch)
            val cLum = RGBLuminanceSource(cw, ch, cPixels)
            runCatching {
                reader.reset()
                return reader.decode(BinaryBitmap(HybridBinarizer(cLum)), hints)
            }
            runCatching {
                reader.reset()
                return reader.decode(BinaryBitmap(GlobalHistogramBinarizer(cLum)), hints)
            }
        }
        return null
    }

    private fun scaleForScan(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    private fun computeQrBounds(result: Result, w: Int, h: Int): Rect? {
        val pts = result.resultPoints ?: return null
        if (pts.isEmpty()) return null
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = Float.MIN_VALUE
        var maxY = Float.MIN_VALUE
        pts.forEach { pt ->
            if (pt != null) {
                minX = min(minX, pt.x)
                minY = min(minY, pt.y)
                maxX = max(maxX, pt.x)
                maxY = max(maxY, pt.y)
            }
        }
        if (minX >= maxX || minY >= maxY) return null
        val side = max(maxX - minX, maxY - minY)
        val margin = side * 0.22f
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        val half = side / 2f + margin
        return Rect(
            (cx - half).toInt().coerceIn(0, w - 1),
            (cy - half).toInt().coerceIn(0, h - 1),
            (cx + half).toInt().coerceIn(1, w),
            (cy + half).toInt().coerceIn(1, h)
        )
    }

    fun parsePayload(raw: String, bounds: Rect? = null): ParsedQrResult {
        // Check EMVCo / VietQR payload (starts with "000201")
        if (raw.startsWith("000201") || raw.contains("A000000727")) {
            val topTags = parseTlv(raw)
            val holderName = topTags["59"]?.takeIf { it.isNotBlank() }?.uppercase()
            var bankBin: String? = null
            var accountNumber: String? = null

            // Tag 38 (NAPAS 247) or Tag 26..51 fallback
            val merchantInfoRaw = topTags["38"] ?: topTags["39"] ?: topTags["26"]
            if (merchantInfoRaw != null) {
                val subTags = parseTlv(merchantInfoRaw)
                val beneficiaryRaw = subTags["01"]
                if (beneficiaryRaw != null) {
                    val benTags = parseTlv(beneficiaryRaw)
                    if (benTags.isNotEmpty()) {
                        bankBin = benTags["00"]?.takeIf { it.length in 6..8 }
                        accountNumber = benTags["01"]?.takeIf { it.isNotBlank() }
                    } else {
                        accountNumber = beneficiaryRaw
                    }
                }
            }

            val bankPair = bankBin?.let { BANK_BIN_MAP[it] }
            return ParsedQrResult(
                rawPayload = raw,
                bankName = bankPair?.second ?: bankBin?.let { "Ngân hàng (BIN $it)" },
                bankShortName = bankPair?.first ?: bankBin,
                accountNumber = accountNumber,
                accountHolder = holderName,
                isVietQr = true,
                qrBounds = bounds
            )
        }

        // Check custom plain format generated by this app
        if (raw.contains("BANK:") && raw.contains("ACC:")) {
            val parts = raw.split("|").associate {
                val idx = it.indexOf(':')
                if (idx > 0) it.substring(0, idx) to it.substring(idx + 1) else it to ""
            }
            val shortName = parts["BANK"]?.takeIf { it.isNotBlank() }
            val matched = BANK_BIN_MAP.values.firstOrNull { it.first.equals(shortName, ignoreCase = true) }
            return ParsedQrResult(
                rawPayload = raw,
                bankName = matched?.second ?: shortName,
                bankShortName = shortName,
                accountNumber = parts["ACC"]?.takeIf { it.isNotBlank() },
                accountHolder = parts["NAME"]?.takeIf { it.isNotBlank() },
                isVietQr = false,
                qrBounds = bounds
            )
        }

        return ParsedQrResult(
            rawPayload = raw,
            bankName = null,
            bankShortName = null,
            accountNumber = null,
            accountHolder = null,
            isVietQr = false,
            qrBounds = bounds
        )
    }

    /**
     * Parses EMVCo TLV string: 2-char tag + 2-char decimal length + value.
     */
    private fun parseTlv(input: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        var idx = 0
        while (idx + 4 <= input.length) {
            val tag = input.substring(idx, idx + 2)
            val lenStr = input.substring(idx + 2, idx + 4)
            val len = lenStr.toIntOrNull() ?: break
            val valStart = idx + 4
            val valEnd = valStart + len
            if (len < 0 || valEnd > input.length) break
            map[tag] = input.substring(valStart, valEnd)
            idx = valEnd
        }
        return map
    }

    /**
     * Center-crops any image into a strict 1:1 square bitmap (fallback when QR cannot be decoded).
     */
    fun centerCropSquare(bitmap: Bitmap, sizePx: Int = 600): Bitmap {
        val side = min(bitmap.width, bitmap.height)
        val x = (bitmap.width - side) / 2
        val y = (bitmap.height - side) / 2
        val square = Bitmap.createBitmap(bitmap, x, y, side, side)
        return if (side == sizePx) square else Bitmap.createScaledBitmap(square, sizePx, sizePx, true)
    }
}
