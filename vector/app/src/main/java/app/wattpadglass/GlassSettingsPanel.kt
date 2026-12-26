package app.wattpadglass

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * Painel de ajustes do vidro: três controles globais (desfoque, refração, aberração).
 * Salva e reaplica o vidro na hora, em todas as barras.
 *
 * A entrada para abrir este painel dentro do Wattpad ainda não está ligada:
 * depende dos IDs confirmados no log. Por enquanto, chame GlassSettingsPanel.show(activity).
 */
object GlassSettingsPanel {

    fun show(activity: Activity) {
        val context: Context = activity
        val initial = GlassSettings.load(context)
        val density = context.resources.displayMetrics.density

        var blur = initial.blurDp.roundToInt()
        var refraction = initial.refractionDp.roundToInt()
        var chroma = initial.chromaDp.roundToInt()

        fun persist() {
            GlassSettings.save(
                context,
                GlassConfig(blur.toFloat(), refraction.toFloat(), chroma.toFloat()),
            )
            GlassApplier.apply(activity.window.decorView)
        }

        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * density).toInt()
            setPadding(pad, pad, pad, pad)
            addView(slider(context, "Desfoque", 20, blur) { blur = it; persist() })
            addView(slider(context, "Refração", 20, refraction) { refraction = it; persist() })
            addView(slider(context, "Aberração cromática", 4, chroma) { chroma = it; persist() })
        }

        AlertDialog.Builder(context)
            .setTitle("Liquid Glass")
            .setView(column)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun slider(
        context: Context,
        title: String,
        max: Int,
        initial: Int,
        onChange: (Int) -> Unit,
    ): View {
        val label = TextView(context).apply { text = "$title: $initial" }
        val bar = SeekBar(context).apply {
            this.max = max
            progress = initial
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar, value: Int, fromUser: Boolean) {
                    label.text = "$title: $value"
                    if (fromUser) onChange(value)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) {}

                override fun onStopTrackingTouch(seekBar: SeekBar) {}
            })
        }
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(label)
            addView(bar)
        }
    }
}
