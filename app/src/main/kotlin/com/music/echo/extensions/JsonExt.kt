package echo.music.iad1tya.extensions

import org.json.JSONObject

/** Preserve missing fields and explicit JSON nulls without turning them into the text "null". */
internal fun JSONObject.optStringOrNull(name: String): String? =
  if (isNull(name)) null else optString(name)
