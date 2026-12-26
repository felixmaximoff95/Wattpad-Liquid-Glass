package app.wattpadglass

import android.view.View
import android.view.ViewGroup

/**
 * Procura, dentro da árvore de Views, os elementos de interface que devem receber o estilo.
 *
 * Os nomes abaixo são os IDs de recurso citados na pesquisa anterior do APK.
 * Ainda NÃO foram confirmados dentro do APK 11.45.0. Se algum não existir,
 * ele simplesmente é ignorado (getIdentifier devolve 0), sem quebrar o app.
 */
object GlassApplier {

    private val targetIdNames = listOf(
        "reader_bottom_bar",
        "reader_settings_bar",
        "reader_header",
        "tab_navigation_bar",
        "toolbar_translucent",
    )

    fun apply(root: View) {
        val res = root.resources
        val pkg = root.context.packageName
        val ids = targetIdNames
            .map { res.getIdentifier(it, "id", pkg) }
            .filter { it != 0 }
            .toSet()
        if (ids.isEmpty()) return

        walk(root) { view ->
            if (view.id in ids) GlassStyle.apply(view)
        }
    }

    private fun walk(view: View, action: (View) -> Unit) {
        action(view)
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                walk(view.getChildAt(i), action)
            }
        }
    }
}
