package app.wattpadglass

import android.annotation.TargetApi
import android.graphics.RuntimeShader
import android.os.Build

/**
 * Refração e aberração cromática em AGSL, aplicadas sobre o conteúdo já desfocado.
 *
 * Refração: o conteúdo é deslocado para dentro nas bordas, como uma lente.
 * Aberração: os canais R, G e B são lidos com pequenos deslocamentos opostos nas bordas.
 * Só Android 13 ou superior.
 */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
object GlassLensShader {

    private const val AGSL = """
        uniform shader content;
        uniform float2 size;
        uniform float refraction;
        uniform float chroma;

        half4 main(float2 p) {
            float2 c = size * 0.5;
            float2 q = (p - c) / max(c, float2(1.0));
            float r = length(q);
            float edge = smoothstep(0.55, 1.0, r);

            float2 dir = q / max(r, 0.0001);
            float2 disp = -q * refraction * edge;
            float2 split = dir * chroma * smoothstep(0.7, 1.0, r);

            half rr = content.eval(p + disp + split).r;
            half4 mid = content.eval(p + disp);
            half bb = content.eval(p + disp - split).b;
            return half4(rr, mid.g, bb, mid.a);
        }
    """

    fun create(): RuntimeShader? = runCatching { RuntimeShader(AGSL) }.getOrNull()
}
