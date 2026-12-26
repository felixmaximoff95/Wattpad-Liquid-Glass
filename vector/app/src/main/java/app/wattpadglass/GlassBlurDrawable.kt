package app.wattpadglass

import android.annotation.TargetApi
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.View

/**
 * Desfoque leve do conteúdo que fica atrás de um elemento.
 *
 * Grava o conteúdo da tela (root) num RenderNode, aplica um blur pequeno
 * e desenha o resultado dentro do formato da barra. Só no Android 12 (API 31) ou superior.
 *
 * reveal (0 a 1): opacidade do blur. Serve para a revelação ao rolar, que ainda
 * não está ligada à rolagem. Por enquanto fica em 1.
 */
@TargetApi(Build.VERSION_CODES.S)
class GlassBlurDrawable(
    private val root: View,
    private val bar: View,
    radiusPx: Float,
    private val radiiPx: FloatArray,
) : Drawable() {

    var reveal: Float = 1f

    private val node = RenderNode("wglass-blur").apply {
        setRenderEffect(RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP))
    }

    private val localRect = RectF()
    private val clipPath = Path()
    private val barLoc = IntArray(2)
    private val rootLoc = IntArray(2)

    override fun draw(canvas: Canvas) {
        // Evita recursão: ao gravar a tela, as próprias barras também são desenhadas.
        if (recordingDepth > 0) return

        val b = bounds
        val w = b.width()
        val h = b.height()
        if (w <= 0 || h <= 0) return

        bar.getLocationInWindow(barLoc)
        root.getLocationInWindow(rootLoc)
        val dx = (barLoc[0] + b.left - rootLoc[0]).toFloat()
        val dy = (barLoc[1] + b.top - rootLoc[1]).toFloat()

        node.setPosition(0, 0, w, h)
        val recording = node.beginRecording(w, h)
        recordingDepth++
        try {
            recording.translate(-dx, -dy)
            root.draw(recording)
        } finally {
            recordingDepth--
            node.endRecording()
        }

        localRect.set(0f, 0f, w.toFloat(), h.toFloat())
        clipPath.reset()
        clipPath.addRoundRect(localRect, radiiPx, Path.Direction.CW)

        node.alpha = reveal.coerceIn(0f, 1f)
        canvas.save()
        canvas.translate(b.left.toFloat(), b.top.toFloat())
        canvas.clipPath(clipPath)
        canvas.drawRenderNode(node)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Deprecated("Deprecated in Drawable")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        private var recordingDepth = 0
    }
}
