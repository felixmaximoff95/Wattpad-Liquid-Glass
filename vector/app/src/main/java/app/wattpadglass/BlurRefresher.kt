package app.wattpadglass

import android.view.View
import java.util.Collections
import java.util.WeakHashMap

/**
 * Como o conteúdo da tela muda ao rolar, as barras com blur precisam ser redesenhadas
 * a cada frame. Este objeto guarda as barras e as invalida antes de cada desenho.
 */
object BlurRefresher {

    private val tracked: MutableSet<View> = Collections.newSetFromMap(WeakHashMap())
    private val hookedRoots: MutableSet<View> = Collections.newSetFromMap(WeakHashMap())

    fun track(view: View) {
        tracked.add(view)
    }

    fun hookRoot(root: View) {
        if (!hookedRoots.add(root)) return
        root.viewTreeObserver.addOnPreDrawListener {
            for (view in tracked.toList()) {
                if (view.isAttachedToWindow) view.invalidate()
            }
            true
        }
    }
}
