package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.security.FormatUtils
import com.squareup.moshi.JsonClass

@Entity(
    tableName = "members",
    indices = [
        Index(value = ["memberId"], unique = true),
        Index(value = ["serial"], unique = true)
    ]
)
@JsonClass(generateAdapter = true)
data class EqubMember(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val serial: Int,
    val name: String,
    val memberId: String,
    val phone: String,
    val dailyRate: Long,
    val days: Map<Int, Long> = emptyMap(),
    val dayTimestamps: Map<Int, Long> = emptyMap(),
    val taken: Long = 0L,
    val serviceFee: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val collected: Long
        get() = days.entries
            .filter { it.key in 1..180 && it.value > 0L }
            .sumOf { it.value }

    fun collectedOnDay(referenceMillis: Long = System.currentTimeMillis()): Long {
        return days.entries
            .filter { (day, amount) ->
                day in 1..CYCLE_DAYS && amount > 0L &&
                    FormatUtils.isSameCalendarDay(dayTimestamps[day] ?: 0L, referenceMillis)
            }
            .sumOf { it.value }
    }

    val balance: Long
        get() = (collected - taken) - serviceFee

    val paidDaysCount: Int
        get() = days.count { it.key in 1..180 && it.value > 0L }

    fun nextEmptyDay(): Int {
        for (day in 1..180) {
            if ((days[day] ?: 0L) <= 0L) {
                return day
            }
        }
        return 180
    }

    companion object {
        const val CYCLE_DAYS = 180

        fun seedSampleMember(): EqubMember = EqubMember(
            serial = 1,
            name = "ኣለም ሓዱሽ",
            memberId = "RQ-01",
            phone = "0985005583",
            dailyRate = 10_000L,
            days = mapOf(
                1 to 20_000L,
                2 to 10_000L,
                3 to 10_000L
            ),
            taken = 150_000L,
            serviceFee = 20_000L
        )
    }
}

data class EqubSummary(
    val totalMembers: Int = 0,
    val todayIncome: Long = 0L,
    val totalCollected: Long = 0L,
    val totalTaken: Long = 0L,
    val totalServiceFee: Long = 0L,
    val netBalance: Long = 0L,
    val negativeCount: Int = 0,
    val positiveCount: Int = 0,
    val zeroCount: Int = 0
)

enum class MemberFilter {
    ALL,
    NEGATIVE,
    POSITIVE,
    ZERO
}
