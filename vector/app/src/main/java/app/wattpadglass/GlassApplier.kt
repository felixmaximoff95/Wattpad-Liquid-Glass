package app.wattpadglass

import android.view.View
import android.view.ViewGroup
import de.robv.android.xposed.XposedBridge

/**
 * Percorre a árvore de Views de cada tela e aplica o vidro conforme o registro
 * e os valores globais salvos (GlassSettings).
 *
 * DUMP_TREE = true escreve no log do Vector a árvore de cada tela (prefixo WattpadGlass),
 * para confirmar os IDs reais. Coloque como false quando estiver tudo certo.
 */
object GlassApplier {

    const val DUMP_TREE = true

    // Nunca aplicar em nomes que pareçam texto da história.
    private val excluded = listOf("paragraph", "story", "text", "content", "body", "chapter")

    fun apply(root: View) {
        val res = root.resources
        val pkg = root.context.packageName
        val config = GlassSettings.load(root.context)

        val exactIds: Map<Int, GlassKind> = GlassRegistry.entries()
            .mapNotNull { (name, kind) ->
                val id = res.getIdentifier(name, "id", pkg)
                if (id != 0) id to kind else null
            }
            .toMap()

        if (DUMP_TREE) {
            XposedBridge.log("WattpadGlass: ==== tela ${root.context.javaClass.name} ====")
        }

        walk(root, 0) { view, depth ->
            val name = entryName(view)
            if (DUMP_TREE && (name != null || view.javaClass.name.contains("compose", ignoreCase = true))) {
                XposedBridge.log("WattpadGlass: ${"  ".repeat(depth)}${view.javaClass.simpleName} #${name ?: "-"}")
            }
            resolveKind(view.id, name, exactIds)?.let { GlassStyle.apply(view, it, root, config) }
        }
    }

    private fun resolveKind(id: Int, name: String?, exactIds: Map<Int, GlassKind>): GlassKind? {
        if (id == View.NO_ID) return null
        exactIds[id]?.let { return it }
        if (name == null) return null
        val lower = name.lowercase()
        if (excluded.any { lower.contains(it) }) return null
        return GlassRegistry.guess(lower)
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
