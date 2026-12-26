package app.wattpadglass

/**
 * Tipos de superfície de vidro. Cada elemento de interface recebe um tipo,
 * e o tipo define forma, raio e preenchimento. Ver GlassStyle.
 */
enum class GlassKind {
    /** Barra flutuante em cápsula (navegação inferior, barra do leitor). */
    CAPSULE,
    /** Folha com cantos arredondados só no topo (painéis, comentários, menus). */
    SHEET,
    /** Botão translúcido com cantos arredondados. */
    BUTTON,
    /** Faixa de fade no topo, imitando o scroll edge do iOS. */
    EDGE_TOP,
    /** Faixa de fade na base, imitando o scroll edge do iOS. */
    EDGE_BOTTOM,
}
