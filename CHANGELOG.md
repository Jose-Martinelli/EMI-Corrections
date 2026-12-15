# Changelog

## 1.0.3

- **Novo:** null-guard em `JemiUtil.getStack` — plugins JEI que passam ingredientes nulos
  (ex.: TConstruct Entity Melting / Severing) não geram mais `NullPointerException` no JEMI.
- **Novo:** compatibilidade com **emi_accelerator** + **C2ME** — o bake do search do EMI roda na
  client thread, evitando `ThreadLocalRandom accessed from a different thread`.
- **Novo:** arquivo de configuração `config/emicorrections/emicorrections.txt`
  (`jemi.api`, `jemi.null_guard`, `accelerator.client_thread_bake`).
- Mixins só são aplicados se o mod alvo estiver instalado e a opção estiver ligada.

## 1.0.0

- Primeira versão: implementa via Mixin os métodos da API do JEI 15.x que faltam na camada
  JEMI do EMI 1.1.24 (`setPosition`, `setHoverPadding`, `setFluidRenderer`, widgets de texto e
  scroll), corrigindo os `AbstractMethodError` de mods como o Chipped.
