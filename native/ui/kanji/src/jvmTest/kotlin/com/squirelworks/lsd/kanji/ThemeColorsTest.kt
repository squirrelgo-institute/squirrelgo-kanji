package com.squirelworks.lsd.kanji

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import com.squirelworks.lsd.core.speech.SpeechOutcome
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class ThemeColorsTest {
    private fun bundle(): KanjiBundle {
        val dir = File("../../build/generated-kanji")
        fun read(name: String) = File(dir, name).readText()
        return loadKanjiBundle(read("kanji.json"), read("catalog.json"), read("lessons.json"), read("words.json"), read("strokes.json"), read("suite.json"))
    }

    private fun luminance(argb: Int): Double {
        val r = (argb shr 16) and 0xff
        val g = (argb shr 8) and 0xff
        val b = argb and 0xff
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    @OptIn(ExperimentalTestApi::class)
    private fun render(dark: Boolean): IntArray {
        val b = bundle()
        lateinit var pixels: IntArray
        runComposeUiTest {
            setContent {
                KanjiApp(bundle = b, dark = dark, progressStore = null, initialQuery = null, speak = { _, _, _ -> SpeechOutcome.Pending })
            }
            waitForIdle()
            val img = onRoot().captureToImage()
        pixels = IntArray(img.width * img.height)
            img.readPixels(pixels)
        }
        return pixels
    }

    private fun dominant(pixels: IntArray): Int =
        pixels.toList().groupingBy { it }.eachCount().maxByOrNull { it.value }!!.key

    @Test
    fun lightModeHasALightBackgroundWithDarkText() {
        val pixels = render(dark = false)
        val bg = dominant(pixels)
        assertTrue(bg == lightColorScheme().background.toArgb(), "light background expected, was %08x".format(bg))
        val text = pixels.filter { it != bg && (it ushr 24) > 0x80 }
        assertTrue(text.isNotEmpty(), "expected text pixels")
        assertTrue(text.all { luminance(it) < luminance(bg) }, "light mode text must be darker than the background")
    }

    @Test
    fun darkModeHasADarkBackgroundWithLightText() {
        val pixels = render(dark = true)
        val bg = dominant(pixels)
        assertTrue(bg == darkColorScheme().background.toArgb(), "dark background expected, was %08x".format(bg))
        val text = pixels.filter { it != bg && (it ushr 24) > 0x80 }
        assertTrue(text.isNotEmpty(), "expected text pixels")
        // Cards and the sidebar are darker than the page background, so compare with black:
        // before the fix, text with no colour of its own was drawn in the default black.
        val black = text.count { luminance(it) < 5 }
        assertTrue(black == 0, "dark mode must not draw black text, found $black black pixels")
        assertTrue(text.count { luminance(it) > 150 } > 100, "dark mode must draw light text")
    }
}
