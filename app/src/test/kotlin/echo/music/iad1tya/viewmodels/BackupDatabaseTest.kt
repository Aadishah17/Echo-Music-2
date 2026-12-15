package echo.music.iad1tya.viewmodels

import java.io.RandomAccessFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BackupDatabaseTest {
  @get:Rule val folder = TemporaryFolder()

  @Test
  fun rejectsMissingAndInMemoryPathsBeforeReplacingTheLibrary() {
    for (path in listOf(null, "", ":memory:", folder.root.absolutePath)) {
      assertThrows(IllegalStateException::class.java) { requireDatabaseFile(path) }
    }
    val current = folder.newFile("library.db")
    assertEquals(current, requireDatabaseFile(current.absolutePath))
  }

  @Test
  fun readsTheVersionOnlyFromACompleteSQLitePage() {
    val backup = folder.newFile("backup.db")
    RandomAccessFile(backup, "rw").use {
      it.setLength(4096)
      assertThrows(IllegalStateException::class.java) { readBackupVersion(backup) }
      it.writeBytes("SQLite format 3\u0000")
      it.writeShort(4096)
      it.seek(60)
      it.writeInt(48)
      assertEquals(48, readBackupVersion(backup))
      it.setLength(4095)
      assertThrows(IllegalStateException::class.java) { readBackupVersion(backup) }
    }
  }
}
