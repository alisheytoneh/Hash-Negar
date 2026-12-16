package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.crypto.Bip39WordCount
import com.example.crypto.DerivationMode
import com.example.crypto.KdfMode
import com.example.crypto.NormalizationMode
import com.example.network.BalanceLookupState
import com.example.ui.CryptoUiState
import com.example.ui.components.AddressWithBalanceCard
import com.example.ui.components.Bip39MnemonicCard
import com.example.ui.components.DerivedKeyCard
import com.example.ui.components.EntropyMeterCard
import com.example.ui.components.KeySealIdenticon
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ConverterScreen(
  uiState: CryptoUiState,
  copiedKeyId: String?,
  onInputTextChange: (String) -> Unit,
  onSaltTextChange: (String) -> Unit,
  onToggleMaskInput: () -> Unit,
  onToggleHexPrefix: () -> Unit,
  onNormalizationModeChange: (NormalizationMode) -> Unit,
  onKdfModeChange: (KdfMode) -> Unit,
  onDerivationModeChange: (DerivationMode) -> Unit,
  onBip39WordCountChange: (Bip39WordCount) -> Unit,
  onIterationsChange: (Int) -> Unit,
  onInsertSample: () -> Unit,
  onClearAll: () -> Unit,
  onCopyKey: (id: String, value: String) -> Unit,
  onCheckAllBalances: () -> Unit,
  onCheckBtcSegwitBalance: () -> Unit,
  onCheckBtcLegacyBalance: () -> Unit,
  onCheckEthBalance: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 840.dp

    if (isWideScreen) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Column(
          modifier = Modifier
            .weight(0.95f)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          InputAndSettingsColumn(
            uiState = uiState,
            onInputTextChange = onInputTextChange,
            onSaltTextChange = onSaltTextChange,
            onToggleMaskInput = onToggleMaskInput,
            onToggleHexPrefix = onToggleHexPrefix,
            onNormalizationModeChange = onNormalizationModeChange,
            onKdfModeChange = onKdfModeChange,
            onDerivationModeChange = onDerivationModeChange,
            onBip39WordCountChange = onBip39WordCountChange,
            onIterationsChange = onIterationsChange,
            onInsertSample = onInsertSample,
            onClearAll = onClearAll,
          )
        }
        Column(
          modifier = Modifier
            .weight(1.05f)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          OutputsColumn(
            uiState = uiState,
            copiedKeyId = copiedKeyId,
            onCopyKey = onCopyKey,
            onCheckAllBalances = onCheckAllBalances,
            onCheckBtcSegwitBalance = onCheckBtcSegwitBalance,
            onCheckBtcLegacyBalance = onCheckBtcLegacyBalance,
            onCheckEthBalance = onCheckEthBalance,
          )
        }
      }
    } else {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          InputAndSettingsColumn(
            uiState = uiState,
            onInputTextChange = onInputTextChange,
            onSaltTextChange = onSaltTextChange,
            onToggleMaskInput = onToggleMaskInput,
            onToggleHexPrefix = onToggleHexPrefix,
            onNormalizationModeChange = onNormalizationModeChange,
            onKdfModeChange = onKdfModeChange,
            onDerivationModeChange = onDerivationModeChange,
            onBip39WordCountChange = onBip39WordCountChange,
            onIterationsChange = onIterationsChange,
            onInsertSample = onInsertSample,
            onClearAll = onClearAll,
          )
          OutputsColumn(
            uiState = uiState,
            copiedKeyId = copiedKeyId,
            onCopyKey = onCopyKey,
            onCheckAllBalances = onCheckAllBalances,
            onCheckBtcSegwitBalance = onCheckBtcSegwitBalance,
            onCheckBtcLegacyBalance = onCheckBtcLegacyBalance,
            onCheckEthBalance = onCheckEthBalance,
          )
          Spacer(Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun InputAndSettingsColumn(
  uiState: CryptoUiState,
  onInputTextChange: (String) -> Unit,
  onSaltTextChange: (String) -> Unit,
  onToggleMaskInput: () -> Unit,
  onToggleHexPrefix: () -> Unit,
  onNormalizationModeChange: (NormalizationMode) -> Unit,
  onKdfModeChange: (KdfMode) -> Unit,
  onDerivationModeChange: (DerivationMode) -> Unit,
  onBip39WordCountChange: (Bip39WordCount) -> Unit,
  onIterationsChange: (Int) -> Unit,
  onInsertSample: () -> Unit,
  onClearAll: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.input_section_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AssistChip(
            onClick = onInsertSample,
            label = { Text(stringResource(R.string.sample_phrase_btn)) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag("sample_phrase_button"),
          )

          IconButton(
            onClick = onToggleMaskInput,
            modifier = Modifier.testTag("toggle_visibility_button"),
          ) {
            Icon(
              imageVector = if (uiState.maskInput) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
              contentDescription = stringResource(R.string.toggle_visibility),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (uiState.inputText.isNotEmpty()) {
            IconButton(
              onClick = onClearAll,
              modifier = Modifier.testTag("clear_input_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Clear,
                contentDescription = stringResource(R.string.clear_input),
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = uiState.inputText,
        onValueChange = onInputTextChange,
        placeholder = { Text(stringResource(R.string.input_placeholder)) },
        minLines = 3,
        maxLines = 6,
        visualTransformation = if (uiState.maskInput) PasswordVisualTransformation() else VisualTransformation.None,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("persian_phrase_input"),
      )

      OutlinedTextField(
        value = uiState.saltText,
        onValueChange = onSaltTextChange,
        label = { Text(stringResource(R.string.salt_label)) },
        placeholder = { Text(stringResource(R.string.salt_placeholder)) },
        singleLine = true,
        leadingIcon = {
          Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
        },
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("salt_input"),
      )

      Text(
        text = stringResource(R.string.derivation_mode_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = uiState.derivationMode == DerivationMode.BIP39_HD,
          onClick = { onDerivationModeChange(DerivationMode.BIP39_HD) },
          label = { Text(stringResource(R.string.mode_bip39_hd)) },
          modifier = Modifier.testTag("mode_bip39_chip"),
        )
        FilterChip(
          selected = uiState.derivationMode == DerivationMode.BRAINWALLET_DIRECT,
          onClick = { onDerivationModeChange(DerivationMode.BRAINWALLET_DIRECT) },
          label = { Text(stringResource(R.string.mode_direct)) },
          modifier = Modifier.testTag("mode_direct_chip"),
        )
        FilterChip(
          selected = uiState.bip39WordCount == Bip39WordCount.WORDS_12,
          onClick = { onBip39WordCountChange(Bip39WordCount.WORDS_12) },
          label = { Text(stringResource(R.string.bip39_words_12)) },
          modifier = Modifier.testTag("words_12_chip"),
        )
        FilterChip(
          selected = uiState.bip39WordCount == Bip39WordCount.WORDS_24,
          onClick = { onBip39WordCountChange(Bip39WordCount.WORDS_24) },
          label = { Text(stringResource(R.string.bip39_words_24)) },
          modifier = Modifier.testTag("words_24_chip"),
        )
      }

      Text(
        text = stringResource(R.string.normalization_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = uiState.normalizationMode == NormalizationMode.PERSIAN_UNIFIED,
          onClick = { onNormalizationModeChange(NormalizationMode.PERSIAN_UNIFIED) },
          label = { Text(stringResource(R.string.norm_persian_clean)) },
          modifier = Modifier.testTag("norm_persian_chip"),
        )
        FilterChip(
          selected = uiState.normalizationMode == NormalizationMode.NFC,
          onClick = { onNormalizationModeChange(NormalizationMode.NFC) },
          label = { Text(stringResource(R.string.norm_nfc)) },
          modifier = Modifier.testTag("norm_nfc_chip"),
        )
        FilterChip(
          selected = uiState.normalizationMode == NormalizationMode.RAW_UTF8,
          onClick = { onNormalizationModeChange(NormalizationMode.RAW_UTF8) },
          label = { Text(stringResource(R.string.norm_raw)) },
          modifier = Modifier.testTag("norm_raw_chip"),
        )
      }

      Text(
        text = stringResource(R.string.kdf_section_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = uiState.kdfMode == KdfMode.DIRECT_HASH,
          onClick = { onKdfModeChange(KdfMode.DIRECT_HASH) },
          label = { Text(stringResource(R.string.kdf_direct)) },
          modifier = Modifier.testTag("kdf_direct_chip"),
        )
        FilterChip(
          selected = uiState.kdfMode == KdfMode.PBKDF2_SHA256,
          onClick = { onKdfModeChange(KdfMode.PBKDF2_SHA256) },
          label = { Text(stringResource(R.string.kdf_pbkdf2)) },
          modifier = Modifier.testTag("kdf_pbkdf2_chip"),
        )
      }

      AnimatedVisibility(visible = uiState.kdfMode == KdfMode.PBKDF2_SHA256) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf(5_000, 10_000, 25_000).forEach { iter ->
            FilterChip(
              selected = uiState.pbkdf2Iterations == iter,
              onClick = { onIterationsChange(iter) },
              label = { Text(stringResource(R.string.iterations_label, iter)) },
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "نمایش پیشوند هگز 0x در کلید خصوصی",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Switch(
          checked = uiState.useHexPrefix,
          onCheckedChange = { onToggleHexPrefix() },
          modifier = Modifier.testTag("hex_prefix_switch"),
        )
      }
    }
  }

  EntropyMeterCard(entropy = uiState.entropy)
}

@Composable
private fun OutputsColumn(
  uiState: CryptoUiState,
  copiedKeyId: String?,
  onCopyKey: (id: String, value: String) -> Unit,
  onCheckAllBalances: () -> Unit,
  onCheckBtcSegwitBalance: () -> Unit,
  onCheckBtcLegacyBalance: () -> Unit,
  onCheckEthBalance: () -> Unit,
) {
  if (uiState.isComputing) {
    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
  }

  val keys = uiState.derivedKeys
  if (keys == null) {
    EmptyOutputsCard()
    return
  }

  val prefix = if (uiState.useHexPrefix) "0x" else ""
  val isAnyChecking = uiState.btcSegwitBalance is BalanceLookupState.Loading ||
    uiState.btcLegacyBalance is BalanceLookupState.Loading ||
    uiState.ethBalance is BalanceLookupState.Loading

  // Visual Key Seal Fingerprint + Quick Check All Balances
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        KeySealIdenticon(
          hexSeed = keys.sha256Hex,
          modifier = Modifier.size(64.dp),
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Fingerprint,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.fingerprint_label),
              style = MaterialTheme.typography.titleMedium,
            )
          }
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = keys.keyFingerprint,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
          Text(
            text = if (uiState.derivationMode == DerivationMode.BIP39_HD) {
              "مسیر استاندارد BIP44 (BTC: m/44'/0'/0'/0/0 • ETH: m/44'/60'/0'/0/0)"
            } else {
              "اشتقاق مستقیم از متن (BTC: SHA-256 • ETH: Keccak-256)"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Button(
        onClick = onCheckAllBalances,
        enabled = !isAnyChecking,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("check_all_balances_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.AccountBalanceWallet,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (isAnyChecking) {
            stringResource(R.string.checking_balance)
          } else {
            stringResource(R.string.check_all_balances_btn)
          },
        )
      }
    }
  }

  AnimatedVisibility(
    visible = true,
    enter = fadeIn() + slideInVertically { it / 8 },
    exit = fadeOut(),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Bip39MnemonicCard(
        words = keys.bip39Words,
        isCopied = copiedKeyId == "bip39",
        onCopy = { onCopyKey("bip39", keys.bip39Words.joinToString(" ")) },
      )

      SectionHeading("بیت‌کوین (Bitcoin)")

      AddressWithBalanceCard(
        title = "آدرس بیت‌کوین (SegWit)",
        badgeText = "Bech32 • bc1q",
        address = keys.btcSegwitAddress,
        accentColor = MaterialTheme.colorScheme.primary,
        isCopied = copiedKeyId == "btc_segwit",
        balanceState = uiState.btcSegwitBalance,
        onCopy = { onCopyKey("btc_segwit", keys.btcSegwitAddress) },
        onCheckBalance = onCheckBtcSegwitBalance,
        cardTestTag = "btc_segwit_card",
        balanceButtonTestTag = "check_btc_segwit_balance_button",
      )

      AddressWithBalanceCard(
        title = "آدرس بیت‌کوین (Legacy)",
        badgeText = "P2PKH • 1...",
        address = keys.btcLegacyAddress,
        accentColor = MaterialTheme.colorScheme.primary,
        isCopied = copiedKeyId == "btc_legacy",
        balanceState = uiState.btcLegacyBalance,
        onCopy = { onCopyKey("btc_legacy", keys.btcLegacyAddress) },
        onCheckBalance = onCheckBtcLegacyBalance,
        cardTestTag = "btc_legacy_card",
        balanceButtonTestTag = "check_btc_legacy_balance_button",
      )

      DerivedKeyCard(
        title = "کلید خصوصی بیت‌کوین (WIF)",
        description = "فرمت استاندارد کیف‌پول (Compressed WIF)",
        badgeText = "WIF",
        hexValue = keys.btcWif,
        accentColor = MaterialTheme.colorScheme.primary,
        isCopied = copiedKeyId == "btc_wif",
        onCopy = { onCopyKey("btc_wif", keys.btcWif) },
        cardTestTag = "btc_wif_card",
        copyTestTag = "copy_btc_wif_button",
      )

      DerivedKeyCard(
        title = "کلید خصوصی بیت‌کوین (Hex)",
        description = "اسکالر ۲۵۶ بیتی secp256k1",
        badgeText = "BTC Hex",
        hexValue = "$prefix${keys.btcPrivateKeyHex}",
        accentColor = MaterialTheme.colorScheme.primary,
        isCopied = copiedKeyId == "btc_hex",
        onCopy = { onCopyKey("btc_hex", "$prefix${keys.btcPrivateKeyHex}") },
        cardTestTag = "btc_hex_card",
        copyTestTag = "copy_btc_hex_button",
      )

      SectionHeading("اتریوم (Ethereum)")

      AddressWithBalanceCard(
        title = "آدرس عمومی اتریوم",
        badgeText = "EIP-55",
        address = keys.ethAddress,
        accentColor = MaterialTheme.colorScheme.secondary,
        isCopied = copiedKeyId == "eth_addr",
        balanceState = uiState.ethBalance,
        onCopy = { onCopyKey("eth_addr", keys.ethAddress) },
        onCheckBalance = onCheckEthBalance,
        cardTestTag = "eth_address_card",
        balanceButtonTestTag = "check_eth_balance_button",
      )

      DerivedKeyCard(
        title = "کلید خصوصی اتریوم",
        description = "اسکالر ۲۵۶ بیتی سازگار با MetaMask و کیف‌پول‌های EVM",
        badgeText = "ETH Key",
        hexValue = "$prefix${keys.ethPrivateKeyHex}",
        accentColor = MaterialTheme.colorScheme.secondary,
        isCopied = copiedKeyId == "eth_hex",
        onCopy = { onCopyKey("eth_hex", "$prefix${keys.ethPrivateKeyHex}") },
        cardTestTag = "eth_hex_card",
        copyTestTag = "copy_eth_hex_button",
      )
    }
  }
}

@Composable
private fun SectionHeading(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.onBackground,
    modifier = Modifier.padding(top = 6.dp),
  )
}

@Composable
private fun EmptyOutputsCard() {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("empty_outputs_card"),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.Key,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(32.dp),
          )
        }
      }
      Text(
        text = "آماده تولید کلیدهای بیت‌کوین، اتریوم و BIP39",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "یک جمله یا متن فارسی در کادر بالا بنویسید یا دکمه «جمله نمونه» را بزنید تا عبارت بازیابی استاندارد BIP39، کلیدهای خصوصی بیت‌کوین و اتریوم و آدرس‌های عمومی همراه با استعلام موجودی آنی ساخته شوند.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
