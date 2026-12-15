# Compile dependencies

Put the EMI and JEI jars used only as `compileOnly` here.
They are **not** bundled into the mod jar and must **not** be committed (see `.gitignore`).

Expected file names (set in `gradle.properties`):

| File | Usual source |
|---|---|
| `emi-1.1.24+1.20.1+forge.jar` | `mods` folder of a Forge 1.20.1 instance |
| `jei-1.20.1-forge-15.74.0.228.jar` | `mods` folder of a Forge 1.20.1 instance |
| `emi_accelerator-1.0.1.jar` | `mods` folder (optional; only needed to compile the accelerator mixin) |

If your jars have different names, update `emi_jar`, `jei_jar` and `emi_accelerator_jar` in `gradle.properties`.
