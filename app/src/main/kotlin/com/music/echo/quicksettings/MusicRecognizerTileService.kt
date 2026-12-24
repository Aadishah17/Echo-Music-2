package echo.music.iad1tya.quicksettings

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import echo.music.iad1tya.R
import echo.music.iad1tya.recognition.RecognitionTileActivity

class MusicRecognizerTileService : TileService() {
  override fun onStartListening() {
    super.onStartListening()
    qsTile?.apply {
      icon = Icon.createWithResource(this@MusicRecognizerTileService, R.drawable.mic)
      state = Tile.STATE_INACTIVE
      updateTile()
    }
  }

  override fun onClick() {
    super.onClick()
    val launchIntent =
      Intent(this, RecognitionTileActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION
      }

    TileServiceCompat.startActivityAndCollapse(
      this,
      PendingIntentActivityWrapper(this, 0, launchIntent, PendingIntent.FLAG_UPDATE_CURRENT, false),
    )
  }
}
