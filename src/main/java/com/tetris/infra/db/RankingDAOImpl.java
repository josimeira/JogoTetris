package com.tetris.infra.db;

import com.tetris.domain.Pontuacao;
import com.tetris.domain.RankingDAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RankingDAOImpl implements RankingDAO {
    
    private Connection getConnection() throws SQLException {
        return ConexaoBD.getConnection();
    }
    
    public void criarTabelaSeNaoExistir() {
        String sql = "CREATE TABLE IF NOT EXISTS ranking (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "nome_jogador TEXT NOT NULL, " +
                     "pontuacao INTEGER NOT NULL, " +
                     "data_jogo TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela ranking: " + e.getMessage());
        }
    }
    
    @Override
    public void salvarPontuacao(String nomeJogador, int pontuacao) {
        String sql = "INSERT INTO ranking (nome_jogador, pontuacao) VALUES (?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nomeJogador);
            pstmt.setInt(2, pontuacao);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Erro ao salvar pontuação: " + e.getMessage());
        }
    }
    
    @Override
    public List<Pontuacao> getTop10() {
        List<Pontuacao> ranking = new ArrayList<>();
        String sql = "SELECT nome_jogador, pontuacao FROM ranking ORDER BY pontuacao DESC LIMIT 10";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String nome = rs.getString("nome_jogador");
                int pontos = rs.getInt("pontuacao");
                ranking.add(new Pontuacao(nome, pontos));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar ranking: " + e.getMessage());
        }
        
        return ranking;
    }
    
    @Override
    public void limparRanking() {
        String sql = "DELETE FROM ranking";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erro ao limpar ranking: " + e.getMessage());
        }
    }
}