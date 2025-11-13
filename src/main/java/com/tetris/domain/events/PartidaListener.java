 
package com.tetris.domain.events;

import com.tetris.domain.Tetromino;

/**
 * Interface para os Eventos de Domínio.
 * Qualquer classe (como a UI ou um Logger) pode implementar isso
 * para "ouvir" o que acontece dentro da Partida.
 */
public interface PartidaListener {
    
    /**
     * Chamado quando uma peça não pode mais descer e é fixada no tabuleiro.
     */
    void onPecaFixada(Tetromino peca);
    
    /**
     * Chamado quando uma nova peça é gerada e não há espaço, terminando o jogo.
     */
    void onGameOver(int pontuacaoFinal);
    
    /**
     * Chamado quando o número de linhas limpas faz o jogador subir de nível.
     */
    void onNivelChange(int novoNivel);
}