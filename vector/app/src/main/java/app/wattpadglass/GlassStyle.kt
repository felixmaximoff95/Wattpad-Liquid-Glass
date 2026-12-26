package app.wattpadglass

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.view.View
import kotlin.math.max

/**
 * Aplica o vidro em um elemento conforme o GlassKind e os valores globais (GlassConfig).
 *
 * Camadas, de baixo para cima:
 *   1. desfoque leve + refração + aberração (Android 12+ e 13+ para a lente)
 *   2. película translúcida com borda fina
 *   3. borda de vidro com brilho especular (Android 13+)
 */
object GlassStyle {

    private const val CAPSULE_RADIUS_DP = 28f
    private const val SHEET_RADIUS_DP = 38f
    private const val BUTTON_RADIUS_DP = 22f
    private const val HAIRLINE_DP = 0.5f
    private const val RIM_DP = 0.9f

    fun apply(view: View, kind: GlassKind, root: View, config: GlassConfig) {
        val density = view.resources.displayMetrics.density
        val dark = isDark(view)
        val radii = radiiPx(kind, density)
        val layers = mutableListOf<Drawable>()

        if (GlassFlags.BLUR_ENABLED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            BlurRefresher.hookRoot(root)
            BlurRefresher.track(view)
            layers += GlassBlurDrawable(
                root = root,
                bar = view,
                radiusPx = config.blurDp * density,
                refractionPx = config.refractionDp * density,
                chromaPx = config.chromaDp * density,
                radiiPx = radii,
            )
        }

        layers += buildFill(kind, density, dark, radii)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            layers += GlassRimDrawable(radii[0], RIM_DP * density).apply { this.dark = dark }
        }

        view.background = if (layers.size == 1) layers[0] else LayerDrawable(layers.toTypedArray())
        view.clipToOutline = !isEdge(kind)
    }

    private fun buildFill(kind: GlassKind, density: Float, dark: Boolean, radii: FloatArray): GradientDrawable {
        if (isEdge(kind)) {
            val base = if (dark) Color.argb(150, 28, 28, 30) else Color.argb(170, 255, 255, 255)
            val orientation = if (kind == GlassKind.EDGE_TOP) {
                GradientDrawable.Orientation.TOP_BOTTOM
            } else {
                GradientDrawable.Orientation.BOTTOM_TOP
            }
            return GradientDrawable(orientation, intArrayOf(base, Color.TRANSPARENT))
        }

        val fillTop = if (dark) Color.argb(110, 58, 58, 62) else Color.argb(210, 255, 255, 255)
        val fillBottom = if (dark) Color.argb(120, 28, 28, 30) else Color.argb(160, 255, 255, 255)
        val edge = if (dark) Color.argb(60, 255, 255, 255) else Color.argb(60, 0, 0, 0)

        return GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(fillTop, fillBottom)).apply {
            setStroke(max(1, (HAIRLINE_DP * density).toInt()), edge)
            cornerRadii = radii
        }
    }

    private fun radiiPx(kind: GlassKind, density: Float): FloatArray {
        val r = when (kind) {
            GlassKind.CAPSULE -> CAPSULE_RADIUS_DP
            GlassKind.BUTTON -> BUTTON_RADIUS_DP
            GlassKind.SHEET -> SHEET_RADIUS_DP
            else -> 0f
        } * density
        return if (kind == GlassKind.SHEET) {
            floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
        } else {
            floatArrayOf(r, r, r, r, r, r, r, r)
        }
    }

    private fun isEdge(kind: GlassKind): Boolean =
        kind == GlassKind.EDGE_TOP || kind == GlassKind.EDGE_BOTTOM

    private fun isDark(view: View): Boolean {
        val mode = view.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }
}
