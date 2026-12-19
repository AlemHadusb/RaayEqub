package com.example.data.repository

import com.example.data.model.EqubMember
import com.example.data.remote.RemoteMemberDto
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class EqubBackupFile(
    val app: String = "ራኣይ ዕቁብ",
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val deviceId: String = "",
    val members: List<RemoteMemberDto> = emptyList()
)

object CsvJsonBackupHelper {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(EqubBackupFile::class.java).indent("  ")

    fun exportCsv(members: List<EqubMember>): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel renders Ge'ez/Tigrinya script accurately
        sb.append('\uFEFF')
        val baseHeaders = listOf(
            "ተራ ቁፅሪ",
            "መፍለይ ቁፅሪ",
            "ሙሉእ ሽም",
            "ስልኪ",
            "ማዓልታዊ ክፍሊት",
            "ዝተኣከበ ብር",
            "መጠን ብር ዝወሰዶ",
            "ግልጋሎት ክፍሊት",
            "Balance ብር"
        )
        val dayHeaders = (1..EqubMember.CYCLE_DAYS).map { "መዓልቲ $it" }
        sb.append((baseHeaders + dayHeaders).joinToString(",") { escapeCsv(it) })
        sb.append('\n')

        members.sortedBy { it.serial }.forEach { m ->
            val baseCols = listOf(
                m.serial.toString(),
                m.memberId,
                m.name,
                m.phone,
                m.dailyRate.toString(),
                m.collected.toString(),
                m.taken.toString(),
                m.serviceFee.toString(),
                m.balance.toString()
            )
            val dayCols = (1..EqubMember.CYCLE_DAYS).map { day ->
                (m.days[day] ?: 0L).toString()
            }
            sb.append((baseCols + dayCols).joinToString(",") { escapeCsv(it) })
            sb.append('\n')
        }
        return sb.toString()
    }

    fun exportJson(members: List<EqubMember>, deviceId: String): String {
        val file = EqubBackupFile(
            deviceId = deviceId,
            members = members.sortedBy { it.serial }.map { RemoteMemberDto.fromEntity(it) }
        )
        return backupAdapter.toJson(file)
    }

    fun parseJsonBackup(json: String): EqubBackupFile? {
        return try {
            backupAdapter.fromJson(json.trim())
        } catch (_: Exception) {
            null
        }
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
