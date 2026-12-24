package echo.music.iad1tya.ui.component

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import echo.music.iad1tya.R
import echo.music.iad1tya.lansync.LanSyncManager

/** Offer access only on screens that can use it. Public servers never need this grant. */
@Composable
internal fun LocalNetworkAccess() {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return
  val context = LocalContext.current
  val manager = remember(context) { LanSyncManager.getInstance(context) }
  val allowed by manager.localNetworkAccess.collectAsState()
  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { manager.refreshNetworkAccess() }
  if (allowed) return

  var denied by rememberSaveable { mutableStateOf(false) }
  val request =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      denied = !granted
      manager.refreshNetworkAccess()
    }
  Column {
    Text(stringResource(R.string.local_network_explanation), style = MaterialTheme.typography.bodyMedium)
    TextButton(
      onClick = {
        if (denied) {
          context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()),
          )
        } else {
          request.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
      },
    ) {
      Text(stringResource(if (denied) R.string.local_network_settings else R.string.local_network_allow))
    }
  }
}
