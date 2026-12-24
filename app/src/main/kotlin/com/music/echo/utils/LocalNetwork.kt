package echo.music.iad1tya.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal fun Context.canAccessLocalNetwork(): Boolean =
  Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN ||
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_LOCAL_NETWORK) ==
      PackageManager.PERMISSION_GRANTED

private fun String.isLoopback(): Boolean = this == "localhost" || this == "127.0.0.1" || this == "::1"

/** Match the loopback exceptions in network_security_config.xml. Never downgrade a remote URL. */
internal fun mediaServerUrl(input: String): String? {
  val value = input.trim()
  if (value.isEmpty()) return null
  val url = (if ("://" in value) value else "https://$value").toHttpUrlOrNull() ?: return null
  if (!url.isHttps && !url.host.isLoopback()) return null
  if (url.username.isNotEmpty() || url.password.isNotEmpty()) return null
  return url.toString().trimEnd('/')
}

internal fun isAllowedSocketUrl(input: String): Boolean {
  val mapped =
    when {
      input.startsWith("wss://") -> "https://" + input.removePrefix("wss://")
      input.startsWith("ws://") -> "http://" + input.removePrefix("ws://")
      else -> return false
    }
  return mediaServerUrl(mapped) != null
}
