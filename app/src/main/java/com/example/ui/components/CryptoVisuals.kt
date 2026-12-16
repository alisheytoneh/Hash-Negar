package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.crypto.EntropyAssessment
import com.example.crypto.StrengthLevel
import com.example.network.BalanceLookupState
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SkyInfo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KeySealIdenticon(
  hexSeed: String,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHighest

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = size.minDimension * 0.44f

    drawCircle(
      color = surfaceHigh.copy(alpha = 0.7f),
      radius = maxR * 1.05f,
      center = Offset(cx, cy),
    )

    val bytes = hexSeed.chunked(2).mapNotNull { it.toIntOrNull(16) }
    val seedAngle = ((bytes.firstOrNull() ?: 0) % 45) * (PI / 180.0)

    for (squareIdx in 0..1) {
      val baseAngle = seedAngle + squareIdx * (PI / 4.0)
      val path = Path()
      for (corner in 0 until 4) {
        val angle = baseAngle + corner * (PI / 2.0)
        val px = cx + (maxR * 0.92f * cos(angle)).toFloat()
        val py = cy + (maxR * 0.92f * sin(angle)).toFloat()
        if (corner == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      path.close()
      drawPath(
        path = path,
        color = if (squareIdx == 0) primary else secondary,
        style = Stroke(width = size.minDimension * 0.045f),
      )
    }

    val spokes = 8
    for (i in 0 until spokes) {
      val bVal = bytes.getOrElse(i + 1) { i * 31 }
      val ratio = 0.25f + (bVal % 55) / 100f
      val angle = seedAngle + i * (2.0 * PI / spokes)
      val nx = cx + (maxR * ratio * cos(angle)).toFloat()
      val ny = cy + (maxR * ratio * sin(angle)).toFloat()
      val nodeColor = if (bVal % 2 == 0) primary else secondary

      drawLine(
        color = nodeColor.copy(alpha = 0.55f),
        start = Offset(cx, cy),
        end = Offset(nx, ny),
        strokeWidth = size.minDimension * 0.022f,
        cap = StrokeCap.Round,
      )
      drawCircle(
        color = nodeColor,
        radius = size.minDimension * 0.042f,
        center = Offset(nx, ny),
      )
    }

    drawCircle(
      color = primary,
      radius = size.minDimension * 0.06f,
      center = Offset(cx, cy),
    )
  }
}

@Composable
fun EntropyMeterCard(
  entropy: EntropyAssessment,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = entropy.progress,
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "entropy_progress",
  )

  val levelColor by animateColorAsState(
    targetValue = when (entropy.level) {
      StrengthLevel.EMPTY -> MaterialTheme.colorScheme.outline
      StrengthLevel.WEAK -> RoseAlert
      StrengthLevel.MODERATE -> MaterialTheme.colorScheme.primary
      StrengthLevel.STRONG -> SkyInfo
      StrengthLevel.VERY_STRONG -> EmeraldSafe
    },
    label = "entropy_color",
  )

  val levelMessage = when (entropy.level) {
    StrengthLevel.EMPTY -> stringResource(R.string.entropy_empty)
    StrengthLevel.WEAK -> stringResource(R.string.entropy_weak)
    StrengthLevel.MODERATE -> stringResource(R.string.entropy_moderate)
    StrengthLevel.STRONG -> stringResource(R.string.entropy_strong)
    StrengthLevel.VERY_STRONG -> stringResource(R.string.entropy_very_strong)
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = levelColor,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.entropy_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        if (entropy.level != StrengthLevel.EMPTY) {
          Surface(
            color = levelColor.copy(alpha = 0.16f),
            shape = CircleShape,
          ) {
            Text(
              text = stringResource(R.string.entropy_bits_format, entropy.bits),
              style = MaterialTheme.typography.labelMedium,
              color = levelColor,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(CircleShape),
        color = levelColor,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = levelMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        if (entropy.characterCount > 0) {
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(
              R.string.char_count_format,
              entropy.characterCount,
              entropy.byteCount,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Bip39MnemonicCard(
  words: List<String>,
  isCopied: Boolean,
  onCopy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("bip39_card"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
    shape = MaterialTheme.shapes.medium,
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
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "عبارت بازیابی (Seed Phrase)",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
              color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "BIP39 • ${words.size} words",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          Spacer(Modifier.height(2.dp))
          Text(
            text = "عبارت بازیابی استاندارد با کلمات انگلیسی BIP39 بر پایه آنتروپی متن فارسی",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onCopy,
          modifier = Modifier.testTag("copy_bip39_button"),
        ) {
          Icon(
            imageVector = if (isCopied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
            contentDescription = stringResource(R.string.copy_action),
            tint = if (isCopied) EmeraldSafe else MaterialTheme.colorScheme.secondary,
          )
        }
      }

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          words.forEachIndexed { index, word ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "${index + 1}.",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = word,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun DerivedKeyCard(
  title: String,
  description: String,
  badgeText: String,
  hexValue: String,
  accentColor: Color,
  isCopied: Boolean,
  onCopy: () -> Unit,
  cardTestTag: String,
  copyTestTag: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Surface(
              color = accentColor.copy(alpha = 0.15f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          Spacer(Modifier.height(2.dp))
          Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onCopy,
          modifier = Modifier.testTag(copyTestTag),
        ) {
          Icon(
            imageVector = if (isCopied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
            contentDescription = stringResource(R.string.copy_action),
            tint = if (isCopied) EmeraldSafe else accentColor,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerHigh)
          .padding(horizontal = 14.dp, vertical = 12.dp),
      ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          SelectionContainer {
            Text(
              text = hexValue,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 13.sp,
              lineHeight = 20.sp,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AddressWithBalanceCard(
  title: String,
  badgeText: String,
  address: String,
  accentColor: Color,
  isCopied: Boolean,
  balanceState: BalanceLookupState,
  onCopy: () -> Unit,
  onCheckBalance: () -> Unit,
  cardTestTag: String,
  balanceButtonTestTag: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Surface(
            color = accentColor.copy(alpha = 0.15f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }

        IconButton(onClick = onCopy) {
          Icon(
            imageVector = if (isCopied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
            contentDescription = stringResource(R.string.copy_action),
            tint = if (isCopied) EmeraldSafe else accentColor,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerHigh)
          .padding(horizontal = 14.dp, vertical = 11.dp),
      ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          SelectionContainer {
            Text(
              text = address,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 13.sp,
              lineHeight = 20.sp,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(modifier = Modifier.weight(1f)) {
          when (balanceState) {
            BalanceLookupState.Idle -> {
              Text(
                text = "برای مشاهده موجودی و تراکنش‌ها استعلام بگیرید",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            BalanceLookupState.Loading -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                  color = accentColor,
                )
                Text(
                  text = stringResource(R.string.checking_balance),
                  style = MaterialTheme.typography.bodyMedium,
                  color = accentColor,
                )
              }
            }
            is BalanceLookupState.Success -> {
              Column {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(
                    text = balanceState.formattedBalance,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (balanceState.hasPositiveBalance) EmeraldSafe else MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text = "${balanceState.txCount} تراکنش • منبع: ${balanceState.sourceLabel}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            is BalanceLookupState.Error -> {
              Text(
                text = balanceState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = RoseAlert,
              )
            }
          }
        }

        Spacer(Modifier.width(8.dp))

        FilledTonalButton(
          onClick = onCheckBalance,
          enabled = balanceState !is BalanceLookupState.Loading,
          modifier = Modifier.testTag(balanceButtonTestTag),
        ) {
          Icon(
            imageVector = if (balanceState is BalanceLookupState.Success || balanceState is BalanceLookupState.Error) {
              Icons.Outlined.Refresh
            } else {
              Icons.Outlined.AccountBalanceWallet
            },
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (balanceState is BalanceLookupState.Success || balanceState is BalanceLookupState.Error) {
              "بروزرسانی"
            } else {
              "موجودی"
            },
          )
        }
      }
    }
  }
}
