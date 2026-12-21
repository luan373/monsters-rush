# Fase 4 — Ondas variadas, novos monstros e barra de vida

## 1. Objetivo

Evoluir o sistema de ondas para que cada onda tenha uma **composição própria e progressiva** de monstros, adicionando três novos tipos (**Zumbi de Cristal**, **Esqueleto de Cristal** e **Vex de Cristal**) e uma **barra de vida visível sobre todos os monstros da onda**.

Antes desta fase existiam apenas dois monstros (Aranha e Creeper de Cristal), alternados de forma fixa (`index % 3`), sem indicação visual de vida. Agora a onda combina os cinco tipos conforme a fase da partida, e o jogador consegue ver a vida restante de cada monstro pelo nome acima dele.

## 2. Decisões confirmadas com o autor

- **Novos monstros:** *Zumbi, Esqueleto e Voador* — respectivamente tanque corpo a corpo, atirador à distância e voador que ignora barricadas.
- **Barra de vida:** *barra no nome* — usa a name tag vanilla com blocos coloridos (ex.: `██████░░░░ 12/20`), verde/amarelo/vermelho conforme a vida, sincronizada automaticamente em multiplayer, sem renderer customizado.

## 3. Escopo funcional

### 3.1 Composição das ondas

- Criar `MonsterType` (`SPIDER`, `CREEPER`, `ZOMBIE`, `SKELETON`, `VEX`) com onda de desbloqueio e peso base.
- `WaveLogic.waveComposition(int wave)` retorna uma lista determinística de monstros com exatamente `monsterCount(wave)` entradas, usando smooth weighted round-robin para intercalar os tipos.
- O total de monstros, o dano escalonado e as direções ativas continuam com as fórmulas existentes (`3 + 2 × onda`, teto de 40, +5% de dano por onda, direções desbloqueando nas ondas 1/3/5/7).
- Desbloqueio progressivo:

| Monstro | Desbloqueia na onda | Peso base | Comportamento |
| --- | --- | --- | --- |
| Aranha de Cristal | 1 | 40 | Rápida, corpo a corpo, escala paredes |
| Creeper de Cristal | 2 | 18 | Explode perto do Cristal, quebra barricadas |
| Zumbi de Cristal | 3 | 16 | Lento e tanque, mordida forte |
| Esqueleto de Cristal | 5 | 12 | Atira no Cristal a até 10 blocos |
| Vex de Cristal | 7 | 8 | Voa direto ao Cristal, ignora barricadas |

- Após desbloquear, o peso de cada tipo cresce +1 por onda, mantendo as ondas tardias variadas.
- A mensagem de início de onda mostra a quantidade e a composição (`§7Composição: ...`).

### 3.2 Novos monstros

- **`CrystalZombieEntity`** (`monstersrush:crystal_zombie`): estende `Zombie`, 40 de vida, velocidade 0.20, mordida de 8 de dano a cada 30 ticks. Não queima no sol, não vira Drowned e não congela; só persegue o Cristal.
- **`CrystalSkeletonEntity`** (`monstersrush:crystal_skeleton`): estende `Skeleton`, 20 de vida, velocidade 0.22, ataque à distância (alcance 10) de 4 de dano a cada 40 ticks, com som de disparo de arco e arco na mão. Não congela nem treme; só persegue o Cristal.
- **`CrystalVexEntity`** (`monstersrush:crystal_vex`): estende `Vex`, 12 de vida, ataque de 4 de dano a cada 20 ticks, voa até um ponto logo acima do Cristal usando `FlyToCrystalGoal` e `MoveControl` (sem pathfinding terrestre, portanto ignora barricadas). Fica com textura de carga quando está ao alcance.
- Os cinco monstros são registrados em `ModEntities` com atributos próprios e renderers próprios no client (`CrystalCreeperRenderer`, `CrystalZombieRenderer`, `CrystalSkeletonRenderer`, `CrystalVexRenderer`; a aranha usa `SpiderRenderer`).

