package echo.music.iad1tya.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QueueDragTest {
  private val queue = listOf("A", "B", "C")
  private val drag = QueueDrag()

  @Test
  fun commitsOneMoveFromTheOriginalRowAcrossMultipleTargets() {
    assertFalse(drag.isActive)
    drag.start(queue, 0)
    assertTrue(drag.isActive)
    assertTrue(drag.move(queue, 0, 1))
    assertTrue(drag.move(queue, 1, 2))
    assertEquals(QueueDrag.Move(0, 2), drag.finish(queue, editable = true))
    assertFalse(drag.isActive)
    assertNull(drag.finish(queue, editable = true))
  }

  @Test
  fun continuedTouchAfterAnotherReorderCannotStartANewMove() {
    val reordered = listOf("B", "A", "C")
    drag.start(queue, 1)
    assertTrue(drag.move(queue, 1, 2))
    drag.cancel()
    assertFalse(drag.isActive)
    assertFalse(drag.move(reordered, 0, 1))
    assertFalse(drag.move(reordered, 1, 2))
    assertNull(drag.finish(reordered, editable = true))

    drag.start(reordered, 0)
    assertTrue(drag.move(reordered, 0, 2))
    assertEquals(QueueDrag.Move(0, 2), drag.finish(reordered, editable = true))
  }

  @Test
  fun dropRequiresOriginalQueueAndEditAccess() {
    for (replacement in listOf(emptyList(), queue.reversed(), queue.toList())) {
      drag.start(queue, 0)
      assertTrue(drag.move(queue, 0, 2))
      assertNull(drag.finish(replacement, editable = true))
    }
    drag.start(queue, 0)
    assertTrue(drag.move(queue, 0, 2))
    assertNull(drag.finish(queue, editable = false))
  }

  @Test
  fun queueChangeBeforeTheFirstCrossingCancelsTheGesture() {
    drag.start(queue, 1)
    assertFalse(drag.move(queue.reversed(), 1, 0))
    assertFalse(drag.move(queue, 1, 0))
    assertNull(drag.finish(queue, editable = true))
  }

  @Test
  fun ignoresInvalidRowsAndReturningToTheStartingPosition() {
    drag.start(queue, -1)
    assertFalse(drag.isActive)
    assertFalse(drag.move(queue, -1, 0))
    drag.start(queue, 1)
    assertFalse(drag.move(queue, 1, queue.size))
    assertFalse(drag.move(queue, 0, 2))
    assertTrue(drag.move(queue, 1, 2))
    assertTrue(drag.move(queue, 2, 1))
    assertNull(drag.finish(queue, editable = true))
  }
}
