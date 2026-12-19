# Fase 3 — Cristal no chão, loot, ícones, caminho dos monstros e proteção 7×7

## 1. Objetivo

Evoluir o MVP para que a montagem da arena e a defesa do Cristal sejam viáveis **fora do modo criativo**, com aparência adequada e uma zona protegida ao redor do Cristal:

1. **Obtenção sem criativo:** o Cristal (e o Botão) passam a ser obtidos por loot de baús vanilla **e** por um baú próprio na arena — não apenas pela aba criativa.
2. **Ícones corretos:** o Cristal deve parecer um cristal e o Botão deve parecer um botão (hoje aparecem como cubos genéricos).
3. **Cristal no chão + caminho:** o Cristal fica posicionado no chão e os monstros têm caminho garantido até ele.
4. **Proteção 7×7:** os blocos num raio de 7×7 no chão, centrado no Cristal, não podem ser destruídos (por jogadores).

## 2. Decisões confirmadas com o autor

- **Obtenção:** *Ambos* — loot vanilla **e** baú próprio na arena contendo o Cristal.
- **Proteção:** *7×7 no chão, apenas contra quebra por jogadores*; os monstros continuam passando por cima (sem restrição de movimento).
- **Caminho dos monstros:** garantir *pathfinding até o Cristal*, sem mudança estrutural da arena.

## 3. Diagnóstico do estado atual

| Requisito | Situação atual |
| --- | --- |
| Obtenção sem criativo | `CRYSTAL_ITEM` e `START_BUTTON_ITEM` só entram na aba *Blocos de Construção* (`CreativeModeTabEvents` em `MonstersRush`). Não há nenhuma tabela de loot nem baú próprio. |
| Ícones/modelos | `models/block/crystal.json` usa `minecraft:block/amethyst_block`; `start_button.json` usa `minecraft:block/redstone_block`; ambos `cube_all`. Resultado: cubos genéricos, sem cara de cristal/botão. |
| Caminho dos monstros | `MoveToCrystalGoal` já usa `getNavigation().moveTo()` com recálculo a cada ~20 ticks; mas mira o **centro do bloco sólido** do Cristal (`crystalPos + 0.5`), o que pode dificultar a chegada. |
| Proteção | Só o Cristal é indestrutível (`strength(-1.0f, 3600000.0f)` em `ModBlocks`). Os blocos ao redor são quebráveis; **não existe zona 7×7**. |
| Arena | Não há geração automática de arena (fora do escopo das fases anteriores); o baú próprio será um bloco colocado manualmente pelo criador do mapa. |

## 4. Escopo funcional

### 4.1 Obtenção fora do criativo (loot vanilla + baú de arena)

- **Loot vanilla:** injetar o item do Cristal e o item do Botão em tabelas de loot de baús vanilla (masmorras, minas abandonadas, templos, fortalezas, vilas etc.), com peso baixo, para que sejam encontráveis no survival sem virar algo trivial.
- **Baú próprio na arena:** um bloco novo tipo baú (`monstersrush:arena_chest`) que, ao ser aberto pela primeira vez, é preenchido com o item do Cristal (e o do Botão) a partir de uma tabela de loot própria. O criador do mapa coloca esse baú na arena no modo criativo; os jogadores abrem e resgatam o item no survival.
- O item do Cristal continua disponível na aba criativa (fluxo atual preservado).

### 4.2 Ícones e modelos

- Criar texturas próprias: `assets/monstersrush/textures/block/crystal.png` (aparência de cristal/gema, aproveitando o `lightLevel(12)` existente) e `assets/monstersrush/textures/block/start_button.png` (aparência de botão).
- Manter o Cristal como cubo sólido (`cube_all`) para preservar colisão e pathfinding, trocando apenas a textura. (Alternativa futura: modelo `cross` de cristal, que exigiria rever colisão/pathfinding.)
- Atualizar os modelos de bloco para apontar às novas texturas; os modelos de item já herdam dos blocos, então os ícones passam a aparecer corretamente.
- Validar no jogo que os itens renderizam no inventário (sem "textura faltando").

### 4.3 Caminho dos monstros até o Cristal

- Ajustar `MoveToCrystalGoal` para mirar uma **posição alcançável** (bloco adjacente/topo do Cristal), em vez do centro interno do bloco sólido.
- Manter o recálculo periódico (~20 ticks) e a lógica de ataque por alcance já existentes.
- Creepers continuam acendendo o pavio no alcance; aranhas continuam escalando (comportamento vanilla).
- A zona protegida (4.4) não bloqueia movimento — apenas quebra —, então os monstros passam por cima normalmente.

### 4.4 Proteção 7×7 no chão

