# Fase 1 — Planejamento técnico do mod

## 1. Visão geral

Desenvolver um mod para **Minecraft Java**, usando **Fabric**, que ofereça um modo cooperativo de defesa por ondas, inspirado em *tower defense* e *Zerg Rush*.

Os jogadores entram em uma sala/arena previamente preparada, constroem barricadas e tentam proteger um Cristal pelo maior tempo possível. Os monstros atacam em ondas progressivamente mais difíceis e têm como objetivo central destruir o Cristal.

Este documento descreve o escopo inicial e serve como especificação para a implementação da primeira fase. A versão exata do Minecraft e do Fabric deve ser a **versão estável mais recente disponível quando o projeto for configurado**; confirmar a compatibilidade entre Minecraft, Fabric Loader, Fabric API e ferramentas de build nesse momento.

## 2. Objetivo e condição de derrota

- O objetivo da partida é **sobreviver pelo maior tempo possível**.
- Existe um Cristal em uma posição fixa e pré-definida na arena.
- O Cristal tem uma quantidade de vida.
- Os monstros devem buscar o Cristal e tentar destruí-lo.
- Quando a vida do Cristal chegar a zero, a partida termina.
- A partida deve registrar, no mínimo, a onda alcançada e/ou o tempo sobrevivido para comunicar o resultado aos jogadores.

Não há, no escopo inicial, uma condição de vitória por completar um número fixo de ondas: a progressão é contínua, até a destruição do Cristal.

## 3. Sala e início da partida

- A partida ocorre em uma **sala/arena preparada previamente**. O escopo inicial não prevê geração automática de arena.
- O Cristal permanece em um local fixo e pré-definido dentro da sala.
- Os jogadores podem entrar na sala e preparar a defesa antes de iniciar.
- Um botão dentro da sala inicia a partida.
- A ativação do botão deve iniciar uma única partida, sem criar partidas duplicadas caso seja acionado repetidamente.
- Os pontos de surgimento dos monstros ficam associados à arena e distribuídos ao redor da área defendida. O método concreto de registrar esses pontos pode ser definido na implementação (por exemplo, blocos de marcação ou configuração administrativa), sem alterar a regra de sala pré-preparada.

## 4. Ciclo de jogo

1. **Preparação:** jogadores organizam a sala e constroem barricadas. Há um período de preparação antes do início dos ataques e pausas entre ondas para reforçar a defesa.
2. **Aviso:** os jogadores recebem uma indicação de que a próxima onda está para começar.
3. **Ataque:** monstros surgem nos pontos ativos e avançam contra o Cristal.
4. **Escalada:** ondas sucessivas aumentam o desafio.
5. **Fim:** quando o Cristal é destruído, a partida termina e o resultado é informado.

Os tempos de preparação, duração dos intervalos e regras numéricas de escalada devem ser configuráveis ou definidos durante a implementação, evitando valores rígidos espalhados pelo código.

## 5. Progressão das direções de ataque

A pressão deve crescer gradualmente em relação à quantidade e às direções dos ataques:

- **Início da partida:** os monstros atacam a partir de um único lado da arena.
- **Progressão intermediária:** novos lados/pontos de surgimento são ativados ao longo das ondas.
- **Fase avançada:** ataques podem vir de todos os lados, forçando os jogadores a dividir a atenção e proteger toda a área ao redor do Cristal.

A regra de ativação deve ser determinística e compreensível para os jogadores; a onda em que cada nova direção entra pode ser balanceada posteriormente.

## 6. Construção e blocos

- Inicialmente, os jogadores constroem barricadas usando **blocos comuns do Minecraft**.
- As barricadas são destrutíveis: não devem funcionar como proteção indestrutível imposta pelo mod.
- Em uma etapa futura, poderão ser definidos blocos com níveis diferentes de resistência.
- Blocos mais resistentes deverão suportar melhor os ataques e/ou explosões do que blocos frágeis.
- Balanceamento detalhado de resistência, dano por bloco e materiais especiais fica fora do escopo inicial.

## 7. Monstros e comportamento

### Regra comum

- Todos os monstros têm como objetivo central chegar ao Cristal e destruí-lo.
- Os monstros devem procurar uma rota até o Cristal, preferindo um caminho curto/viável.
- Se as barricadas impedirem a passagem, o comportamento deverá permitir que os monstros pressionem a defesa em vez de simplesmente ignorar o objetivo. O modo exato de abrir caminho pode variar por tipo de monstro.
- Cada tipo de monstro poderá possuir uma habilidade que aumente a dificuldade para os jogadores, mas sua função principal continua sendo ameaçar o Cristal.

