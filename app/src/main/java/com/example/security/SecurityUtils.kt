package com.example.security

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

object SecurityUtils {
    private const val DEVICE_SALT = "raay_equb_device_bind_v1"

    // Default initial PIN hash for "4400" (never stored or displayed as plaintext hint in UI)
    fun defaultAdminPinHash(): String = hashPin("4400")

    fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("raay_pin:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun generateDeviceId(): String = UUID.randomUUID().toString()

    fun computeDeviceSignature(deviceId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$DEVICE_SALT:$deviceId".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyDeviceBinding(deviceId: String, storedSignature: String): Boolean {
        if (deviceId.isBlank() || storedSignature.isBlank()) return false
        return computeDeviceSignature(deviceId) == storedSignature
    }

    fun isAutomaticDateTimeEnabled(context: Context): Boolean {
        return try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 0) == 1
        } catch (_: Exception) {
            false
        }
    }

    fun normalizePhone(phone: String): String {
        val digits = phone.trim().replace(" ", "").replace("-", "")
        return when {
            digits.startsWith("+251") -> "0" + digits.removePrefix("+251")
            digits.startsWith("251") && digits.length >= 12 -> "0" + digits.removePrefix("251")
            digits.startsWith("+291") -> "0" + digits.removePrefix("+291")
            else -> digits
        }
    }
}

data class EthiopianDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    val monthNameTigrinya: String
        get() = ETHIOPIAN_MONTHS.getOrElse(month - 1) { "" }

    fun formatted(): String = "$monthNameTigrinya $day, $year ዓ.ም"

    companion object {
        private val ETHIOPIAN_MONTHS = listOf(
            "መስከረም",
            "ጥቅምቲ",
            "ሕዳር",
            "ታሕሳስ",
            "ጥሪ",
            "ለካቲት",
            "መጋቢት",
            "ሚያዝያ",
            "ግንቦት",
            "ሰነ",
            "ሓምለ",
            "ነሓሰ",
            "ጳጉሜን"
        )
    }
}

object FormatUtils {
    private const val JD_EPOCH_OFFSET_AMETE_MIHRET = 1723856
    private val numberFormat = NumberFormat.getNumberInstance(Locale.US)

    fun formatBirr(amount: Long, showPlusSign: Boolean = false): String {
        return when {
            amount < 0L -> "-${numberFormat.format(kotlin.math.abs(amount))} ብር"
            amount > 0L && showPlusSign -> "+${numberFormat.format(amount)} ብር"
            else -> "${numberFormat.format(amount)} ብር"
        }
    }

    fun formatNumber(amount: Long): String {
        return if (amount < 0L) {
            "-${numberFormat.format(kotlin.math.abs(amount))}"
        } else {
            numberFormat.format(amount)
        }
    }

    fun gregorianToEthiopian(gYear: Int, gMonthOneBased: Int, gDay: Int): EthiopianDate {
        val a = (14 - gMonthOneBased) / 12
        val y = gYear + 4800 - a
        val m = gMonthOneBased + 12 * a - 3
        val jdn = gDay + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045

        val offset = jdn - JD_EPOCH_OFFSET_AMETE_MIHRET
        val r = offset % 1461
        val n = (r % 365) + 365 * (r / 1460)
        val ethYear = 4 * (offset / 1461) + (r / 365) - (r / 1460)
        val ethMonth = (n / 30) + 1
        val ethDay = (n % 30) + 1
        return EthiopianDate(year = ethYear, month = ethMonth, day = ethDay)
    }

    fun formatEthiopianDate(timestampMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val eth = gregorianToEthiopian(
            gYear = cal.get(Calendar.YEAR),
            gMonthOneBased = cal.get(Calendar.MONTH) + 1,
            gDay = cal.get(Calendar.DAY_OF_MONTH)
        )
        return eth.formatted()
    }

    fun formatEthiopianTime(timestampMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val ethHourRaw = (hour24 + 6) % 12
        val ethHour = if (ethHourRaw == 0) 12 else ethHourRaw
        val period = when (hour24) {
            in 6..11 -> "ንግሆ"
            in 12..17 -> "ቀትሪ"
            in 18..23 -> "ምሸት"
            else -> "ለይቲ"
        }
        return String.format(Locale.US, "%d:%02d %s", ethHour, minute, period)
    }

    fun isSameCalendarDay(ts1: Long, ts2: Long): Boolean {
        if (ts1 <= 0L || ts2 <= 0L) return false
        val c1 = Calendar.getInstance().apply { timeInMillis = ts1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = ts2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
            c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    fun formatTimestamp(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "ገና ኣይተመሳሰለን"
        return "${formatEthiopianDate(timestampMillis)} • ${formatEthiopianTime(timestampMillis)}"
    }
}
