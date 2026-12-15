# EMI Corrections

<p align="center">
  <img src="icon.png" alt="EMI Corrections" width="160" height="160">
</p>

A client-side **Forge 1.20.1** mod that fixes incompatibilities between EMI's **JEMI** layer
(EMI 1.1.24) and the **JEI 15.x** API (tested with 15.74.0.228).

## Overview

Mods such as **Chipped 3.0.7** call newer JEI methods (e.g.
`IRecipeSlotBuilder.setPosition(x, y, w, h, HorizontalAlignment, VerticalAlignment)`).
EMI displays JEI plugin recipes through JEMI, but its classes don't implement these
methods. Every such recipe fails with:

```
[EMI/]: Exception thrown adding adding JEI recipe
java.lang.AbstractMethodError: Receiver class dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder
does not define or inherit an implementation of ... setPosition(...)
```

This mod adds the missing implementations via Mixin, without modifying the EMI jar on disk.

## Project layout

```
src/main/java/com/toothifruti/emicorrections/
├── EmiCorrections.java              # @Mod entry point (Forge)
├── EmiCorrectionsMixinPlugin.java   # Applies a mixin only if its target class exists and its option is enabled
├── config/ModConfig.java            # Reads/writes config/emicorrections/emicorrections.txt
├── mixin/jemi/                      # Mixins into JEMI classes
├── mixin/accelerator/               # Mixin into emi_accelerator (bake on the client thread)
└── util/Placement.java              # Alignment math (same as JEI)

src/main/resources/
├── logo.png                         # Mod icon (Forge mod list)
├── emicorrections.mixins.json       # Mixin list + plugin
├── META-INF/mods.toml               # Mod metadata
└── pack.mcmeta

icon.png                             # Same icon (GitHub / README)
libs/                                # EMI/JEI/accelerator jars, compile-only (not versioned)
```

## Added methods (Mixin)

| EMI class | Methods |
|---|---|
| `JemiRecipeSlotBuilder` | `setPosition(6 args)`, `setHoverPadding` (no-op), `setFluidRenderer(..., TilingDirection)` |
| `JemiPlaceable` | `setPosition(6 args)` |
| `JemiTextWidget` | `setPosition` (2 and 6 args) → `ITextWidget`, `setTooltip(...)` (no-op) |
| `JemiScrollGridWidget` | `setPosition(6 args)`, `setScrollbarVisibility` (no-op), `setSlots` |
| `JemiScrollBoxWidget` | `setScrollbarVisibility` (no-op) |
| `JemiUtil` | `getStack(...)` — returns `EmiStack.EMPTY` when the type/ingredient is null (prevents NPEs from TConstruct etc.) |
| `EmiSearchDeferrer` (emi_accelerator) | search bake on the client thread (prevents C2ME's off-thread `ThreadLocalRandom` error) |

Alignment: `x = availableX + alignment.getXPos(availableWidth, width)` (same formula as JEI).

The API methods use `@Unique`: if a future EMI version implements a method itself, Mixin
discards our version. The plugin skips mixins whose target doesn't exist (EMI / accelerator
not installed) or whose option is set to `false` in the config.

## Configuration

File (created on first launch): `config/emicorrections/emicorrections.txt`

| Key | Default | Effect |
|---|---|---|
| `jemi.api` | `true` | JEI 15.x API mixins in JEMI |
| `jemi.null_guard` | `true` | Null guard in `JemiUtil.getStack` |
| `accelerator.client_thread_bake` | `true` | emi_accelerator bake on the client thread |

Restart the game after changing it. Accepted values: `true` / `false` (also `1`/`0`, `yes`/`no`).

### Not covered yet

`JemiTooltipBuilder`, several `JemiRecipeExtrasBuilder.add*` methods,
`JemiRecipeSlot(Drawable).getTagKey` / ingredients.
If one of these shows up as an `AbstractMethodError` in the log, the same mixin pattern applies.

## Requirements

- **JDK 17 or 21** to run Gradle 8.8 (Java 22+ is not supported; e.g. `JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew build`). The code compiles with a Java 17 toolchain.
- Forge MDK / Gradle Wrapper (already included: `./gradlew`)
- EMI, JEI and emi_accelerator jars in `libs/` — see [libs/README.md](libs/README.md)

## Building (release)

```bash
# 1. Put the jars in libs/ (names in gradle.properties: emi_jar, jei_jar, emi_accelerator_jar)
# 2. Build
./gradlew build
```

Output: `build/libs/emicorrections-<mod_version>.jar` (e.g. `emicorrections-1.0.3.jar`)

Copy the jar into the `mods` folder of a Forge 1.20.1 instance (client). The mod uses
`displayTest="IGNORE_ALL_VERSION"` — the server doesn't need it.

## Development

```bash
./gradlew runClient   # client with mixins loaded
./gradlew clean build
```

Versions and jar names: edit `gradle.properties` (`minecraft_version`, `forge_version`,
`mod_version`, `emi_jar`, `jei_jar`, `emi_accelerator_jar`). There are no sensitive environment
variables — this mod uses no API keys or `.env`.

## Checking that it works

In the instance's `latest.log`, look for:

```
[EMI Corrections/]: Fix applied to dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder
```

and check that the `Exception thrown adding adding JEI recipe` lines are gone.

## License

This project is licensed under the **[GNU Lesser General Public License v3.0](LICENSE.txt)** (`LGPL-3.0`).
The value is set in `gradle.properties` (`mod_license`) and appears in the jar's `mods.toml`.
