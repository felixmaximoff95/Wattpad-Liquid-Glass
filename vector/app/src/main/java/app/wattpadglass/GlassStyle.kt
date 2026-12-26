package app.wattpadglass

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import kotlin.math.max

/**
 * Aplica o vidro em um elemento conforme o GlassKind.
 *
 * Todos os valores de forma e cor ficam aqui, em um lugar só,
 * para mudar o visual inteiro sem caçar código.
 */
object GlassStyle {

    // Tokens em dp.
    private const val CAPSULE_RADIUS_DP = 28f
    private const val SHEET_RADIUS_DP = 38f
    private const val BUTTON_RADIUS_DP = 22f
    private const val HAIRLINE_DP = 0.5f

    fun apply(view: View, kind: GlassKind) {
        val density = view.resources.displayMetrics.density
        val dark = isDark(view)

        when (kind) {
            GlassKind.EDGE_TOP, GlassKind.EDGE_BOTTOM -> {
                // Fade: cor translúcida na borda e transparente para dentro.
                val base = if (dark) Color.argb(150, 28, 28, 30) else Color.argb(170, 255, 255, 255)
                val orientation = if (kind == GlassKind.EDGE_TOP) {
                    GradientDrawable.Orientation.TOP_BOTTOM
                } else {
                    GradientDrawable.Orientation.BOTTOM_TOP
                }
                view.background = GradientDrawable(orientation, intArrayOf(base, Color.TRANSPARENT))
                view.clipToOutline = false
            }
            else -> {
                val fillTop = if (dark) Color.argb(110, 58, 58, 62) else Color.argb(210, 255, 255, 255)
                val fillBottom = if (dark) Color.argb(120, 28, 28, 30) else Color.argb(160, 255, 255, 255)
                val edge = if (dark) Color.argb(60, 255, 255, 255) else Color.argb(60, 0, 0, 0)
                val stroke = max(1, (HAIRLINE_DP * density).toInt())

                view.background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(fillTop, fillBottom),
                ).apply {
                    setStroke(stroke, edge)
                    when (kind) {
                        GlassKind.CAPSULE -> cornerRadius = CAPSULE_RADIUS_DP * density
                        GlassKind.BUTTON -> cornerRadius = BUTTON_RADIUS_DP * density
                        GlassKind.SHEET -> {
                            val r = SHEET_RADIUS_DP * density
                            cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
                        }
                        else -> Unit
                    }
                }
                view.clipToOutline = true
            }
        }
    }

    private fun isDark(view: View): Boolean {
        val mode = view.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }
}
