package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import com.example.R

@Composable
internal fun ByokProviderBrandIcon(
  provider: ByokProvider,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  val iconRes =
    when (provider) {
      ByokProvider.GOOGLE -> R.drawable.ic_provider_google
      ByokProvider.OPENAI -> R.drawable.ic_provider_openai
      ByokProvider.ANTHROPIC -> R.drawable.ic_provider_anthropic
      ByokProvider.DEEPSEEK -> R.drawable.ic_provider_deepseek
      ByokProvider.QWEN -> R.drawable.ic_provider_qwen
      ByokProvider.GROQ -> R.drawable.ic_provider_groq
      ByokProvider.OLLAMA -> R.drawable.ic_provider_ollama
      ByokProvider.OPEN_ROUTER -> R.drawable.ic_provider_openrouter
      ByokProvider.OPENCODE_GO -> R.drawable.ic_provider_opencode
    }
  Icon(
    painter = painterResource(id = iconRes),
    contentDescription = null,
    tint = tint,
    modifier = modifier,
  )
}

@Composable
internal fun ByokLinkIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val strokeWidth = size.minDimension * 0.13f
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val capsuleW = size.width * 0.42f
    val capsuleH = size.height * 0.34f
    val topY = (size.height - capsuleH) / 2f
    val corner = CornerRadius(capsuleH / 2f, capsuleH / 2f)

    drawRoundRect(
      color = tint,
      topLeft = Offset(size.width * 0.06f, topY),
      size = Size(capsuleW, capsuleH),
      cornerRadius = corner,
      style = stroke,
    )
    drawRoundRect(
      color = tint,
      topLeft = Offset(size.width * 0.52f, topY),
      size = Size(capsuleW, capsuleH),
      cornerRadius = corner,
      style = stroke,
    )
    drawLine(
      color = tint,
      start = Offset(size.width * 0.34f, size.height / 2f),
      end = Offset(size.width * 0.66f, size.height / 2f),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )
  }
}
