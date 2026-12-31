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

1. Coloque **um único Cristal** e um **Botão de Início** a até 64 blocos de distância. Se houver zero ou mais de um Cristal no raio, o botão recusa a ativação com uma mensagem de erro.
2. Construa barricadas ao redor do Cristal.
3. Pressione o botão para começar a onda 1. O Cristal começa sempre com a vida cheia.
4. Sobreviva o máximo que conseguir — as ondas ficam mais fortes, atacam por mais lados e misturam novos monstros.
5. Clique com o botão direito no **Cristal** a qualquer momento para ver a vida atual e o estado da partida.

### Monstros e ondas

Cada onda tem uma composição própria, anunciada no chat ao começar. Os tipos são desbloqueados progressivamente conforme você avança:

| Monstro | Surge na onda | Comportamento |
| --- | --- | --- |
| **Aranha de Cristal** | 1 | Rápida, ataca corpo a corpo e escala paredes. |
| **Creeper de Cristal** | 2 | Explode perto do Cristal e pode quebrar barricadas. |
| **Zumbi de Cristal** | 3 | Lento e resistente, com mordida forte. |
| **Esqueleto de Cristal** | 5 | Atira no Cristal à distância (até 10 blocos). |
| **Vex de Cristal** | 7 | Voa direto para o Cristal, ignorando barricadas. |

Todos os monstros da onda exibem uma **barra de vida no nome** (por exemplo `██████░░░░ 12/20`), que fica verde, amarela ou vermelha conforme a vida restante. A composição completa das ondas está detalhada em [fase-4-ondas-e-novos-monstros.md](fase-4-ondas-e-novos-monstros.md).

### Obtendo o Cristal e o Botão

- **Criativo:** ambos estão na aba *Building Blocks* do inventário, junto com o **Baú da Arena**.
- **Sobrevivência/Aventura:** encontre-os como saque em baús de masmorras, templos e outros tesouros (loot vanilla), ou coloque um **Baú da Arena** no chão — ele nasce com 1 Cristal + 1 Botão de Início dentro, prontos para resgatar.

### Zona de proteção do Cristal

O Cristal cria uma **zona de proteção de 7×7 blocos no chão** ao redor dele (mesma altura). Jogadores em Sobrevivência ou Aventura **não conseguem quebrar** esses blocos; no Criativo a proteção é ignorada. Monstros passam por cima normalmente e seguem **pathfinding** até o Cristal.

## Contribuindo

Este repositório tem barreiras para evitar código quebrado e commits diretos na `main`:

- **CI (GitHub Actions):** todo push/PR roda `./gradlew build`. Não dá para mesclar na `main` sem o build passar.
- **Branch `main` protegida:** mudanças entram por *Pull Request*, não por push direto.
- **Hook de pré-commit:** recusa commits feitos direto na `main`/`master` e roda o build antes de cada commit.
- **Hook de pré-push:** recusa `git push` direto para a `main`/`master`.

> Fluxo esperado: crie uma branch de feature, commite nela e abra um Pull Request. Veja [CONTRIBUTING.md](CONTRIBUTING.md).

### Ativar os hooks localmente

```bash
git config core.hooksPath .githooks
```

Para pular os hooks em uma operação pontual: `git commit --no-verify` ou `git push --no-verify`.
