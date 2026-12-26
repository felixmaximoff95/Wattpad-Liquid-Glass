package app.wattpadglass

import android.annotation.TargetApi
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.drawable.Drawable
import android.os.Build

/**
 * Borda de vidro: uma linha fina e brilhante na borda, mais forte na direção da luz
 * (de cima à esquerda). Usa AGSL no Android 13 ou superior.
 */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
class GlassRimDrawable(
    private val radiusPx: Float,
    private val rimPx: Float,
) : Drawable() {

    var dark: Boolean = false

    private val shader: RuntimeShader? = runCatching { RuntimeShader(RIM_AGSL) }.getOrNull()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = rimPx
    }
    private val rectF = RectF()

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return

        val s = shader
        if (s != null) {
            s.setFloatUniform("size", b.width().toFloat(), b.height().toFloat())
            s.setFloatUniform("radius", radiusPx)
            s.setFloatUniform("rimWidth", rimPx)
            s.setFloatUniform("isDark", if (dark) 1f else 0f)
            paint.shader = s
            canvas.drawRect(b, paint)
        } else {
            rectF.set(b)
            rectF.inset(rimPx / 2f, rimPx / 2f)
            strokePaint.color = if (dark) 0x24F2F7FF else 0x56FFFFFF
            canvas.drawRoundRect(rectF, radiusPx, radiusPx, strokePaint)
        }
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Deprecated("Deprecated in Drawable")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        private const val RIM_AGSL = """
            uniform float2 size;
            uniform float radius;
            uniform float rimWidth;
            uniform float isDark;

            float sdRoundRect(float2 p, float2 halfSize, float r) {
                float2 q = abs(p) - (halfSize - float2(r));
                return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
            }

            half4 main(float2 fragCoord) {
                float2 halfSize = size * 0.5;
                float2 p = fragCoord - halfSize;
                float r = min(radius, min(halfSize.x, halfSize.y));
                float d = sdRoundRect(p, halfSize, r);
                if (d > 1.0 || d < -(rimWidth + 2.0)) {
                    return half4(0.0);
                }

                float rim = smoothstep(-(rimWidth + 0.6), -rimWidth * 0.3, d) *
                    (1.0 - smoothstep(-0.3, 0.6, d));

                float e = 0.75;
                float2 grad = float2(
                    sdRoundRect(p + float2(e, 0.0), halfSize, r) - sdRoundRect(p - float2(e, 0.0), halfSize, r),
                    sdRoundRect(p + float2(0.0, e), halfSize, r) - sdRoundRect(p - float2(0.0, e), halfSize, r)
                );
                float2 n = normalize(grad + float2(0.00001, 0.00001));
                float2 light = normalize(float2(-0.55, -0.83));
                float spec = pow(clamp(dot(n, light), 0.0, 1.0), 2.0);

                float a = isDark > 0.5
                    ? clamp(rim * (0.10 + 0.45 * spec), 0.0, 1.0)
                    : clamp(rim * (0.25 + 0.60 * spec), 0.0, 1.0);
                half3 col = isDark > 0.5 ? half3(0.95, 0.97, 1.0) : half3(1.0);
                return half4(col * half(a), half(a));
            }
        """
    }
}
