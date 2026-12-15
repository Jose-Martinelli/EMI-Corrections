# EMI Corrections

<p align="center">
  <img src="icon.png" alt="EMI Corrections" width="160" height="160">
</p>

Mod **Forge 1.20.1** (somente cliente) que corrige incompatibilidades entre a camada
**JEMI** do EMI (1.1.24) e a API do **JEI 15.x** (testado com 15.74.0.228).

## Visão geral

Mods como o **Chipped 3.0.7** chamam métodos novos do JEI (ex.:
`IRecipeSlotBuilder.setPosition(x, y, w, h, HorizontalAlignment, VerticalAlignment)`).
O EMI exibe receitas de plugins JEI via JEMI, mas as classes dele não implementam esses
métodos. Cada receita quebra com:

```
[EMI/]: Exception thrown adding adding JEI recipe
java.lang.AbstractMethodError: Receiver class dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder
does not define or inherit an implementation of ... setPosition(...)
```

Este mod adiciona as implementações faltantes via Mixin, sem alterar o EMI em disco.

## Estrutura

```
src/main/java/com/toothifruti/emicorrections/
├── EmiCorrections.java              # Entrada @Mod (Forge)
├── EmiCorrectionsMixinPlugin.java   # Aplica mixins só se a classe-alvo existir e a opção estiver ligada
├── config/ModConfig.java            # Leitura/escrita de config/emicorrections/emicorrections.txt
├── mixin/jemi/                      # Mixins nas classes JEMI
├── mixin/accelerator/               # Mixin no emi_accelerator (bake na client thread)
└── util/Placement.java              # Cálculo de alinhamento (igual ao JEI)

src/main/resources/
├── logo.png                         # Ícone do mod (lista de mods do Forge)
├── emicorrections.mixins.json       # Lista de mixins + plugin
├── META-INF/mods.toml               # Metadados do mod
└── pack.mcmeta

icon.png                             # Mesmo ícone (GitHub / README)
libs/                                # Jars EMI/JEI/accelerator só para compilar (não versionados)
```

## Métodos adicionados (Mixin)

| Classe do EMI | Métodos |
|---|---|
| `JemiRecipeSlotBuilder` | `setPosition(6 args)`, `setHoverPadding` (no-op), `setFluidRenderer(..., TilingDirection)` |
| `JemiPlaceable` | `setPosition(6 args)` |
| `JemiTextWidget` | `setPosition` (2 e 6 args) → `ITextWidget`, `setTooltip(...)` (no-op) |
| `JemiScrollGridWidget` | `setPosition(6 args)`, `setScrollbarVisibility` (no-op), `setSlots` |
| `JemiScrollBoxWidget` | `setScrollbarVisibility` (no-op) |
| `JemiUtil` | `getStack(...)` — retorna `EmiStack.EMPTY` se tipo/ingrediente for null (evita NPE do TConstruct etc.) |
| `EmiSearchDeferrer` (emi_accelerator) | bake do search na client thread (evita C2ME `ThreadLocalRandom` off-thread) |

Alinhamento: `x = availableX + alignment.getXPos(availableWidth, width)` (mesma conta do JEI).

Os métodos de API usam `@Unique`: se uma versão futura do EMI implementar o método, o Mixin
descarta a nossa versão. O plugin pula mixins cujo alvo não existe (EMI / accelerator ausentes)
ou cuja opção está `false` na config.

## Configuração

Arquivo (criado na 1ª execução): `config/emicorrections/emicorrections.txt`

| Chave | Default | Efeito |
|---|---|---|
| `jemi.api` | `true` | Mixins de API JEI 15.x no JEMI |
| `jemi.null_guard` | `true` | Null-guard em `JemiUtil.getStack` |
| `accelerator.client_thread_bake` | `true` | Bake do emi_accelerator na client thread |

Reinicie o jogo após alterar. Valores aceitos: `true` / `false` (também `1`/`0`, `yes`/`no`).

### Ainda não coberto

`JemiTooltipBuilder`, vários `JemiRecipeExtrasBuilder.add*`,
`JemiRecipeSlot(Drawable).getTagKey` / ingredientes.
Se aparecer um `AbstractMethodError` desses no log, o padrão de mixin é o mesmo.

## Pré-requisitos

- **JDK 17 ou 21** para rodar o Gradle 8.8 (Java 22+ não é suportado; ex.: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew build`). O código compila com toolchain Java 17.
- Forge MDK / Gradle Wrapper (já incluídos: `./gradlew`)
- Jars do EMI, do JEI e do emi_accelerator em `libs/` — ver [libs/README.md](libs/README.md)

## Compilar (produção)

```bash
# 1. Coloque os jars em libs/ (nomes em gradle.properties: emi_jar, jei_jar, emi_accelerator_jar)
# 2. Build
./gradlew build
```

Artefato: `build/libs/emicorrections-<mod_version>.jar` (ex.: `emicorrections-1.0.3.jar`)

Copie o jar para a pasta `mods` da instância Forge 1.20.1 (cliente). O mod é
`displayTest="IGNORE_ALL_VERSION"` — o servidor não precisa tê-lo.

## Desenvolvimento

```bash
./gradlew runClient   # cliente com mixins carregados
./gradlew clean build
```

Versões e nomes dos jars: edite `gradle.properties` (`minecraft_version`, `forge_version`,
`mod_version`, `emi_jar`, `jei_jar`, `emi_accelerator_jar`). Não há variáveis de ambiente sensíveis — este mod não
usa API keys nem `.env`.

## Verificar se funcionou

No `latest.log` da instância, procure:

```
[EMI Corrections/]: Correção aplicada em dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder
```

e confira se as linhas `Exception thrown adding adding JEI recipe` sumiram.

## Licença

Este projeto está sob a **[GNU Lesser General Public License v3.0](LICENSE.txt)** (`LGPL-3.0`).
O valor aparece em `gradle.properties` (`mod_license`) e no `mods.toml` do jar.
