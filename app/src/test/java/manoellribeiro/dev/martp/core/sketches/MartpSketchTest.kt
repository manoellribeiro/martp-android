package manoellribeiro.dev.martp.core.sketches

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import manoellribeiro.dev.martp.core.models.SketchArtType
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import processing.core.PGraphics

class MartpSketchTest {

    private class FakeMartpSketch : MartpSketch(
        horizontalTilesCount = 4,
        verticalTilesCount = 4,
        padding = 20,
        imagePath = "fake-sketch-image.png"
    ) {
        override val type: SketchArtType = SketchArtType.DEFAULT
    }

    private lateinit var graphics: PGraphics
    private lateinit var sketch: MartpSketch

    @BeforeEach
    fun setup() {
        // Initialize mocks
        graphics = mockk()

        // Create the class under test
        sketch = FakeMartpSketch()

        // PApplet.handleDraw() returns early without graphics and a pending redraw
        sketch.g = graphics
        sketch.redraw()
    }

    @Test
    fun `if drawing throws a RuntimeException and the sketch is finished should ignore it`() {
        // Given
        every { graphics["restoringState"]() } returns false
        every { graphics.beginDraw() } throws IllegalStateException("fake finished draw error")
        sketch.finished = true

        // When
        sketch.handleDraw()

        // Then
        verify(exactly = 1) { graphics.beginDraw() }
    }

    @Test
    fun `if drawing throws a RuntimeException and the sketch is not finished should throw it`() {
        // Given
        val fakeException = IllegalStateException("fake running draw error")
        every { graphics["restoringState"]() } returns false
        every { graphics.beginDraw() } throws fakeException
        sketch.finished = false

        // When
        val thrownException = assertThrows<IllegalStateException> { sketch.handleDraw() }

        // Then
        assertSame(fakeException, thrownException)
        verify(exactly = 1) { graphics.beginDraw() }
    }
}
