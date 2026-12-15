package echo.music.iad1tya.api

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmptyTranslationResponseTest {
  private val calls = AtomicInteger()

  private fun replyWith(vararg bodies: String) =
    OkHttpClient.Builder()
      .addInterceptor { chain ->
        val body = bodies[calls.getAndIncrement()]
        Response.Builder()
          .request(chain.request())
          .protocol(Protocol.HTTP_1_1)
          .code(200)
          .message("OK")
          .body(body.toResponseBody())
          .build()
      }
      .build()

  @Test
  fun deepLTriesAgainAfterAnEmptySuccess() = runBlocking {
    val client = replyWith("", """{"translations":[{"text":"Hello"}]}""")
    val result = DeepLService.translate("Hola", "en", "test", maxRetries = 2, callFactory = client)

    assertEquals(listOf("Hello"), result.getOrThrow())
    assertEquals(2, calls.get())
  }

  @Test
  fun mistralStopsAfterTheLastBlankResponse() = runBlocking {
    val result =
      MistralService.translate(
        "Hola",
        "en",
        "test",
        "test-model",
        "Literal",
        maxRetries = 1,
        callFactory = replyWith("  "),
      )

    assertTrue(result.isFailure)
    assertEquals("Empty translation response", result.exceptionOrNull()?.message)
    assertEquals(1, calls.get())
  }
}
