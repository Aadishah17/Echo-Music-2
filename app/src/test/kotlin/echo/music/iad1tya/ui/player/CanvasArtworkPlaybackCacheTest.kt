package echo.music.iad1tya.ui.player

import echo.music.iad1tya.canvas.CanvasArtwork
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class CanvasArtworkPlaybackCacheTest {
  private val cache = CanvasArtworkPlaybackCache

  @After
  fun resetCache() {
    cache.clear()
    cache.setMaxSize(256)
  }

  @Test
  fun addingAndShrinkingEvictTheLeastRecentlyViewedArtwork() {
    cache.clear()
    cache.setMaxSize(2)
    val first = CanvasArtwork(name = "First")
    val third = CanvasArtwork(name = "Third")
    cache.put("1", first)
    cache.put("2", CanvasArtwork(name = "Second"))
    assertSame(first, cache.get("1"))
    cache.put("3", third)

    assertNull(cache.get("2"))
    assertSame(first, cache.get("1"))
    cache.setMaxSize(1)
    assertNull(cache.get("3"))
    assertSame(first, cache.get("1"))

    cache.setMaxSize(0)
    cache.put("3", third)
    cache.setMaxSize(2)
    assertNull(cache.get("1"))
    assertNull(cache.get("3"))
  }
}