### 3.3 Barra de vida no nome

- Lógica pura em `HealthBarLogic`: 10 segmentos (`█` cheios, `░` vazios), cor verde acima de 60% da vida, amarela acima de 30% e vermelha abaixo disso; qualquer monstro vivo mostra ao menos 1 segmento.
- `MonsterHealthBar.update(LivingEntity)` monta `Component` no formato `<cor>██████░░░░ §f<hp>/<max>` e aplica como nome customizado visível, só atualizando quando o texto muda.
- Chamada no spawn (`GameManager`) e a cada tick no servidor de cada monstro, garantindo que a barra acompanhe o dano e apareça igualmente para todos os jogadores.

## 4. Tarefas de implementação

1. **Configuração e lógica pura:** remover `CREEPER_EVERY`; adicionar pesos/desbloqueios e constantes de combate em `GameConfig`; criar `MonsterType`, `HealthBarLogic` e `WaveLogic.waveComposition`.
2. **Novos monstros:** criar `CrystalZombieEntity`, `CrystalSkeletonEntity`, `CrystalVexEntity` e `FlyToCrystalGoal`; registrar tipos e atributos em `ModEntities`.
3. **Barra de vida:** criar `MonsterHealthBar` e chamar `update` no spawn e no `tick` de todos os monstros.
4. **Integração com ondas:** `GameManager.startWave` usa `WaveLogic.waveComposition` e instancia o monstro correspondente; anúncio de composição.
5. **Client:** criar renderers de Zumbi, Esqueleto e Vex e registrá-los em `MonstersRushClient`; adicionar nomes em `pt_br.json` e `en_us.json`.
6. **Testes:** ampliar `WaveLogicTest` (tamanho da composição em ondas 0–50, desbloqueios progressivos, ondas tardias com todos os tipos, determinismo, pesos) e criar `HealthBarLogicTest` (segmentos e cores).
7. **Documentação:** criar este documento e atualizar `docs/README.md`.

## 5. Critérios de aceitação

- `./gradlew.bat build` conclui com sucesso e todos os testes passam.
- Onda 1 traz apenas aranhas; creepers entram na onda 2, zumbis na 3, esqueletos na 5 e vex na 7.
- Todos os monstros surgem com barra de vida visível acima da cabeça; a barra diminui e muda de cor conforme o dano.
- Zumbi, Esqueleto e Vex são registrados, spawnam, se movem até o Cristal, causam dano e são renderizados corretamente no client.
- O Esqueleto ataca à distância (parado a até 10 blocos) e o Vex sobrevoa barricadas.
- A composição anunciada no chat corresponde aos monstros efetivamente spawnados.

## 6. Testes manuais mínimos

1. Iniciar duas partidas e avançar pelas ondas 1, 2, 3, 5 e 7, conferindo a composição anunciada e os tipos spawnados.
2. Verificar que cada monstro mostra a barra de vida no nome, que ela encolhe ao receber dano e que a cor passa de verde para amarelo e vermelho.
3. Confirmar que Zumbi é mais lento/resistente, Esqueleto ataca de longe e Vex passa por cima de barricadas até o Cristal.
4. Testar em dois jogadores que a barra de vida e o dano ao Cristal aparecem de forma sincronizada.
5. Quebrar barricadas e confirmar que apenas o Vex (e o Creeper com explosão) consegue contornar a defesa; aranhas, zumbis e esqueletos seguem o caminho terrestre.

## 7. Fora do escopo da Fase 4

- Novos ataques dos monstros contra jogadores (todos continuam focados no Cristal).
- Projéteis visuais reais para o Esqueleto (o disparo aplica dano direto com som de arco).
- Balanceamento fino de pesos/vida/dano (valores iniciais ajustáveis em `GameConfig`).
- Barra de vida para o Cristal (já existe a mensagem ao clicar/chat) ou para barricadas.
- Mudanças no sistema de fases, loot ou proteção 7×7.
