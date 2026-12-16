package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.CryptoViewModel
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.InspectorScreen
import com.example.ui.theme.HashNegarTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      HashNegarTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          HashNegarApp()
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HashNegarApp(
  viewModel: CryptoViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var copiedKeyId by remember { mutableStateOf<String?>(null) }

  BackHandler(enabled = uiState.selectedTab != AppTab.CONVERTER) {
    viewModel.onTabSelected(AppTab.CONVERTER)
  }

  val copiedMsg = stringResource(R.string.copied_snackbar)
  val onCopyKey: (String, String) -> Unit = { id, value ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("derived_key", value))
    copiedKeyId = id
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(copiedMsg)
    }
    scope.launch {
      delay(1800)
      if (copiedKeyId == id) copiedKeyId = null
    }
  }

  val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
  val secondaryGlow = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
  val bgColor = MaterialTheme.colorScheme.background

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .drawBehind {
        drawRect(bgColor)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(primaryGlow, Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.08f),
            radius = size.maxDimension * 0.45f,
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(secondaryGlow, Color.Transparent),
            center = Offset(size.width * 0.15f, size.height * 0.85f),
            radius = size.maxDimension * 0.42f,
          ),
        )
      },
  ) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        CenterAlignedTopAppBar(
          colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent,
          ),
          title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          actions = {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = CircleShape,
              modifier = Modifier.padding(end = 12.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.OfflineBolt,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = stringResource(R.string.offline_badge),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          },
        )
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
          ) {
            NavigationBarItem(
              selected = uiState.selectedTab == AppTab.CONVERTER,
              onClick = { viewModel.onTabSelected(AppTab.CONVERTER) },
              icon = {
                Icon(
                  imageVector = if (uiState.selectedTab == AppTab.CONVERTER) Icons.Filled.Key else Icons.Outlined.Key,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_converter)) },
              modifier = Modifier.testTag("nav_converter"),
            )
            NavigationBarItem(
              selected = uiState.selectedTab == AppTab.INSPECTOR,
              onClick = { viewModel.onTabSelected(AppTab.INSPECTOR) },
              icon = {
                Icon(
                  imageVector = if (uiState.selectedTab == AppTab.INSPECTOR) Icons.Filled.DataObject else Icons.Outlined.DataObject,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_inspector)) },
              modifier = Modifier.testTag("nav_inspector"),
            )
            NavigationBarItem(
              selected = uiState.selectedTab == AppTab.GUIDE,
              onClick = { viewModel.onTabSelected(AppTab.GUIDE) },
              icon = {
                Icon(
                  imageVector = if (uiState.selectedTab == AppTab.GUIDE) Icons.Filled.Shield else Icons.Outlined.Shield,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_guide)) },
              modifier = Modifier.testTag("nav_guide"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxHeight(),
          ) {
            NavigationRailItem(
              selected = uiState.selectedTab == AppTab.CONVERTER,
              onClick = { viewModel.onTabSelected(AppTab.CONVERTER) },
              icon = {
                Icon(
                  imageVector = if (uiState.selectedTab == AppTab.CONVERTER) Icons.Filled.Key else Icons.Outlined.Key,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_converter)) },
              modifier = Modifier.testTag("rail_converter"),
            )
            NavigationRailItem(
              selected = uiState.selectedTab == AppTab.INSPECTOR,
              onClick = { viewModel.onTabSelected(AppTab.INSPECTOR) },
              icon = {
                Icon(
                  imageVector = if (uiState.selectedTab == AppTab.INSPECTOR) Icons.Filled.DataObject else Icons.Outlined.DataObject,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_inspector)) },
              modifier = Modifier.testTag("rail_inspector"),
            )
            NavigationRailItem(
              selected = uiState.selectedTab == AppTab.GUIDE,
              onClick = { viewModel.onTabSelected(AppTab.GUIDE) },
              icon = {
                Icon(
                  imageVector = if (uiState.selectedTab == AppTab.GUIDE) Icons.Filled.Shield else Icons.Outlined.Shield,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_guide)) },
              modifier = Modifier.testTag("rail_guide"),
            )
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          when (uiState.selectedTab) {
            AppTab.CONVERTER -> ConverterScreen(
              uiState = uiState,
              copiedKeyId = copiedKeyId,
              onInputTextChange = viewModel::onInputTextChange,
              onSaltTextChange = viewModel::onSaltTextChange,
              onToggleMaskInput = viewModel::toggleMaskInput,
              onToggleHexPrefix = viewModel::toggleHexPrefix,
              onNormalizationModeChange = viewModel::onNormalizationModeChange,
              onKdfModeChange = viewModel::onKdfModeChange,
              onDerivationModeChange = viewModel::onDerivationModeChange,
              onBip39WordCountChange = viewModel::onBip39WordCountChange,
              onIterationsChange = viewModel::onIterationsChange,
              onInsertSample = viewModel::insertSamplePhrase,
              onClearAll = viewModel::clearAll,
              onCopyKey = onCopyKey,
              onCheckAllBalances = viewModel::checkAllBalances,
              onCheckBtcSegwitBalance = viewModel::checkBtcSegwitBalance,
              onCheckBtcLegacyBalance = viewModel::checkBtcLegacyBalance,
              onCheckEthBalance = viewModel::checkEthereumBalance,
            )
            AppTab.INSPECTOR -> InspectorScreen(uiState = uiState)
            AppTab.GUIDE -> GuideScreen()
          }
        }
      }
    }
  }
}
