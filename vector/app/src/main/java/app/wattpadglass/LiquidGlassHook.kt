package app.wattpadglass

import android.app.Activity
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class LiquidGlassHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        // Registra todo pacote que o Vector entregar, antes do filtro,
        // para saber se o módulo está sendo carregado em outros processos.
        XposedBridge.log("WattpadGlass: pacote recebido: ${lpparam.packageName}")
        if (lpparam.packageName != TARGET_PACKAGE) return
        XposedBridge.log("WattpadGlass: módulo carregado em ${lpparam.packageName}")

        // Toda vez que uma tela do Wattpad volta a aparecer, reaplicamos o estilo.
        XposedHelpers.findAndHookMethod(
            Activity::class.java,
            "onResume",
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: XC_MethodHook.MethodHookParam) {
                    val activity = param.thisObject as? Activity ?: return
                    val decor = activity.window?.decorView ?: return
                    decor.post {
                        try {
                            GlassApplier.apply(decor)
                        } catch (t: Throwable) {
                            XposedBridge.log("WattpadGlass: falha ao aplicar estilo: $t")
                        }
                    }
                }
            }
        )
    }

    companion object {
        const val TARGET_PACKAGE = "wp.wattpad"
    }
}
