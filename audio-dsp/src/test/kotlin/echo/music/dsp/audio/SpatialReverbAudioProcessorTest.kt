package echo.music.dsp.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@androidx.annotation.OptIn(UnstableApi::class)
class SpatialReverbAudioProcessorTest {
  @Test
  fun flushDropsThePreviousTracksReverbAndKeepsTheFormatUntilReset() {
    val processor = SpatialReverbAudioProcessor().apply { reverbPreset = ReverbPreset.STUDIO }
    val format = AudioProcessor.AudioFormat(44_100, 2, C.ENCODING_PCM_16BIT)
    assertEquals(format, processor.configure(format))
    processor.flush()
    val impulse = ByteBuffer.allocate(4).order(ByteOrder.nativeOrder())
    impulse.putShort(0, Short.MAX_VALUE)
    processor.queueInput(impulse)
    assertTrue(processor.output.hasRemaining())
    processor.queueEndOfStream()
    assertTrue(processor.isEnded)

    processor.flush()
    assertTrue(processor.isActive)
    assertFalse(processor.isEnded)
    val silence = ByteBuffer.allocate(4_096 * 4).order(ByteOrder.nativeOrder())
    processor.queueInput(silence)
    assertEquals(ByteBuffer.allocate(silence.capacity()), processor.output)

    processor.reset()
    assertFalse(processor.isActive)
    assertFalse(processor.output.hasRemaining())
  }
}
