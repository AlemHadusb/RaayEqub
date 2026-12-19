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
}
