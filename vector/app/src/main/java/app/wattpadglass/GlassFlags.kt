package app.wattpadglass

/**
 * Chaves de segurança.
 *
 * LIVE_BLUR = false: desliga o desfoque em tempo real (que grava a tela a cada frame),
 * mantendo o vidro estático. Use para testar sem travar. Volte para true quando o log
 * confirmar que o desfoque não causa crash nem trava a rolagem.
 */
object GlassFlags {
    const val LIVE_BLUR = false
}
