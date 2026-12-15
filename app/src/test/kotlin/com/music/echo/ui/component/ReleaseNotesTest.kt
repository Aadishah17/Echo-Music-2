package echo.music.iad1tya.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.style.TextDecoration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesTest {
  @Test
  fun onlyLinkLabelsAreInteractiveAndEachOpensItsOwnDestination() {
    val opened = mutableListOf<String>()
    val notes =
      "- **See** [changes](https://example.org/log), www.example.org and https://example.org/help"
        .formatReleaseNotes(Color.Blue, Color.Gray) { opened.add(it) }

    assertEquals("See changes, www.example.org and https://example.org/help", notes.text)
    val links = notes.getLinkAnnotations(0, notes.length)
    assertEquals(
      listOf("changes", "www.example.org", "https://example.org/help"),
      links.map { notes.text.substring(it.start, it.end) },
    )
    assertTrue(opened.isEmpty())
    for (range in links) {
      val link = range.item as LinkAnnotation.Url
      assertEquals(TextDecoration.Underline, link.styles?.style?.textDecoration)
      link.linkInteractionListener!!.onClick(link)
    }
    assertEquals(
      listOf("https://example.org/log", "https://www.example.org", "https://example.org/help"),
      opened,
    )
  }

  @Test
  fun inlineCodeDoesNotBecomeALink() {
    val notes = "`https://example.org`".formatReleaseNotes(Color.Blue, Color.Gray) { error(it) }
    assertEquals("https://example.org", notes.text)
    assertTrue(notes.getLinkAnnotations(0, notes.length).isEmpty())
  }
}
