package echo.music.iad1tya.ui.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction

// Results stay in the current list, so the field needs a keyboard without an expanded search overlay.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InlineSearchField(
  state: TextFieldState,
  modifier: Modifier = Modifier,
  placeholder: @Composable () -> Unit,
  leadingIcon: @Composable () -> Unit,
  trailingIcon: @Composable (() -> Unit)? = null,
  onSearch: () -> Unit = {},
) {
  val background = SearchBarDefaults.colors().containerColor
  TextField(
    state = state,
    modifier = modifier,
    lineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    onKeyboardAction = { onSearch() },
    placeholder = placeholder,
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    shape = SearchBarDefaults.inputFieldShape,
    colors =
      TextFieldDefaults.colors(
        focusedContainerColor = background,
        unfocusedContainerColor = background,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
      ),
  )
}
