# Fase 2 — Consolidar o MVP jogável

## 1. Objetivo

Partir da implementação existente e torná-la confiável para uma partida completa: configurar a arena, iniciar pelo botão, proteger o Cristal durante ondas progressivas e encerrar corretamente quando ele for destruído.

Esta fase prioriza correção do ciclo de jogo, vínculo correto entre arena/Cristal/dimensão, feedback aos jogadores e testes. **Não** inclui seleção de dificuldade, itens iniciais, economia, blocos especiais resistentes ou geração automática de arenas.

## 2. Diagnóstico da implementação atual

O projeto já contém os componentes principais do MVP:

- blocos do Cristal e do botão de início;
- entidade de bloco para armazenar a vida do Cristal;
- gerenciador server-authoritative com preparação, ondas, intervalos e encerramento;
- entidades customizadas de Creeper e aranha, com objetivo no Cristal;
- escalada das direções, quantidade de monstros, mensagens e configuração centralizada.

O build atual foi verificado com `./gradlew.bat build` e terminou com **BUILD SUCCESSFUL**. Ainda não há testes automatizados (`test` e `compileTestJava` aparecem como `NO-SOURCE`), então o sucesso do build confirma compilação, não o funcionamento dentro do jogo.

Pontos identificados que devem ser tratados nesta fase:

1. **Vida do Cristal não é reiniciada ao iniciar outra partida.** Após uma derrota, a vida permanece em zero; `startGame` aceita uma nova partida, mas não restaura a vida.
2. **A partida perde a dimensão do Cristal.** `GameManager` recebe apenas `BlockPos` e usa `server.overworld()` para procurar o bloco e gerar monstros. Um botão em outra dimensão pode iniciar uma partida cujas entidades e dano são processados no mundo errado.
3. **Seleção ambígua do Cristal.** O botão retorna o primeiro Cristal encontrado em uma busca cúbica de até 64 blocos, não necessariamente o mais próximo nem o Cristal pretendido para aquela arena.
4. **Local de surgimento não é validado suficientemente.** Os pontos são calculados por distância em relação ao Cristal, sem configuração explícita por arena e sem confirmação de que o local está adequado e carregado para a entidade.
5. **Dano do Creeper pode ser atribuído sem confirmar a explosão.** A lógica considera a remoção de um Creeper já aceso como explosão; ser morto/removido depois de aceso não prova que explodiu.
6. **A vida não tem feedback persistente/visível dedicado.** O valor fica no servidor e há uma mensagem quando sofre dano, mas falta uma representação clara do estado atual do Cristal para jogadores que entram ou não viram a mensagem.
7. **Não há cobertura de comportamento em jogo.** Multiplayer, repetição de partida, progressão direcional, destruição de blocos e morte do Cristal ainda precisam de validação prática.

## 3. Escopo funcional

### 3.1 Estado e ciclo da partida

- Manter uma única fonte server-authoritative para o estado da partida.
- Preservar as fases `IDLE`, `PREPARING`, `WAVE_ACTIVE`, `INTERMISSION` e `ENDED`, ou substituí-las apenas se a implementação justificar a mudança.
- Impedir início duplicado por acionamentos repetidos do botão.
- Garantir transições corretas: preparação → onda → intervalo → próxima onda → fim.
- A partida deve avançar e encerrar mesmo em servidor dedicado, sem depender de código client-side.
- Ao terminar, remover ou neutralizar os monstros associados à partida, sem afetar entidades que não pertençam a ela.

### 3.2 Arena, dimensão e Cristal

- A partida deve manter a dimensão e a posição do Cristal, não somente as coordenadas.
- Geração de monstros, busca do Block Entity e aplicação de dano devem acontecer na dimensão da arena.
- O botão deve resolver um Cristal de forma previsível. Na configuração inicial, escolher o Cristal válido mais próximo dentro do alcance ou rejeitar a ativação se houver mais de um candidato ambíguo.
- Ao iniciar, validar que o bloco ainda é um Cristal e que seu Block Entity está disponível.
- A posição do Cristal e a arena ficam fixas durante a partida.
- Se a arena/Cristal for removido ou ficar inválido durante a partida, encerrar com mensagem administrativa clara, em vez de manter uma partida inconsistente.

**Limite desta fase:** uma partida global por servidor é suficiente para o MVP. Várias arenas simultâneas não são requisito; não introduzir suporte multi-arena sem necessidade.

### 3.3 Reinício e vida do Cristal

- Definir explicitamente quando a vida é restaurada. Para o MVP, restaurar para a vida máxima ao iniciar uma nova partida.
- Manter a vida limitada ao intervalo de zero até o máximo.
- Ao receber dano, atualizar o estado do Block Entity e notificar todos os jogadores participantes/servidor de modo consistente.
- Exibir vida atual e máxima em feedback fácil de consultar durante a partida; selecionar a solução mais simples compatível com a versão do Minecraft (por exemplo, mensagem de ação e/ou interação com o Cristal).
- Ao chegar a zero, encerrar uma única vez e apresentar onda alcançada e tempo sobrevivido.

### 3.4 Ondas e surgimento

