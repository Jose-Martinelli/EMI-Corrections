# Changelog

## 1.0.3

- **New:** null guard in `JemiUtil.getStack` — JEI plugins that pass null ingredients
  (e.g. TConstruct Entity Melting / Severing) no longer cause a `NullPointerException` in JEMI.
- **New:** **emi_accelerator** + **C2ME** compatibility — the EMI search bake now runs on the
  client thread, avoiding `ThreadLocalRandom accessed from a different thread`.
- **New:** config file `config/emicorrections/emicorrections.txt`
  (`jemi.api`, `jemi.null_guard`, `accelerator.client_thread_bake`).
- Mixins are only applied when the target mod is installed and the option is enabled.
- Log messages and config comments are now in English.

## 1.0.0

- First release: adds via Mixin the JEI 15.x API methods missing from EMI 1.1.24's JEMI layer
  (`setPosition`, `setHoverPadding`, `setFluidRenderer`, text and scroll widgets), fixing the
  `AbstractMethodError`s from mods such as Chipped.
