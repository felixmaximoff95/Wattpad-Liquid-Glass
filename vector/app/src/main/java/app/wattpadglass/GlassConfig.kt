package app.wattpadglass

import android.content.Context

/**
 * Valores globais do vidro. Um único conjunto vale para todas as superfícies do app.
 * Unidades em dp (refração e cromática são convertidas para px na hora de usar).
 */
data class GlassConfig(
    val blurDp: Float = 8f,       // 0 a 20
    val refractionDp: Float = 6f, // 0 a 20, só Android 13+
    val chromaDp: Float = 1f,     // 0 a 4, só Android 13+
)

/**
 * Guarda os valores no próprio processo do Wattpad (SharedPreferences do app),
 * como o AM++ faz com as opções dele. Assim o hook lê e o painel escreve no mesmo lugar.
 */
object GlassSettings {
    private const val PREFS = "wattpad_glass"
    private const val KEY_BLUR = "blur_dp"
    private const val KEY_REFRACTION = "refraction_dp"
    private const val KEY_CHROMA = "chroma_dp"

    fun load(context: Context): GlassConfig {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val defaults = GlassConfig()
        return GlassConfig(
            blurDp = prefs.getFloat(KEY_BLUR, defaults.blurDp),
            refractionDp = prefs.getFloat(KEY_REFRACTION, defaults.refractionDp),
            chromaDp = prefs.getFloat(KEY_CHROMA, defaults.chromaDp),
        )
    }

    fun save(context: Context, config: GlassConfig) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat(KEY_BLUR, config.blurDp)
            .putFloat(KEY_REFRACTION, config.refractionDp)
            .putFloat(KEY_CHROMA, config.chromaDp)
            .apply()
    }
}

/**
 * Chaves de segurança. Com BLUR_ENABLED = false, o módulo não grava a tela para o desfoque
 * (o caminho que mais trava) e mantém só o vidro de preenchimento e a borda.
 */
object GlassFlags {
    const val BLUR_ENABLED = false
}
