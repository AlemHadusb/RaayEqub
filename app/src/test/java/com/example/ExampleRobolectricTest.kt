package com.example

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.EqubMember
import com.example.data.repository.CsvJsonBackupHelper
import com.example.data.repository.FileExportImportHelper
import com.example.data.repository.MemberMiniAppGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `export csv json mini app and list backups safely`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sample = EqubMember.seedSampleMember()

    val csv = CsvJsonBackupHelper.exportCsv(listOf(sample))
    val csvResult = FileExportImportHelper.saveExportFile(
      context = context,
      fileName = "test_report.csv",
      mimeType = "text/csv",
      content = csv
    )
    assertNotNull(csvResult)
    assertTrue(csvResult!!.cacheFile.exists())
    val csvUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvResult.cacheFile)
    assertNotNull(csvUri)

    val json = CsvJsonBackupHelper.exportJson(listOf(sample), "dev-1")
    val jsonResult = FileExportImportHelper.saveExportFile(
      context = context,
      fileName = "test_backup.json",
      mimeType = "application/json",
      content = json,
      alsoSaveInternalBackup = true
    )
    assertNotNull(jsonResult)
    val backups = FileExportImportHelper.listLocalBackups(context)
    assertTrue(backups.any { it.fileName == "test_backup.json" })
    val restoredText = backups.first { it.fileName == "test_backup.json" }.readContent()
    assertEquals(json, restoredText)

    val logoUri = MemberMiniAppGenerator.loadLogoDataUri(context)
    assertTrue(logoUri.startsWith("data:image/png;base64,"))
    val html = MemberMiniAppGenerator.generateHtml("https://script.google.com/macros/s/demo/exec", logoUri)
    val htmlResult = FileExportImportHelper.saveExportFile(
      context = context,
      fileName = "raay_equb_member_mini.html",
      mimeType = "text/html",
      content = html
    )
    assertNotNull(htmlResult)
    assertTrue(htmlResult!!.cacheFile.exists())
  }

  @Test
  fun `room persists day timestamps and computes today income sum accurately`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.local.EqubDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = com.example.data.repository.EqubRepository(
        db.memberDao(),
        com.example.data.local.AppPreferences(context),
        com.example.data.remote.GoogleSheetSyncService()
      )
      val id1 = repo.saveNewMember(1, "ኪብሮም", "RQ-01", "0914556677", 10_000L, 0L, 0L).getOrThrow()
      val today = System.currentTimeMillis()
      val yesterday = today - 24 * 60 * 60 * 1000L

      repo.recordDayPayment(id1, 1, 10_000L, yesterday).getOrThrow()
      repo.recordDayPayment(id1, 2, 10_000L, today).getOrThrow()
      repo.recordDayPayment(id1, 3, 15_000L, today).getOrThrow()

      val members = db.memberDao().getAllMembersOnce()
      val summary = com.example.ui.viewmodel.EqubViewModel.computeSummary(members, today)
      assertEquals(35_000L, summary.totalCollected)
      assertEquals(25_000L, summary.todayIncome)
    } finally {
      db.close()
    }
  }

  @Test
  fun `suggested default member id uses 3-digit 001 format sequentially`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.local.EqubDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = com.example.data.repository.EqubRepository(
        db.memberDao(),
        com.example.data.local.AppPreferences(context),
        com.example.data.remote.GoogleSheetSyncService()
      )
      assertEquals(1 to "001", repo.getNextSerialAndMemberId())
      repo.saveNewMember(1, "ኣባል 1", "001", "0911111111", 1_000L, 0L, 0L).getOrThrow()
      assertEquals(2 to "002", repo.getNextSerialAndMemberId())

      repo.saveNewMember(7, "ኣባል 7", "007", "0977777777", 1_000L, 0L, 0L).getOrThrow()
      assertEquals(8 to "008", repo.getNextSerialAndMemberId())
    } finally {
      db.close()
    }
  }
}
