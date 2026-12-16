package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(R.string.guide_header),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )

      GuideCard(
        icon = Icons.Outlined.AccountTree,
        tint = MaterialTheme.colorScheme.primary,
        title = "تفاوت حالت استاندارد BIP39/BIP44 با مستقیم",
        body = "در حالت استاندارد BIP39/BIP44 ابتدا از آنتروپی متن فارسی یک عبارت بازیابی ۱۲ یا ۲۴ کلمه‌ای انگلیسی ساخته می‌شود و سپس کلیدهای بیت‌کوین (m/44'/0'/0'/0/0) و اتریوم (m/44'/60'/0'/0/0) از روی آن مشتق می‌شوند تا کاملاً با کیف‌پول‌هایی مثل MetaMask و Trust Wallet سازگار باشند. در حالت مستقیم (Brainwallet) کلید خصوصی مستقیماً از هش SHA-256 و Keccak-256 ساخته می‌شود.",
      )

      GuideCard(
        icon = Icons.Outlined.Spellcheck,
        tint = MaterialTheme.colorScheme.secondary,
        title = "چرا یکسان‌سازی حروف فارسی حیاتی است؟",
        body = "در کیبوردهای مختلف، حروفی مانند «ی/ي»، «ک/ك» و نیم‌فاصله (ZWNJ) کدهای یونیکد متفاوتی دارند. اگر یک حرف به شکل عربی و دیگری فارسی باشد، عبارت بازیابی و آدرس کیف‌پول کاملاً تغییر می‌کند. با گزینه «یکسان‌سازی فارسی» خروجی همیشه پایدار می‌ماند.",
      )

      GuideCard(
        icon = Icons.Outlined.Psychology,
        tint = MaterialTheme.colorScheme.error,
        title = "هشدار امنیتی درباره عبارات ساده (Brainwallet)",
        body = "جملات کوتاه، ضرب‌المثل‌ها یا اشعار معروف حافظ و سعدی توسط ربات‌ها به‌صورت خودکار اسکن می‌شوند و موجودی آن‌ها بلافاصله برداشت می‌شود. هرگز برای نگهداری دارایی واقعی از عبارات قابل‌حدس استفاده نکنید و حتماً از جملات بلند و منحصربه‌فرد به همراه نمک (Salt) و PBKDF2 استفاده کنید.",
      )

      GuideCard(
        icon = Icons.Outlined.Lock,
        tint = MaterialTheme.colorScheme.tertiary,
        title = "محاسبه آدرس‌های عمومی بیت‌کوین و اتریوم",
        body = "در هر دو شبکه از منحنی بیضوی secp256k1 استفاده می‌شود. آدرس بیت‌کوین از HASH160 کلید عمومی فشرده (در قالب Legacy با پیشوند 1 و SegWit Bech32 با پیشوند bc1q) و آدرس اتریوم از ۲۰ بایت پایانی Keccak-256 کلید عمومی غیرفشرده با استاندارد EIP-55 محاسبه می‌شود.",
      )

      GuideCard(
        icon = Icons.Outlined.Public,
        tint = MaterialTheme.colorScheme.secondary,
        title = "بررسی موجودی آنی و حریم خصوصی",
        body = "ساخت کلیدهای خصوصی و عبارت BIP39 به‌صورت ۱۰۰٪ آفلاین روی دستگاه انجام می‌شود. تنها زمانی که دکمه استعلام موجودی را بزنید، صرفاً آدرس عمومی (بدون ارسال کلید خصوصی یا متن فارسی) به گره‌های عمومی بلاک‌چین ارسال می‌شود.",
      )

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun GuideCard(
  icon: ImageVector,
  tint: Color,
  title: String,
  body: String,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tint,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
