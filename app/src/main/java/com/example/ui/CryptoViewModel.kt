package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.crypto.Bip39AndHdWallet
import com.example.crypto.Bip39WordCount
import com.example.crypto.CharByteInfo
import com.example.crypto.CryptoDerivationEngine
import com.example.crypto.DerivationMode
import com.example.crypto.DerivedKeysResult
import com.example.crypto.EntropyAssessment
import com.example.crypto.KdfMode
import com.example.crypto.NormalizationMode
import com.example.crypto.PersianTextNormalizer
import com.example.network.BalanceLookupState
import com.example.network.BlockchainBalanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
  CONVERTER,
  INSPECTOR,
  GUIDE,
}

data class CryptoUiState(
  val inputText: String = "",
  val saltText: String = "",
  val maskInput: Boolean = false,
  val useHexPrefix: Boolean = true,
  val normalizationMode: NormalizationMode = NormalizationMode.PERSIAN_UNIFIED,
  val kdfMode: KdfMode = KdfMode.DIRECT_HASH,
  val derivationMode: DerivationMode = DerivationMode.BIP39_HD,
  val bip39WordCount: Bip39WordCount = Bip39WordCount.WORDS_12,
  val pbkdf2Iterations: Int = 10_000,
  val isComputing: Boolean = false,
  val entropy: EntropyAssessment = PersianTextNormalizer.estimateEntropy("", ""),
  val derivedKeys: DerivedKeysResult? = null,
  val charBreakdown: List<CharByteInfo> = emptyList(),
  val btcSegwitBalance: BalanceLookupState = BalanceLookupState.Idle,
  val btcLegacyBalance: BalanceLookupState = BalanceLookupState.Idle,
  val ethBalance: BalanceLookupState = BalanceLookupState.Idle,
  val selectedTab: AppTab = AppTab.CONVERTER,
)

