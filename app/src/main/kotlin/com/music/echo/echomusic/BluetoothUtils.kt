package echo.music.iad1tya.echomusic

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager

private fun bluetoothOutput(context: Context): AudioDeviceInfo? {
  val audioManager = context.getSystemService(AudioManager::class.java) ?: return null
  val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
  return devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP }
    ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }
}

fun isBluetoothHeadphoneConnected(context: Context): Boolean = bluetoothOutput(context) != null

fun getConnectedBluetoothDeviceName(context: Context): String? =
  bluetoothOutput(context)?.productName?.toString()

fun isBuds(name: String?): Boolean {
  if (name == null) return false
  val lowerName = name.lowercase()
  return lowerName.contains("buds") ||
    lowerName.contains("airpods") ||
    lowerName.contains("earpods") ||
    lowerName.contains("earphone") ||
    lowerName.contains("freebuds") ||
    lowerName.contains("pods")
}

fun isSpeaker(name: String?): Boolean {
  if (name == null) return false
  val lowerName = name.lowercase()
  return lowerName.contains("speaker") ||
    lowerName.contains("soundbar") ||
    lowerName.contains("homepod") ||
    lowerName.contains("echo") ||
    lowerName.contains("boombox") ||
    lowerName.contains("audio system") ||
    lowerName.contains("sound") ||
    lowerName.contains("audio") ||
    lowerName.contains("stereo") ||
    lowerName.contains("music") ||
    lowerName.contains("box") ||
    lowerName.contains("party") ||
    lowerName.contains("waves")
}
