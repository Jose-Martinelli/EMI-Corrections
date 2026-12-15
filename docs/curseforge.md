# CurseForge — dados para o upload

## Projeto

- **Nome:** EMI Corrections
- **Resumo (até 250 caracteres):** Client-side fixes for EMI's JEMI layer with JEI 15.x (missing API methods, null ingredients) and for emi_accelerator + C2ME crashes.
- **Categorias sugeridas:** API and Library / Utility & QoL
- **Licença:** GNU LGPL 3.0
- **Ícone:** `icon.png` (512×512)

## Arquivo

- **Jar:** `build/libs/emicorrections-1.0.3.jar` (gere com `./gradlew build` usando JDK 17 ou 21)
- **Game version:** Minecraft 1.20.1
- **Mod loader:** Forge (o NeoForge 1.20.1 também carrega mods Forge 47.x — marque só se testar)
- **Environment:** Client
- **Release type:** Release
- **Changelog:** seção 1.0.3 de `CHANGELOG.md`

### Relações

| Projeto | Tipo |
|---|---|
| EMI | Optional dependency |
| Just Enough Items (JEI) | Optional dependency |
| EMI Accelerator | Optional dependency |

## Descrição (cole no editor do CurseForge)

**EMI Corrections** is a small client-side Forge 1.20.1 mod that patches compatibility
problems between **EMI** (its JEMI layer, which shows JEI plugin recipes) and newer
**JEI 15.x** APIs — no files of EMI are modified, everything is done with Mixins.

### What it fixes

- **`AbstractMethodError` in JEMI** — mods such as *Chipped* call newer JEI methods
  (`IRecipeSlotBuilder.setPosition(..., HorizontalAlignment, VerticalAlignment)`,
  `setHoverPadding`, `setFluidRenderer(..., TilingDirection)`, text/scroll widget methods)
  that EMI 1.1.24 does not implement, so their recipes fail to load. This mod adds them.
- **`NullPointerException` in `JemiUtil.getStack`** — some JEI plugins (e.g. Tinkers'
  Construct entity melting/severing) pass null ingredients; they now become empty stacks.
- **emi_accelerator + C2ME crash** — the deferred EMI search bake ran off-thread and
  triggered `ThreadLocalRandom accessed from a different thread`; it now runs on the
  client thread.

### Configuration

`config/emicorrections/emicorrections.txt` (created on first launch; restart after editing):

| Key | Default | Effect |
|---|---|---|
| `jemi.api` | `true` | Missing JEI 15.x API methods in JEMI |
| `jemi.null_guard` | `true` | Null guard in `JemiUtil.getStack` |
| `accelerator.client_thread_bake` | `true` | emi_accelerator bake on the client thread |

### Notes

- Client-only: servers don't need it.
- Safe to install without EMI / JEI / emi_accelerator — each fix is skipped when its target
  mod is missing.
- If a future EMI version implements one of these methods itself, EMI's version wins.
- Tested with EMI 1.1.24, JEI 15.74.0.228 and emi_accelerator 1.0.1.

License: LGPL-3.0.
