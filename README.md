# Monsters Rush

Mod cooperativo estilo *tower defense* para Minecraft (Fabric). Jogadores entram numa arena, constroem barricadas e defendem um **Cristal** de ondas infinitas de monstros. A partida termina quando o Cristal é destruído.

## Requisitos

- Minecraft 26.4
- Fabric Loader >= 0.20.1
- Fabric API 0.169.4+26.4
- Java 25

## Compilar

```bash
./gradlew build      # Linux / macOS
gradlew.bat build    # Windows
```

O jar fica em `build/libs/monsters-rush-1.0.0.jar`.

## Instalar

Copie `build/libs/monsters-rush-1.0.0.jar` para a pasta `mods` do seu launcher Fabric (junto com a Fabric API).

## Como jogar

1. (Criativo) Coloque um **Cristal** e um **Botão de Início** a até 64 blocos de distância.
2. Construa barricadas ao redor do Cristal.
3. Pressione o botão para começar a onda 1.
4. Sobreviva o máximo que conseguir — as ondas ficam mais fortes e atacam por mais lados.

## Contribuindo

Este repositório tem barreiras para evitar código quebrado:

- **CI (GitHub Actions):** todo push/PR roda `./gradlew build`. Não dá para mesclar na `main` sem o build passar.
- **Branch `main` protegida:** mudanças entram por *Pull Request*, não por push direto.
- **Hook de pré-commit:** roda o build antes de cada commit.

### Ativar o hook localmente

```bash
git config core.hooksPath .githooks
```

Para pular o hook em um commit pontual: `git commit --no-verify`.
