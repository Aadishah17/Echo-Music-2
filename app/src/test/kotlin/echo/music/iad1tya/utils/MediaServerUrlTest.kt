package echo.music.iad1tya.utils

import echo.music.iad1tya.data.sources.extra.saavnMediaUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaServerUrlTest {
  @Test
  fun serverAddressesDefaultToHttpsAndKeepTheBasePath() {
    assertEquals("https://music.example:8096/library", mediaServerUrl("music.example:8096/library/"))
    assertEquals("https://192.168.1.2", mediaServerUrl(" https://192.168.1.2 "))
    assertNull(mediaServerUrl("http://192.168.1.2"))
    assertNull(mediaServerUrl("https://user:secret@music.example"))
    assertNull(mediaServerUrl("file:///tmp"))
    assertNull(mediaServerUrl(" "))
  }

  @Test
  fun cleartextIsLimitedToExplicitLoopbackHosts() {
    for (host in listOf("localhost", "127.0.0.1", "[::1]")) {
      assertEquals("http://$host:8096", mediaServerUrl("http://$host:8096"))
      assertTrue(isAllowedSocketUrl("ws://$host:8080/ws"))
    }
    assertTrue(isAllowedSocketUrl("wss://music.example/ws"))
    assertFalse(isAllowedSocketUrl("ws://localhost.example/ws"))
    assertFalse(isAllowedSocketUrl("ws://localhost@evil.example/ws"))
    assertFalse(isAllowedSocketUrl("https://music.example"))
    assertFalse(isAllowedSocketUrl("wss://"))
  }

  @Test
  fun decodedMediaUrlsStayOnTheProviderCdnAndUseTls() {
    val path = "/song_320.mp4?token=a%2Bb"
    assertEquals("https://aac.saavncdn.com$path", saavnMediaUrl("http://aac.saavncdn.com$path"))
    assertEquals("https://aac.saavncdn.com$path", saavnMediaUrl("https://aac.saavncdn.com$path"))
    assertNull(saavnMediaUrl("https://aac.saavncdn.com.example/song"))
    assertNull(saavnMediaUrl("https://evilsaavncdn.com/song"))
    assertNull(saavnMediaUrl("https://user@aac.saavncdn.com/song"))
    assertNull(saavnMediaUrl("http://aac.saavncdn.com:8080/song"))
    assertNull(saavnMediaUrl("file:///tmp/song"))
  }
}