class CryptoViewModel(
  application: Application,
) : AndroidViewModel(application) {

  private val balanceRepository = BlockchainBalanceRepository()
  private val bip39WordList: List<String> by lazy {
    Bip39AndHdWallet.loadWordList(getApplication())
  }

  private val samplePhrases = listOf(
    "آسمانِ فیروزه‌ایِ نیشابور در پاییز ۱۴۰۵",
    "درختِ تو گر بارِ دانش بگیرد، به زیر آوری چرخِ نیلوفری را",
    "کلیدِ سپیده‌دم: کوهستانِ دماوند + ۱۴۲۹!",
    "عبارتِ امن، ترکیبِ واژگانِ غیرقابل‌حدس و نمکِ اختصاصی است.",
  )
  private var sampleIndex = 0

  private val _uiState = MutableStateFlow(CryptoUiState())
  val uiState: StateFlow<CryptoUiState> = _uiState.asStateFlow()

  private var derivationJob: Job? = null
  private var balanceJob: Job? = null

  fun onTabSelected(tab: AppTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun onInputTextChange(text: String) {
    _uiState.update { it.copy(inputText = text) }
    recompute()
  }

  fun onSaltTextChange(salt: String) {
    _uiState.update { it.copy(saltText = salt) }
    recompute()
  }

  fun toggleMaskInput() {
    _uiState.update { it.copy(maskInput = !it.maskInput) }
  }

  fun toggleHexPrefix() {
    _uiState.update { it.copy(useHexPrefix = !it.useHexPrefix) }
  }

  fun onNormalizationModeChange(mode: NormalizationMode) {
    _uiState.update { it.copy(normalizationMode = mode) }
    recompute()
  }

  fun onKdfModeChange(mode: KdfMode) {
    _uiState.update { it.copy(kdfMode = mode) }
    recompute()
  }

  fun onDerivationModeChange(mode: DerivationMode) {
    _uiState.update { it.copy(derivationMode = mode) }
    recompute()
  }

  fun onBip39WordCountChange(wordCount: Bip39WordCount) {
    _uiState.update { it.copy(bip39WordCount = wordCount) }
    recompute()
  }

  fun onIterationsChange(iterations: Int) {
    _uiState.update { it.copy(pbkdf2Iterations = iterations) }
    recompute()
  }

  fun insertSamplePhrase() {
    val phrase = samplePhrases[sampleIndex % samplePhrases.size]
    sampleIndex++
    _uiState.update { it.copy(inputText = phrase) }
    recompute()
  }

  fun clearAll() {
    derivationJob?.cancel()
    balanceJob?.cancel()
    _uiState.update {
      it.copy(
        inputText = "",
        saltText = "",
        isComputing = false,
        entropy = PersianTextNormalizer.estimateEntropy("", ""),
        derivedKeys = null,
        charBreakdown = emptyList(),
        btcSegwitBalance = BalanceLookupState.Idle,
        btcLegacyBalance = BalanceLookupState.Idle,
        ethBalance = BalanceLookupState.Idle,
      )
    }
  }

  fun checkBtcSegwitBalance() {
    val addr = _uiState.value.derivedKeys?.btcSegwitAddress ?: return
    _uiState.update { it.copy(btcSegwitBalance = BalanceLookupState.Loading) }
    viewModelScope.launch {
      val result = balanceRepository.fetchBitcoinBalance(addr)
      if (_uiState.value.derivedKeys?.btcSegwitAddress == addr) {
        _uiState.update { it.copy(btcSegwitBalance = result) }
      }
    }
  }

  fun checkBtcLegacyBalance() {
    val addr = _uiState.value.derivedKeys?.btcLegacyAddress ?: return
    _uiState.update { it.copy(btcLegacyBalance = BalanceLookupState.Loading) }
    viewModelScope.launch {
      val result = balanceRepository.fetchBitcoinBalance(addr)
      if (_uiState.value.derivedKeys?.btcLegacyAddress == addr) {
        _uiState.update { it.copy(btcLegacyBalance = result) }
      }
    }
  }

  fun checkEthereumBalance() {
    val addr = _uiState.value.derivedKeys?.ethAddress ?: return
    _uiState.update { it.copy(ethBalance = BalanceLookupState.Loading) }
    viewModelScope.launch {
      val result = balanceRepository.fetchEthereumBalance(addr)
      if (_uiState.value.derivedKeys?.ethAddress == addr) {
        _uiState.update { it.copy(ethBalance = result) }
      }
    }
  }

  fun checkAllBalances() {
    val keys = _uiState.value.derivedKeys ?: return
    balanceJob?.cancel()
    _uiState.update {
      it.copy(
        btcSegwitBalance = BalanceLookupState.Loading,
        btcLegacyBalance = BalanceLookupState.Loading,
        ethBalance = BalanceLookupState.Loading,
      )
    }
    balanceJob = viewModelScope.launch {
      val segwitDeferred = async { balanceRepository.fetchBitcoinBalance(keys.btcSegwitAddress) }
      val legacyDeferred = async { balanceRepository.fetchBitcoinBalance(keys.btcLegacyAddress) }
      val ethDeferred = async { balanceRepository.fetchEthereumBalance(keys.ethAddress) }

      val segwitRes = segwitDeferred.await()
      val legacyRes = legacyDeferred.await()
      val ethRes = ethDeferred.await()

      if (_uiState.value.derivedKeys?.btcSegwitAddress == keys.btcSegwitAddress) {
        _uiState.update {
          it.copy(
            btcSegwitBalance = segwitRes,
            btcLegacyBalance = legacyRes,
            ethBalance = ethRes,
          )
        }
      }
    }
  }

  private fun recompute() {
    val snapshot = _uiState.value
    derivationJob?.cancel()
    balanceJob?.cancel()

    if (snapshot.inputText.isEmpty()) {
      _uiState.update {
        it.copy(
          isComputing = false,
          entropy = PersianTextNormalizer.estimateEntropy("", snapshot.saltText),
          derivedKeys = null,
          charBreakdown = emptyList(),
          btcSegwitBalance = BalanceLookupState.Idle,
          btcLegacyBalance = BalanceLookupState.Idle,
          ethBalance = BalanceLookupState.Idle,
        )
      }
      return
    }

    _uiState.update {
      it.copy(
        isComputing = true,
        btcSegwitBalance = BalanceLookupState.Idle,
        btcLegacyBalance = BalanceLookupState.Idle,
        ethBalance = BalanceLookupState.Idle,
      )
    }

    derivationJob = viewModelScope.launch {
      val (entropy, derived, breakdown) = withContext(Dispatchers.Default) {
        val norm = PersianTextNormalizer.normalize(snapshot.inputText, snapshot.normalizationMode)
        val ent = PersianTextNormalizer.estimateEntropy(norm, snapshot.saltText)
        val res = CryptoDerivationEngine.deriveAll(
          rawText = snapshot.inputText,
          salt = snapshot.saltText,
          normalizationMode = snapshot.normalizationMode,
          kdfMode = snapshot.kdfMode,
          derivationMode = snapshot.derivationMode,
          wordCount = snapshot.bip39WordCount,
          bip39WordList = bip39WordList,
          pbkdf2Iterations = snapshot.pbkdf2Iterations,
        )
        val chars = PersianTextNormalizer.inspectCharacters(norm)
        Triple(ent, res, chars)
      }

      _uiState.update {
        it.copy(
          isComputing = false,
          entropy = entropy,
          derivedKeys = derived,
          charBreakdown = breakdown,
        )
      }
    }
  }
}
