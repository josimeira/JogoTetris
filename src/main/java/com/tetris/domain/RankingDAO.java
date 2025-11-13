package com.tetris.domain;

import java.util.List;

/**
 * Interface para acesso aos dados de Ranking
 */
public interface RankingDAO {
    
    /**
     * Salva uma pontuação no ranking
     */
    void salvarPontuacao(String nomeJogador, int pontuacao);
    
    /**
     * Retorna o top 10 do ranking
     */
    List<Pontuacao> getTop10();
    
    /**
     * Limpa todo o ranking
     */
    void limparRanking();
}