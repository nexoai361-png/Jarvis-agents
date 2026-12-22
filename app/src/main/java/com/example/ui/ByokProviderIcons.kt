package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun ByokProviderBrandIcon(
  provider: ByokProvider,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    when (provider) {
      ByokProvider.GOOGLE -> drawGoogleG(tint)
      ByokProvider.OPENAI -> drawOpenAiKnot(tint)
      ByokProvider.ANTHROPIC -> drawAnthropicMark(tint)
      ByokProvider.DEEPSEEK -> drawDeepSeekMark(tint)
      ByokProvider.QWEN -> drawQwenMark(tint)
      ByokProvider.GROQ -> drawGroqMark(tint)
      ByokProvider.OLLAMA -> drawOllamaMark(tint)
      ByokProvider.OPEN_ROUTER -> drawOpenRouterMark(tint)
      ByokProvider.OPENCODE_GO -> drawOpenCodeGoMark(tint)
    }
  }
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

private fun DrawScope.drawGoogleG(tint: Color) {
  val strokeW = size.minDimension * 0.21f
  val inset = strokeW * 0.65f
  val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
  drawArc(
    color = tint,
    startAngle = 38f,
    sweepAngle = 282f,
    useCenter = false,
    topLeft = Offset(inset, inset),
    size = arcSize,
    style = Stroke(width = strokeW, cap = StrokeCap.Butt),
  )
  drawLine(
    color = tint,
    start = Offset(size.width * 0.50f, size.height * 0.50f),
    end = Offset(size.width - inset * 0.85f, size.height * 0.50f),
    strokeWidth = strokeW * 0.92f,
    cap = StrokeCap.Butt,
  )
  drawLine(
    color = tint,
    start = Offset(size.width * 0.82f, size.height * 0.48f),
    end = Offset(size.width * 0.78f, size.height * 0.75f),
    strokeWidth = strokeW * 0.82f,
    cap = StrokeCap.Butt,
  )
}