### Creeper

- O Creeper pode explodir e destruir blocos, abrindo brechas nas barricadas.
- A resistência do bloco deve influenciar o quanto a explosão consegue danificar/destruir a defesa.
- A interação com explosões não deve contradizer a regra de resistência que poderá ser adicionada em fase futura.

### Aranha

- A aranha pode escalar paredes.
- Portanto, paredes altas não devem ser uma defesa absoluta contra aranhas; elas podem superar a barricada e continuar avançando em direção ao Cristal.

Novos tipos de monstros e habilidades poderão ser adicionados posteriormente. O MVP não precisa implementar todas as criaturas ou habilidades possíveis.

## 8. Multiplayer e estado da partida

O projeto deve considerar desde o início tanto **single-player quanto multiplayer cooperativo**.

- O estado da partida deve ser controlado de forma consistente pelo servidor.
- Início/fim, onda atual, vida do Cristal, avisos, direções ativas de ataque e resultado precisam ser sincronizados para os jogadores participantes.
- A ativação do botão e a criação de ondas devem evitar duplicação em multiplayer.
- O comportamento deve continuar funcional quando houver somente um jogador.

## 9. Escopo da primeira versão jogável

Priorizar um MVP que prove o ciclo principal:

1. Compatibilidade com a versão estável mais recente do Minecraft Java e Fabric na data de configuração.
2. Entrada em uma sala/arena previamente preparada.
3. Um Cristal fixo com vida.
4. Um botão para iniciar a partida.
5. Período de preparação e intervalos entre ondas.
6. Ondas contínuas, com dificuldade crescente.
7. Ataques iniciando de um lado e incorporando gradualmente os demais até poderem vir de todos os lados.
8. Monstros com o Cristal como objetivo.
9. Creepers capazes de abrir brechas por explosão.
10. Aranhas capazes de escalar paredes.
11. Fim da partida quando o Cristal perde toda a vida.
12. Aviso do resultado, incluindo onda alcançada e/ou tempo sobrevivido.
13. Funcionamento em single-player e coop.

Implementar primeiro uma quantidade pequena de tipos de monstros e uma regra simples de escalada. O sistema deve permitir expansão posterior sem exigir que todos os inimigos e balanceamentos estejam prontos no MVP.

## 10. Fora do escopo inicial

Deixar para fases posteriores:

- Seleção de níveis de dificuldade.
- Itens, equipamentos ou recursos iniciais específicos.
- Tipos especiais de blocos com resistências configuráveis e sistema completo de durabilidade.
- Grande variedade de monstros, chefes e habilidades.
- Balanceamento final de ondas, tempos, vida do Cristal e dano.
- Criação ou geração automática de arenas.
- Sistema avançado de placar, persistência de recordes ou recompensas.

## 11. Critérios de aceitação do MVP

- Um jogador ou grupo consegue entrar em uma arena preparada e iniciar a partida pelo botão.
- A partida não inicia ondas duplicadas por acionamentos repetidos.
- Os jogadores recebem o período de preparação e avisos entre ondas.
- A primeira onda ataca de um lado, e novas direções aparecem com a progressão.
- Os monstros tentam alcançar o Cristal, em vez de terem um alvo sem relação com a defesa.
- Creepers podem danificar a construção com explosões; aranhas podem escalar paredes.
- A vida do Cristal diminui como resultado dos ataques, e sua destruição encerra a partida.
- Os jogadores são informados da onda alcançada e/ou do tempo sobrevivido.
- O comportamento e o estado da partida são coerentes em single-player e coop.

## 12. Decisões técnicas ainda abertas

Podem ser decididas durante a implementação, sem alterar o conceito:

- Como identificar/configurar o Cristal e os pontos de surgimento na arena.
- Como o botão identifica a arena à qual pertence.
- Valores iniciais de vida, tempos e quantidade de monstros por onda.
- Fórmula de escalada e ondas em que novas direções são ativadas.
- Como representar visualmente o Cristal e a sua vida.
- Como lidar com jogadores que entram ou saem durante uma partida.
- Persistência do estado e recuperação após reinício do servidor.

## 13. Referência de versões

Antes de criar o projeto, verificar as versões estáveis atuais e compatíveis de:

- Minecraft Java Edition;
- Fabric Loader;
- Fabric API;
- JDK e ferramenta de build exigidos pela versão escolhida.

Usar as versões estáveis compatíveis entre si, evitando snapshots e versões experimentais, salvo decisão explícita posterior.
