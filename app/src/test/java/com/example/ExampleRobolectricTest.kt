package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.crypto.Bip39AndHdWallet
import com.example.ui.theme.HashNegarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `app name and bip39 wordlist load from resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("هش‌نگار", appName)

    val wordList = Bip39AndHdWallet.loadWordList(context)
    assertEquals(2048, wordList.size)
    assertEquals("abandon", wordList.first())
    assertEquals("zoo", wordList.last())

    val zeroEntropyMnemonic = Bip39AndHdWallet.entropyToMnemonic(ByteArray(16), wordList)
    assertEquals(12, zeroEntropyMnemonic.size)
    assertEquals("abandon", zeroEntropyMnemonic[0])
    assertEquals("about", zeroEntropyMnemonic[11])
  }

  @Test
  fun `entering persian sentence derives bip39 seed, bitcoin, and ethereum keys and addresses`() {
    composeTestRule.setContent {
      HashNegarTheme {
        HashNegarApp()
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("empty_outputs_card").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("persian_phrase_input").performTextInput("آسمانِ فیروزه‌ای")
    composeTestRule.waitUntil(timeoutMillis = 8_000) {
      composeTestRule.onAllNodes(hasTestTag("bip39_card"))
        .fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("bip39_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("btc_segwit_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("btc_wif_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("eth_address_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("eth_hex_card").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_inspector").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("inspector_list").assertIsDisplayed()
  }
}
