 
package com.tetris.domain;
import java.util.List;
public interface JogadorDAO {
    void inserir(Jogador jogador);
    Jogador buscarPorId(int id);
    void atualizar(Jogador jogador);
    void deletar(int id);
    List<Jogador> getRanking(int topN);
}