private fun DrawScope.drawOpenAiKnot(tint: Color) {
  val stroke = Stroke(width = size.minDimension * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
  val cx = size.width / 2f
  val cy = size.height / 2f
  val petalRadius = size.minDimension * 0.22f
  val orbit = size.minDimension * 0.19f
  repeat(6) { i ->
    val angle = (i * 60.0) * PI / 180.0
    val px = cx + (orbit * cos(angle)).toFloat()
    val py = cy + (orbit * sin(angle)).toFloat()
    drawCircle(
      color = tint,
      radius = petalRadius,
      center = Offset(px, py),
      style = stroke,
    )
  }
}

private fun DrawScope.drawAnthropicMark(tint: Color) {
  val strokeW = size.minDimension * 0.135f
  val stroke = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
  val path =
    Path().apply {
      moveTo(size.width * 0.14f, size.height * 0.82f)
      lineTo(size.width * 0.36f, size.height * 0.20f)
      lineTo(size.width * 0.58f, size.height * 0.82f)
    }
  drawPath(path = path, color = tint, style = stroke)
  drawLine(
    color = tint,
    start = Offset(size.width * 0.22f, size.height * 0.62f),
    end = Offset(size.width * 0.50f, size.height * 0.62f),
    strokeWidth = strokeW * 0.9f,
  )
  drawLine(
    color = tint,
    start = Offset(size.width * 0.66f, size.height * 0.20f),
    end = Offset(size.width * 0.86f, size.height * 0.82f),
    strokeWidth = strokeW,
    cap = StrokeCap.Butt,
  )
}

private fun DrawScope.drawDeepSeekMark(tint: Color) {
  val body =
    Path().apply {
      moveTo(size.width * 0.14f, size.height * 0.56f)
      cubicTo(
        size.width * 0.16f,
        size.height * 0.30f,
        size.width * 0.52f,
        size.height * 0.28f,
        size.width * 0.68f,
        size.height * 0.48f,
      )
      cubicTo(
        size.width * 0.78f,
        size.height * 0.36f,
        size.width * 0.88f,
        size.height * 0.34f,
        size.width * 0.90f,
        size.height * 0.42f,
      )
      cubicTo(
        size.width * 0.82f,
        size.height * 0.50f,
        size.width * 0.82f,
        size.height * 0.58f,
        size.width * 0.88f,
        size.height * 0.64f,
      )
      cubicTo(
        size.width * 0.76f,
        size.height * 0.74f,
        size.width * 0.52f,
        size.height * 0.82f,
        size.width * 0.26f,
        size.height * 0.72f,
      )
      close()
    }
  drawPath(
    path = body,
    color = tint,
    style = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
  drawCircle(
    color = tint,
    radius = size.minDimension * 0.055f,
    center = Offset(size.width * 0.34f, size.height * 0.52f),
  )
  val spout =
    Path().apply {
      moveTo(size.width * 0.42f, size.height * 0.28f)
      lineTo(size.width * 0.36f, size.height * 0.16f)
      moveTo(size.width * 0.48f, size.height * 0.28f)
      lineTo(size.width * 0.54f, size.height * 0.16f)
    }
  drawPath(
    path = spout,
    color = tint,
    style = Stroke(width = size.minDimension * 0.075f, cap = StrokeCap.Round),
  )
}

private fun DrawScope.drawQwenMark(tint: Color) {
  val stroke = Stroke(width = size.minDimension * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.38f

  val tri1 =
    Path().apply {
      repeat(3) { i ->
        val angle = (-90.0 + i * 120.0) * PI / 180.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
      }
      close()
    }
  val tri2 =
    Path().apply {
      repeat(3) { i ->
        val angle = (90.0 + i * 120.0) * PI / 180.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
      }
      close()
    }
  drawPath(tri1, color = tint, style = stroke)
  drawPath(tri2, color = tint, style = stroke)
  drawCircle(color = tint, radius = size.minDimension * 0.11f, center = Offset(cx, cy))
}

private fun DrawScope.drawGroqMark(tint: Color) {
  val strokeW = size.minDimension * 0.15f
  val cx = size.width * 0.48f
  val cy = size.height * 0.42f
  val r = size.minDimension * 0.23f
  drawCircle(
    color = tint,
    radius = r,
    center = Offset(cx, cy),
    style = Stroke(width = strokeW),
  )
  val stemX = cx + r
  drawLine(
    color = tint,
    start = Offset(stemX, cy - r * 0.3f),
    end = Offset(stemX, size.height * 0.68f),
    strokeWidth = strokeW,
    cap = StrokeCap.Round,
  )
  drawArc(
    color = tint,
    startAngle = 0f,
    sweepAngle = 155f,
    useCenter = false,
    topLeft = Offset(cx - r * 0.9f, size.height * 0.50f),
    size = Size(r * 1.9f, size.height * 0.34f),
    style = Stroke(width = strokeW, cap = StrokeCap.Round),
  )
}

private fun DrawScope.drawOllamaMark(tint: Color) {
  val stroke = Stroke(width = size.minDimension * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
  // Head outline with two upright ears
  val head =
    Path().apply {
      moveTo(size.width * 0.26f, size.height * 0.80f)
      cubicTo(
        size.width * 0.20f,
        size.height * 0.54f,
        size.width * 0.24f,
        size.height * 0.36f,
        size.width * 0.32f,
        size.height * 0.30f,
      )
      lineTo(size.width * 0.32f, size.height * 0.14f)
      lineTo(size.width * 0.42f, size.height * 0.24f)
      lineTo(size.width * 0.58f, size.height * 0.24f)
      lineTo(size.width * 0.68f, size.height * 0.14f)
      lineTo(size.width * 0.68f, size.height * 0.30f)
      cubicTo(
        size.width * 0.76f,
        size.height * 0.36f,
        size.width * 0.80f,
        size.height * 0.54f,
        size.width * 0.74f,
        size.height * 0.80f,
      )
    }
  drawPath(head, color = tint, style = stroke)
  // Snout oval
  drawOval(
    color = tint,
    topLeft = Offset(size.width * 0.36f, size.height * 0.48f),
    size = Size(size.width * 0.28f, size.height * 0.22f),
    style = stroke,
  )
  // Eyes
  drawCircle(color = tint, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.38f, size.height * 0.40f))
  drawCircle(color = tint, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.62f, size.height * 0.40f))
}

private fun DrawScope.drawOpenRouterMark(tint: Color) {
  val strokeW = size.minDimension * 0.14f
  val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
  val path =
    Path().apply {
      moveTo(size.width * 0.80f, size.height * 0.28f)
      lineTo(size.width * 0.54f, size.height * 0.28f)
      lineTo(size.width * 0.20f, size.height * 0.50f)
      lineTo(size.width * 0.54f, size.height * 0.72f)
      lineTo(size.width * 0.80f, size.height * 0.72f)
    }
  drawPath(path, color = tint, style = stroke)
  // Arrow tips
  val topTip =
    Path().apply {
      moveTo(size.width * 0.69f, size.height * 0.17f)
      lineTo(size.width * 0.82f, size.height * 0.28f)
      lineTo(size.width * 0.69f, size.height * 0.39f)
    }
  val bottomTip =
    Path().apply {
      moveTo(size.width * 0.69f, size.height * 0.61f)
      lineTo(size.width * 0.82f, size.height * 0.72f)
      lineTo(size.width * 0.69f, size.height * 0.83f)
    }
  drawPath(topTip, color = tint, style = stroke)
  drawPath(bottomTip, color = tint, style = stroke)
}

private fun DrawScope.drawOpenCodeGoMark(tint: Color) {
  val strokeW = size.minDimension * 0.15f
  rotate(degrees = 0f) {
    drawRoundRect(
      color = tint,
      topLeft = Offset(size.width * 0.22f, size.height * 0.18f),
      size = Size(size.width * 0.56f, size.height * 0.64f),
      cornerRadius = CornerRadius(size.minDimension * 0.06f, size.minDimension * 0.06f),
      style = Stroke(width = strokeW),
    )
  }
}
