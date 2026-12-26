package app.wattpadglass

/**
 * Registro de alvos: nome de recurso -> tipo de vidro.
 *
 * Patches futuros entram aqui com register(), sem mexer na lógica:
 *     GlassRegistry.register("nome_do_recurso", GlassKind.SHEET)
 *
 * Os nomes "reader_*", "tab_*" e "toolbar_*" já vêm da pesquisa anterior do APK,
 * mas ainda não foram confirmados no 11.45.0.
 */
object GlassRegistry {

    private val map = LinkedHashMap<String, GlassKind>()

    init {
        register("reader_bottom_bar", GlassKind.CAPSULE)
        register("tab_navigation_bar", GlassKind.CAPSULE)
        register("reader_settings_bar", GlassKind.SHEET)
        register("reader_header", GlassKind.EDGE_TOP)
        register("toolbar_translucent", GlassKind.EDGE_TOP)
    }

    fun register(resourceName: String, kind: GlassKind) {
        map[resourceName] = kind
    }

    fun entries(): Map<String, GlassKind> = LinkedHashMap(map)

    /** Palpite por palavra-chave, usado quando o nome não está no registro. */
    fun guess(lowerName: String): GlassKind? = when {
        listOf("sheet", "dialog", "panel", "setting").any { lowerName.contains(it) } -> GlassKind.SHEET
        listOf("bottom", "nav", "tab").any { lowerName.contains(it) } -> GlassKind.CAPSULE
        listOf("toolbar", "header").any { lowerName.contains(it) } -> GlassKind.EDGE_TOP
        listOf("button", "btn").any { lowerName.contains(it) } -> GlassKind.BUTTON
        else -> null
    }
}
