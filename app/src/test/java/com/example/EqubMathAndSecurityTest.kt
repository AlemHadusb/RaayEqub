package com.example

import com.example.data.model.EqubMember
import com.example.data.repository.CsvJsonBackupHelper
import com.example.security.FormatUtils
import com.example.security.SecurityUtils
import com.example.ui.viewmodel.EqubViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class EqubMathAndSecurityTest {

    @Test
    fun sampleMemberMathMatchesSpecification() {
        val sample = EqubMember.seedSampleMember()
        assertEquals(1, sample.serial)
        assertEquals("ኣለም ሓዱሽ", sample.name)
        assertEquals("RQ-01", sample.memberId)
        assertEquals("0985005583", sample.phone)
        assertEquals(10_000L, sample.dailyRate)
        assertEquals(40_000L, sample.collected)
        assertEquals(150_000L, sample.taken)
        assertEquals(20_000L, sample.serviceFee)
        assertEquals(-130_000L, sample.balance)
        assertEquals(4, sample.nextEmptyDay())
        assertEquals("-130,000 ብር", FormatUtils.formatBirr(sample.balance))
    }

    @Test
    fun summaryCalculationAggregatesAllMembers() {
        val today = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 19, 10, 30, 0)
        }.timeInMillis
        val yesterday = today - 24 * 60 * 60 * 1000L

        // m1: day 1 (20k) + day 2 (10k) paid today, day 3 (10k) paid yesterday -> 30k today
        val m1 = EqubMember.seedSampleMember().copy(
            dayTimestamps = mapOf(
                1 to today,
                2 to today - 60_000L,
                3 to yesterday
            )
        )
        val m2 = EqubMember(
            serial = 2,
            name = "ሰላም",
            memberId = "RQ-02",
            phone = "0911223344",
            dailyRate = 5_000L,
            days = mapOf(1 to 50_000L),
            dayTimestamps = mapOf(1 to today),
            taken = 0L,
            serviceFee = 5_000L
        ) // bal +45k, 50k today
        val m3 = EqubMember(
            serial = 3,
            name = "ሃይለ",
            memberId = "RQ-03",
            phone = "0922334455",
            dailyRate = 5_000L,
            days = mapOf(1 to 10_000L),
            dayTimestamps = mapOf(1 to yesterday),
            taken = 8_000L,
            serviceFee = 2_000L
        ) // bal 0, 0 today

        val summary = EqubViewModel.computeSummary(listOf(m1, m2, m3), referenceMillis = today)
        assertEquals(3, summary.totalMembers)
        assertEquals(100_000L, summary.totalCollected)
        assertEquals(158_000L, summary.totalTaken)
        assertEquals(27_000L, summary.totalServiceFee)
        assertEquals(80_000L, summary.todayIncome)
        assertEquals(-85_000L, summary.netBalance)
        assertEquals(1, summary.negativeCount)
        assertEquals(1, summary.positiveCount)
        assertEquals(1, summary.zeroCount)
    }

    @Test
    fun ethiopianCalendarDateAndTimeFormattingAreAccurate() {
        val newYear2017 = FormatUtils.gregorianToEthiopian(2024, 9, 11)
        assertEquals(2017, newYear2017.year)
        assertEquals(1, newYear2017.month)
        assertEquals(1, newYear2017.day)
        assertEquals("መስከረም 1, 2017 ዓ.ም", newYear2017.formatted())

        val pagume6 = FormatUtils.gregorianToEthiopian(2023, 9, 11)
        assertEquals(2015, pagume6.year)
        assertEquals(13, pagume6.month)
        assertEquals(6, pagume6.day)
        assertEquals("ጳጉሜን 6, 2015 ዓ.ም", pagume6.formatted())

        val tahsas10 = FormatUtils.gregorianToEthiopian(2026, 12, 19)
        assertEquals(2019, tahsas10.year)
        assertEquals(4, tahsas10.month)
        assertEquals(10, tahsas10.day)
        assertEquals("ታሕሳስ 10, 2019 ዓ.ም", tahsas10.formatted())

        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 19, 6, 5, 0)
        }
        assertEquals("12:05 ንግሆ", FormatUtils.formatEthiopianTime(cal.timeInMillis))

        cal.set(Calendar.HOUR_OF_DAY, 14)
        cal.set(Calendar.MINUTE, 30)
        assertEquals("8:30 ቀትሪ", FormatUtils.formatEthiopianTime(cal.timeInMillis))

        cal.set(Calendar.HOUR_OF_DAY, 20)
        cal.set(Calendar.MINUTE, 15)
        assertEquals("2:15 ምሸት", FormatUtils.formatEthiopianTime(cal.timeInMillis))

        cal.set(Calendar.HOUR_OF_DAY, 2)
        cal.set(Calendar.MINUTE, 45)
        assertEquals("8:45 ለይቲ", FormatUtils.formatEthiopianTime(cal.timeInMillis))
    }

    @Test
    fun pinHashingAndDeviceBindingVerification() {
        val defaultHash = SecurityUtils.defaultAdminPinHash()
        assertEquals(defaultHash, SecurityUtils.hashPin("4400"))
        assertFalse(defaultHash == SecurityUtils.hashPin("1234"))

        val deviceId = SecurityUtils.generateDeviceId()
        val sig = SecurityUtils.computeDeviceSignature(deviceId)
        assertTrue(SecurityUtils.verifyDeviceBinding(deviceId, sig))
        assertFalse(SecurityUtils.verifyDeviceBinding(deviceId, "tampered-signature"))
    }

    @Test
    fun csvAndJsonBackupRoundTrip() {
        val sample = EqubMember.seedSampleMember()
        val csv = CsvJsonBackupHelper.exportCsv(listOf(sample))
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("ኣለም ሓዱሽ"))
        assertTrue(csv.contains("-130000"))

        val json = CsvJsonBackupHelper.exportJson(listOf(sample), "device-abc")
        val parsed = CsvJsonBackupHelper.parseJsonBackup(json)
        assertNotNull(parsed)
        assertEquals("device-abc", parsed!!.deviceId)
        assertEquals(1, parsed.members.size)
        val restored = parsed.members.first().toEntity()
        assertEquals(sample.collected, restored.collected)
        assertEquals(sample.balance, restored.balance)
    }

    @Test
    fun miniAppGeneratorEmbedsUrlAndTigrinyaStrings() {
        val url = "https://script.google.com/macros/s/abc123/exec"
        val html = com.example.data.repository.MemberMiniAppGenerator.generateHtml(url, "")
        assertTrue(html.contains(url))
        assertTrue(html.contains("ራኣይ ዕቁብ"))
        assertTrue(html.contains("መፍለይ ቁፅሪ"))
        assertTrue(html.contains("Balance ብር"))
        assertTrue(html.contains("ኣለም ሓዱሽ"))
        assertTrue(html.contains("0985 00 5583"))
        assertTrue(html.contains("0707 66 5583"))
        assertTrue(html.contains("t.me/AlemHadush"))
        assertTrue(html.contains("መስከረም"))
        assertTrue(html.contains("ታሕሳስ"))
        assertFalse(html.contains("ጽ"))
    }
}