- Manter a primeira direção de ataque única e desbloquear novas direções progressivamente até as quatro.
- Manter quantidade e escalada centralizadas em configuração; evitar valores numéricos de balanceamento espalhados pelo código.
- Confirmar que a lista de direções ativas nunca fica vazia para ondas válidas.
- Validar os locais calculados de surgimento e evitar entidades dentro de blocos sólidos, em posições perigosas ou empilhadas no mesmo ponto.
- Se não houver posição adequada, usar tentativas limitadas e registrar/avisar o problema, sem travar o tick do servidor.
- Contabilizar somente monstros criados com sucesso. Não deixar uma onda ativa indefinidamente por causa de uma entidade que não foi adicionada ao mundo.
- A quantidade pode ser gerada de uma vez no MVP; surgimento escalonado ao longo do tempo é opcional e não deve atrasar as correções centrais.

### 3.5 Comportamento dos monstros

- Ambos os tipos devem ignorar jogadores como objetivo primário e perseguir o Cristal.
- Recalcular rota de modo eficiente e continuar tentando avançar quando barricadas bloquearem o caminho.
- Aranhas devem conseguir escalar paredes e atacar o Cristal ao alcançarem seu alcance.
- Creepers devem explodir perto do Cristal ou da defesa, danificando barricadas conforme o comportamento vanilla.
- Aplicar dano ao Cristal por explosão somente quando a explosão realmente ocorrer e somente se o Cristal estiver no raio efetivo. Ser removido por outra causa não conta como explosão.
- Garantir que entidades da partida não continuem tentando atingir o Cristal depois do encerramento.

Não implementar nesta fase habilidades adicionais nem o sistema futuro de resistência especial de blocos.

### 3.6 Coop e mensagens

- O servidor é a autoridade para início, onda, vida do Cristal, dano e encerramento.
- Todos os jogadores devem receber os mesmos avisos de início, onda, dano relevante e resultado.
- Jogadores que entrarem durante a partida devem receber ao menos um resumo do estado atual, se isso puder ser feito com baixo impacto.
- Testar servidor integrado e servidor dedicado, incluindo dois ou mais jogadores.

## 4. Tarefas de implementação recomendadas

1. Corrigir o modelo de contexto da partida para guardar dimensão + posição do Cristal.
2. Corrigir busca/validação do Cristal no botão e tratar mensagens de falha (nenhum Cristal, múltiplos candidatos ou partida já ativa).
3. Implementar reinicialização de vida e ciclo de repetição após derrota.
4. Tornar surgimento e contabilização de entidades seguros e válidos para a dimensão/arena.
5. Corrigir a detecção da explosão real do Creeper e o cálculo de dano ao Cristal.
6. Fornecer feedback consistente de vida e estado da partida.
7. Adicionar testes automatizados para lógica independente do mundo quando viável e executar testes manuais no Minecraft.
8. Atualizar o README com instruções verificadas de instalação, configuração da arena e limitações conhecidas.

## 5. Critérios de aceitação

- `./gradlew.bat build` conclui com sucesso; testes adicionados também passam.
- O botão inicia somente uma partida e mostra uma mensagem útil quando não pode iniciá-la.
- A partida funciona na dimensão onde estão o botão e o Cristal.
- A partida usa o Cristal correto e não aceita iniciar com um Cristal inválido.
- O Cristal começa com vida máxima em uma partida nova, perde vida ao ser atacado e encerra a partida ao chegar a zero.
- Depois de uma derrota, é possível iniciar outra partida e a vida do Cristal está restaurada.
- Ondas iniciam de um lado e desbloqueiam novas direções conforme a progressão, até todas as direções previstas.
- Creepers abrem brechas pela explosão; dano ao Cristal não ocorre somente porque o Creeper foi removido.
- Aranhas escalam defesas e conseguem ameaçar o Cristal.
- A onda termina quando todos os monstros válidos daquela onda são eliminados; não fica presa por contagem incorreta.
- Encerramento, mensagens e estado são coerentes em solo e coop.

## 6. Testes manuais mínimos

1. Colocar botão e um Cristal na mesma arena; iniciar e confirmar preparação, avisos e primeira onda.
2. Pressionar o botão várias vezes durante a preparação e confirmar que não há partida/onda duplicada.
3. Sobreviver a ondas suficientes para confirmar a ativação progressiva dos lados.
4. Construir uma parede comum: verificar rota/pressão dos monstros, escalada da aranha e explosão do Creeper.
5. Deixar o Cristal ser destruído; confirmar mensagem de fim, onda e tempo.
6. Iniciar nova partida e confirmar vida restaurada.
7. Repetir com dois jogadores e verificar mensagens/estado compartilhados.
8. Se suportado pela configuração, repetir em dimensão diferente do Overworld.
9. Testar ausência de Cristal, múltiplos Cristais próximos e Cristal removido durante a partida.

## 7. Fora do escopo da Fase 2

- Seleção de dificuldade.
- Itens ou recursos iniciais.
- Economia, recompensas e progressão entre partidas.
- Blocos próprios com níveis de resistência.
- Novos monstros ou chefes.
- Geração automática de sala/arena.
- Várias partidas simultâneas em arenas diferentes.
- Balanceamento final e recordes persistentes.

## 8. Observação sobre versões

O projeto declara Minecraft **26.4**, Fabric Loader **0.20.1**, Fabric API **0.169.4+26.4** e Java **25** em `README.md` e `gradle.properties`. Antes de publicar ou atualizar dependências, confirmar que esses números são versões estáveis e mutuamente compatíveis na data da implementação. O build atual passou no ambiente disponível, mas isso, por si só, não confirma a estabilidade externa dessas versões nem substitui teste em cliente/servidor Fabric.
