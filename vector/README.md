# Wattpad Liquid Glass (Vector)

Módulo LSPosed/Vector que aplica um visual de vidro translúcido nas barras e painéis do Wattpad 11.45.0.

## O que faz (e o que não faz)

- Aplica fundo translúcido, cantos arredondados e borda sutil nos elementos de interface listados em `GlassApplier.kt`.
- Adapta-se ao modo claro e escuro.
- **Não** altera o texto das histórias.
- **Não** faz desfoque real do conteúdo que fica atrás dos elementos. Isso exige uma técnica separada e fica para a próxima etapa.
- Não cobre telas feitas só em Compose, porque elas não expõem IDs de View.

## Como instalar pelo celular

1. Rode o workflow **Build Vector module** em *Actions → Run workflow*.
2. Ao terminar, baixe o artifact `wattpad-liquid-glass-vector` e instale o APK.
3. No Vector, ative o módulo e marque o escopo **wp.wattpad**.
4. Force-stop o Wattpad e abra de novo.

## Como ajustar

- Os nomes dos elementos ficam em `GlassApplier.kt`, na lista `targetIdNames`. Se um ID não existir na versão 11.45.0, ele é ignorado.
- As cores e o raio ficam em `GlassStyle.kt`.

## Status

Código escrito, mas ainda não compilado nem testado no aparelho. Os IDs de recurso precisam ser confirmados dentro do APK.

## Modo diagnóstico (beta)

Com `DUMP_TREE = true` em `GlassApplier.kt`, o módulo escreve no log do Vector a árvore de cada tela (prefixo `WattpadGlass`).

Para usar:
1. Abra o app Vector (ou LSPosed) → *Logs*.
2. Filtre por `WattpadGlass`, abra algumas telas do Wattpad (leitor, informações, comentários, menus).
3. Copie o texto do log e me mande.

Com isso dá para confirmar os IDs reais sem precisar do APK.

## Arquitetura (versão com base de vidro)

- `GlassKind.kt`: tipos de superfície (CAPSULE, SHEET, BUTTON, EDGE_TOP, EDGE_BOTTOM).
- `GlassRegistry.kt`: liga cada nome de recurso a um tipo. Para adicionar um alvo, use `GlassRegistry.register("nome", GlassKind.SHEET)`.
- `GlassStyle.kt`: todos os valores de forma e cor, em um lugar só.
- `GlassApplier.kt`: percorre a árvore de Views e aplica o estilo.

Um patch novo pode só chamar `GlassRegistry.register(...)` para aparecer com o vidro, sem mexer no resto.

Limite: o topo e a base usam fade translúcido, não desfoque real. O desfoque de verdade e as animações ficam para a próxima etapa.
