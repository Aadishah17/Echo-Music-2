package echo.music.iad1tya.ui.player

/** Only a new handle gesture can start a move. Row crossings can outlive a cancelled drag. */
internal class QueueDrag {
  data class Move(val from: Int, val to: Int)

  private var originalQueue: List<*>? = null
  private var pending: Move? = null
  val isActive: Boolean get() = pending != null

  fun start(queue: List<*>, index: Int) {
    originalQueue = queue
    pending = if (index in queue.indices) Move(index, index) else null
  }

  fun move(queue: List<*>, source: Int, target: Int): Boolean {
    val move = pending ?: return false
    if (queue !== originalQueue) {
      cancel()
      return false
    }
    if (source != move.to || target !in queue.indices) return false
    pending = move.copy(to = target)
    return true
  }

  fun finish(queue: List<*>, editable: Boolean): Move? {
    val result = pending?.takeIf { editable && queue === originalQueue && it.from != it.to }
    cancel()
    return result
  }

  fun cancel() {
    originalQueue = null
    pending = null
  }
}
