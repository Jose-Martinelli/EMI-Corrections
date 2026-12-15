# CurseForge — upload details

## Project

- **Name:** EMI Corrections
- **Summary (max 250 characters):** Client-side fixes for EMI's JEMI layer with JEI 15.x (missing API methods, null ingredients) and for emi_accelerator + C2ME crashes.
- **Suggested categories:** API and Library / Utility & QoL
- **License:** GNU LGPL 3.0
- **Icon:** `icon.png` (512×512)

## File

- **Jar:** `build/libs/emicorrections-1.0.3.jar` (build with `./gradlew build` using JDK 17 or 21)
- **Game version:** Minecraft 1.20.1
- **Mod loader:** Forge (NeoForge 1.20.1 also loads Forge 47.x mods — only tick it if tested)
- **Environment:** Client
- **Release type:** Release
- **Changelog:** the 1.0.3 section of `CHANGELOG.md`

### Relations

| Project | Type |
|---|---|
| EMI | Optional dependency |
| Just Enough Items (JEI) | Optional dependency |
| EMI Accelerator | Optional dependency |

## Description (paste into the CurseForge editor)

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