- Área protegida: quadrado horizontal 7×7 centrado no Cristal (±3 em X e ±3 em Z), **no mesmo Y do Cristal** (a camada do chão). Blocos acima (barricadas) permanecem quebráveis.
- Blocos dentro dessa área não podem ser **quebrados por jogadores** (survival/adventure). Explosões e outras formas de destruição ficam fora desta etapa (ver §8).
- A proteção vale para qualquer Cristal colocado, independente de haver partida em andamento.
- O Cristal em si já é indestrutível; a zona protege os blocos ao redor.

## 5. Tarefas de implementação

1. **Loot vanilla:** registrar um listener `LootTableEvents.MODIFY` (Fabric API; confirmar pacote `net.fabricmc.fabric.api.loot.v3.LootTableEvents` para a versão 26.4) que adiciona `LootItem` do Cristal e do Botão a um conjunto de baús vanilla (`simple_dungeon`, `abandoned_mineshaft`, `desert_pyramid`, `jungle_temple`, `stronghold_corridor`, `stronghold_crossing`, `woodland_mansion`, `village/village_temple`, `village/village_armorer`, `ancient_city`), com peso baixo e quantidade 1.
2. **Baú de arena:** criar `ArenaChestBlock` (+ item + `ArenaChestBlockEntity` estendendo `ChestBlockEntity`), com tabela de loot `data/monstersrush/loot_tables/chests/arena_chest.json` contendo 1 Cristal (e 1 Botão). Preencher o inventário na primeira abertura via `LootTable`. Registrar em `ModBlocks`/`ModBlockEntities`, adicionar modelo/textura, ao criativo e às entradas de lang (`pt_br` e `en_us`).
3. **Ícones/modelos:** criar `textures/block/crystal.png` e `textures/block/start_button.png`; atualizar `models/block/crystal.json` e `models/block/start_button.json` para usar as novas texturas.
4. **Caminho:** refinar `MoveToCrystalGoal` para mirar posição alcançável adjacente ao Cristal; manter recálculo e ataque por alcance.
5. **Proteção:** adicionar `GameConfig.PROTECTED_ZONE_RADIUS = 3`; criar classe pura `game/logic/ProtectionZone` com `isProtected(BlockPos crystal, BlockPos pos)` (`|dx| <= 3 && |dz| <= 3 && dy == 0`); registrar handler em `PlayerBlockBreakEvents.BEFORE` que cancela a quebra e avisa o jogador quando o bloco está na zona (varredura ±3 em X/Z no mesmo Y procurando `ModBlocks.CRYSTAL`).
6. **Testes unitários:** adicionar `ProtectionZoneTest` cobrindo dentro da zona, borda, diagonal, fora do raio e Y diferente.
7. **Documentação:** atualizar `docs/README.md` ("Como jogar" e "Requisitos") para refletir a obtenção por loot/baú e a zona protegida.

## 6. Critérios de aceitação

- `./gradlew.bat build` conclui com sucesso; testes novos passam.
- O item do Cristal e o do Botão aparecem em baús vanilla (loot) no survival.
- O baú de arena, ao ser aberto, entrega o item do Cristal (e do Botão) sem depender de criativo.
- O Cristal renderiza como cristal e o Botão como botão, com ícone visível no inventário.
- O Cristal pode ser colocado no chão e os monstros conseguem alcançá-lo (creepers explodem perto; aranhas escalam).
- Jogadores em survival/adventure não conseguem quebrar blocos na zona 7×7 no chão ao redor do Cristal (recebem aviso); blocos fora da zona e acima do chão continuam quebráveis.
- A proteção não impede a movimentação dos monstros.

## 7. Testes manuais mínimos

1. No survival, abrir baús vanilla até obter um Cristal/Botão via loot.
2. Colocar o baú de arena, abri-lo e retirar o Cristal.
3. Posicionar o Cristal no chão e conferir o ícone/aparência de cristal e de botão.
4. Construir barricadas, iniciar a partida e confirmar que os monstros alcançam o Cristal.
5. Tentar quebrar um bloco do chão dentro do raio 7×7 (deve ser negado com aviso), um bloco fora (deve quebrar) e um bloco acima do chão (barricada, deve quebrar).
6. Repetir os passos 4–5 com dois jogadores e confirmar estado/mensagens coerentes.

## 8. Fora do escopo da Fase 3

- Bloquear **explosões**/creepers de destruir os blocos da zona (esta fase bloqueia apenas quebra por jogadores).
- Proteção em altura (coluna ou cubo 7×7×7) — só a camada do chão.
- Geração automática de arena/baú.
- Modelo `cross` de cristal (exigiria revisão de colisão/pathfinding).
- Balanceamento de peso/raridade do loot (valores iniciais apenas).

## 9. Pontos em aberto

- **Criativo e proteção:** definido — jogadores em criativo ignoram a proteção (é o modo de setup do mapa); apenas survival/adventure são impedidos.
- **Pacote exato do `LootTableEvents`:** confirmar (`v2`/`v3`) conforme a Fabric API 0.169.5+26.4.1 durante a implementação.
