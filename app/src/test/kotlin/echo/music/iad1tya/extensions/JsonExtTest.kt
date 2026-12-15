package echo.music.iad1tya.extensions

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class JsonExtTest {
  @Test
  fun optionalStringsDistinguishMissingValuesFromLiteralText() {
    val obj = JSONObject("""{"unset":null,"empty":"","text":"null","name":"Echo"}""")

    assertNull(obj.optStringOrNull("missing"))
    assertNull(obj.optStringOrNull("unset"))
    assertEquals("", obj.optStringOrNull("empty"))
    assertEquals("null", obj.optStringOrNull("text"))
    assertEquals("Echo", obj.optStringOrNull("name"))
  }
}
