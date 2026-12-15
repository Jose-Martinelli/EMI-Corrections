# Dependências de compilação

Coloque aqui os jars do EMI e do JEI usados só em `compileOnly`.
Eles **não** entram no jar do mod e **não** devem ser commitados (ver `.gitignore`).

Nomes esperados (definidos em `gradle.properties`):

| Arquivo | Origem típica |
|---|---|
| `emi-1.1.24+1.20.1+forge.jar` | pasta `mods` da instância Forge 1.20.1 |
| `jei-1.20.1-forge-15.74.0.228.jar` | pasta `mods` da instância Forge 1.20.1 |
| `emi_accelerator-1.0.1.jar` | pasta `mods` (opcional; só se for compilar o mixin do accelerator) |

Se os nomes dos jars forem outros, atualize `emi_jar`, `jei_jar` e `emi_accelerator_jar` em `gradle.properties`.
