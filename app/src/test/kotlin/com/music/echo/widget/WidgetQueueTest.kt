package echo.music.iad1tya.widget

import android.os.Parcel
import echo.music.iad1tya.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 35])
class WidgetQueueTest {
  @Test
  fun aFullQueueWithLongMetadataLeavesRoomForTheRestOfTheWidget() {
    val packageName = RuntimeEnvironment.getApplication().packageName
    val longName = "music".repeat(4_096)
    val rows = buildWidgetQueue(packageName, List(50) { WidgetQueueItem(it, longName, longName, false) })
    val parcel = Parcel.obtain()
    try {
      assertEquals(50, rows.itemCount)
      repeat(rows.itemCount) { rows.getItemView(it).writeToParcel(parcel, 0) }
      assertTrue("Queue payload was ${parcel.dataSize()} bytes", parcel.dataSize() < 256 * 1024)
    } finally {
      parcel.recycle()
    }
  }

  @Test
  fun shuffledTracksKeepTheirPlaybackIndicesWhenTheQueueChanges() {
    val packageName = RuntimeEnvironment.getApplication().packageName
    val queue =
      mutableListOf(
        WidgetQueueItem(7, "First", "Artist", false),
        WidgetQueueItem(2, "Second", "Artist", false),
      )
    val rows = buildWidgetQueue(packageName, queue)
    queue.clear()
    val empty = buildWidgetQueue(packageName, queue)

    assertEquals(2, rows.itemCount)
    assertEquals(7L, rows.getItemId(0))
    assertEquals(2L, rows.getItemId(1))
    assertEquals(R.layout.widget_queue_item, rows.getItemView(0).layoutId)
    assertFalse(rows.hasStableIds())
    assertEquals(0, empty.itemCount)
    assertEquals(1, empty.viewTypeCount)
  }
}
