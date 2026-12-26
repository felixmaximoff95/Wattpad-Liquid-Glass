package app.wattpadglass

import android.view.View
import android.view.ViewGroup
import de.robv.android.xposed.XposedBridge

/**
 * Versão beta de diagnóstico.
 *
 * 1. Com DUMP_TREE = true, escreve no log do Vector a árvore de Views de cada tela
 *    (classe + nome do recurso). Assim descobrimos os IDs reais no seu aparelho.
 * 2. Aplica o estilo em:
 *    - os IDs exatos da lista (pesquisa anterior, ainda não confirmados);
 *    - qualquer View com nome que pareça barra, painel, menu ou sheet,
 *      exceto nomes que sugiram texto da história.
 */
object GlassApplier {

    const val DUMP_TREE = true

    private val exactIdNames = listOf(
        "reader_bottom_bar",
        "reader_settings_bar",
        "reader_header",
        "tab_navigation_bar",
        "toolbar_translucent",
    )

    private val keywords = listOf("bottom", "nav", "toolbar", "sheet", "bar", "menu", "panel", "dialog", "setting")

    // Nunca aplicar em nomes que pareçam texto da história.
    private val excluded = listOf("paragraph", "story", "text", "content", "body", "chapter")

    fun apply(root: View) {
        val res = root.resources
        val pkg = root.context.packageName
        val exactIds = exactIdNames
            .map { res.getIdentifier(it, "id", pkg) }
            .filter { it != 0 }
            .toSet()

        if (DUMP_TREE) {
            XposedBridge.log("WattpadGlass: ==== tela ${root.context.javaClass.name} ====")
        }

        walk(root, 0) { view, depth ->
            val name = entryName(view)
            if (DUMP_TREE && (name != null || view.javaClass.name.contains("compose", ignoreCase = true))) {
                XposedBridge.log("WattpadGlass: ${"  ".repeat(depth)}${view.javaClass.simpleName} #${name ?: "-"}")
            }
            if (shouldStyle(view.id, name, exactIds)) {
                GlassStyle.apply(view)
            }
        }
    }

    private fun shouldStyle(id: Int, name: String?, exactIds: Set<Int>): Boolean {
        if (id == View.NO_ID) return false
        if (id in exactIds) return true
        if (name == null) return false
        val n = name.lowercase()
        if (excluded.any { n.contains(it) }) return false
        return keywords.any { n.contains(it) }
    }

    private fun entryName(view: View): String? {
        if (view.id == View.NO_ID) return null
        return try {
            view.resources.getResourceEntryName(view.id)
        } catch (e: Exception) {
            null
        }
    }

    private fun walk(view: View, depth: Int, action: (View, Int) -> Unit) {
        action(view, depth)
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                walk(view.getChildAt(i), depth + 1, action)
            }
        }
    }
}
