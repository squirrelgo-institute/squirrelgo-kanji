package com.squirelworks.lsd.kanji

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.runComposeUiTest
import com.squirelworks.lsd.core.speech.SpeechOutcome
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class SwipeNavStepTest {
    @Test
    fun swipeLeftIsPreviousAndSwipeRightIsNext() {
        assertEquals(-1, swipeNavStep(-200f, 100f))
        assertEquals(1, swipeNavStep(200f, 100f))
        assertEquals(0, swipeNavStep(40f, 100f))
        assertEquals(0, swipeNavStep(-40f, 100f))
    }
}

class SwipeNavUiTest {
    private fun bundle(): KanjiBundle {
        val dir = File("../../build/generated-kanji")
        fun read(name: String) = File(dir, name).readText()
        return loadKanjiBundle(read("kanji.json"), read("catalog.json"), read("lessons.json"), read("words.json"), read("strokes.json"), read("suite.json"))
    }

    private fun texts(root: androidx.compose.ui.semantics.SemanticsNode): List<String> =
        root.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }.orEmpty().map { it.text } +
            root.children.flatMap { texts(it) }

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.openApp() {
        setContent { KanjiApp(bundle = bundle(), dark = false, progressStore = null, initialQuery = null, speak = { _, _, _ -> SpeechOutcome.Pending }) }
        waitForIdle()
    }

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.openPacket() {
        openApp()
        onAllNodesWithText("Lessons")[0].performClick()
        waitForIdle()
        onNodeWithText("JLPT 5 · Numbers (13)").performScrollTo().performClick()
        waitForIdle()
    }

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.swipeRight() {
        onRoot().performTouchInput { swipe(Offset(width * 0.35f, height * 0.7f), Offset(width * 0.9f, height * 0.7f), 300) }
        waitForIdle()
    }

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.swipeLeft() {
        onRoot().performTouchInput { swipe(Offset(width * 0.9f, height * 0.7f), Offset(width * 0.35f, height * 0.7f), 300) }
        waitForIdle()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun reviewCardsSwipeLeftToPreviousAndRightToNext() = runComposeUiTest {
        openPacket()
        onNodeWithText("Review", substring = false).performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("1 of 13").assertIsDisplayed()

        swipeRight()
        onNodeWithText("2 of 13").assertIsDisplayed()
        swipeRight()
        onNodeWithText("3 of 13").assertIsDisplayed()

        swipeLeft()
        onNodeWithText("2 of 13").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun swipeLeftGoesBackToThePreviousScreen() = runComposeUiTest {
        openPacket()
        onNodeWithText("13 characters in this packet.").assertIsDisplayed()

        // Swipe right on a page with no "next" does nothing.
        swipeRight()
        onNodeWithText("13 characters in this packet.").assertIsDisplayed()

        // Swipe left goes back to the lessons list.
        swipeLeft()
        onNodeWithText("JLPT 5 · Numbers (13)").assertExists()
    }
}
