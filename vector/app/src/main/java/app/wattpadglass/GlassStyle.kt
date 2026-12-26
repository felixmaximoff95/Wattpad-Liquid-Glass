package app.wattpadglass

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View

/**
 * Aplica o visual de vidro (fundo translúcido, cantos arredondados, borda sutil)
 * em um elemento de interface. Adapta-se ao modo claro e escuro.
 *
 * Não usa RenderEffect/blur sobre a própria View: isso borraria os ícones e o texto
 * dentro da barra. O desfoque do conteúdo que fica atrás fica para uma etapa futura.
 */
object GlassStyle {

    private const val CORNER_DP = 28f
    private const val STROKE_DP = 1f

    fun apply(view: View) {
        val density = view.resources.displayMetrics.density
        val dark = (view.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val fill = if (dark) Color.argb(120, 30, 30, 34) else Color.argb(170, 255, 255, 255)
        val edge = if (dark) Color.argb(50, 255, 255, 255) else Color.argb(90, 255, 255, 255)

        view.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = CORNER_DP * density
            setColor(fill)
            setStroke((STROKE_DP * density).toInt().coerceAtLeast(1), edge)
        }
        view.clipToOutline = true
    }
}
