🎮 Tetris Avançado: Jogador vs. Inteligência Artificial

Data da Documentação: 13 de Novembro de 2025

Este projeto implementa uma versão avançada do clássico jogo Tetris, construída em Java com Swing para a interface gráfica. O destaque é a inclusão de uma Inteligência Artificial (IA) que utiliza um algoritmo heurístico para jogar de forma autônoma e desafiar o jogador no modo competitivo.

✨ Recursos Principais do Jogo

O sistema foi desenvolvido com uma arquitetura modular, oferecendo as seguintes funcionalidades ao usuário:

Novo Jogo: Inicia uma nova partida no modo selecionado.

Carregar Jogo: Permite retomar partidas salvas (implica na persistência do estado do tabuleiro e pontuação).

Dois Jogadores (PvP): Modo competitivo para dois jogadores humanos.

Jogar Contra IA (PvE): O principal destaque, onde o jogador compete em tempo real contra o algoritmo de IA.

Ranking: Exibe a tabela de pontuações mais altas, persistindo os resultados das partidas (humanas e da IA).

Sair: Encerra a aplicação.

🤖 Arquitetura da Inteligência Artificial (IA)

A IA é implementada na classe com.tetris.ia.TetrisIA e opera com base em uma função de custo (ou função de avaliação) para determinar o movimento ideal para a peça atual.

1. Algoritmo de Avaliação Heurística

A IA usa um processo de simulação de movimentos para testar todas as combinações possíveis de rotação e posição horizontal para a peça que está caindo.

Para cada jogada simulada (após o hard drop e a fixação da peça), o tabuleiro resultante é avaliado usando uma Fórmula de Custo baseada em quatro heurísticas principais:

Heurística

Descrição

Sinal (Peso)

Impacto no Jogo

Linhas Limpas

Quantidade de linhas removidas na jogada.

Positivo

O objetivo principal. Pontua alto.

Altura Agregada

Soma da altura de todos os blocos em cada coluna.

Negativo

A IA evita construir montanhas altas demais.

Buracos (Holes)

Número de células vazias com blocos acima.

Negativo

O pior fator. A IA tenta desesperadamente evitar buracos.

Rugosidade (Bumpiness)

Soma da diferença de altura entre colunas adjacentes.

Negativo

A IA prioriza manter o topo do tabuleiro o mais plano possível para Tetris (4 linhas).

A jogada que resulta na maior pontuação final (score) é escolhida e executada pelo robô.

2. Fluxo de Execução da IA (Classe TetrisIAvsJogador)

Conforme o código, o loop de jogo da IA funciona assim:

Timer de Decisão: Um Timer (timerIA, 300ms) verifica periodicamente se a IA precisa de uma nova jogada.

Processamento Assíncrono: A busca pela melhorJogada é feita em uma Thread separada (new Thread(() -> {...})). Isso impede que o cálculo complexo da IA trave a Interface Gráfica do Usuário (UI).

Execução Controlada: Após encontrar a jogada ideal (rotação e posição X alvo), a IA executa os movimentos:

Aplica as rotações necessárias.

Move a peça lateralmente, passo a passo, até a coluna alvo.

Executa o cairRapido() para fixar a peça.

Sincronização: O iaProcessando (booleano) garante que a IA não tente calcular uma nova jogada antes de finalizar a execução da anterior.

🛠️ Tecnologias Utilizadas

Linguagem: Java

Interface Gráfica: Swing (javax.swing.*)

Arquitetura: Orientação a Objetos (OO) com separação de domínios:

com.tetris.ui (Interface do Usuário)

com.tetris.domain (Regras de Negócio e Lógica da Partida)

com.tetris.ia (Inteligência Artificial)

com.tetris.infra.db (Persistência de Dados, como o RankingDAOImpl)

Controle de Fluxo: Timer para loops de jogo e threads para decisões da IA.

🕹️ Controles do Jogador

No modo Jogador vs IA (e modos single player):

Ação

Tecla

Mover Esquerda

Seta Esquerda (←)

Mover Direita

Seta Direita (→)

Queda Suave

Seta Baixo (↓)

Queda Rápida (Hard Drop)

Seta Cima (↑)

Rotacionar Peça

Barra de Espaço (SPACE)

Pausar/Despausar Ambos os Jogos

P

🏆 Critérios de Vitória (Modo vs IA)

O modo "Jogador vs IA" é uma corrida de sobrevivência.

O jogo termina quando ambos os jogadores (partidaIA e partidaJogador) atingem o estado de Game Over.

O vencedor é determinado pela maior pontuação final (getPontuacao()) no momento em que a partida é encerrada.

As pontuações finais (tanto do jogador quanto da IA) são registradas no RankingDAO.

Apêndice para Apresentação (Dia 13/11/2025)

Dicas para a Apresentação:

Demonstração Visual: Comece mostrando o jogo rodando no modo "Jogar Contra IA". Deixe a IA jogar por um tempo enquanto você explica a arquitetura.

Foco na IA: Utilize o trecho de código TetrisIAvsJogador.java como prova de que a IA roda em uma thread separada (new Thread(() -> {...})), garantindo alto desempenho sem travar a UI.

Explicação da Heurística: Explique que a IA não "vê" o tabuleiro, mas sim calcula a "qualidade" dele após cada jogada usando os quatro pesos (Altura, Linhas, Buracos, Rugosidade). Diga que esses pesos foram ajustados empiricamente para otimizar o desempenho do Tetris.

Modularidade: Mencione a separação de pacotes (domain, ia, ui) como um ponto forte de design e manutenção do projeto.