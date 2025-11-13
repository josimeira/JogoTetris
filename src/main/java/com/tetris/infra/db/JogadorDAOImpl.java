package com.tetris.infra.db;

import com.tetris.domain.Jogador;
import com.tetris.domain.JogadorDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementação do JogadorDAO usando JDBC e PreparedStatements.
 */
public class JogadorDAOImpl implements JogadorDAO {

    public JogadorDAOImpl() {
        // Garante que a tabela exista sempre que o DAO for instanciado
        ConexaoBD.inicializarSchema();
    }

    /**
     * Insere um novo jogador.
     */
    @Override
    public void inserir(Jogador jogador) {
        // SQL para inserir um novo jogador.
        // Usamos ON CONFLICT(nome) DO NOTHING (ou similar, dependendo do BD)
        // para evitar erro se o nome já existir.
        // H2 usa "MERGE" para "upsert" (atualizar ou inserir)
        
        String sql = "MERGE INTO jogador (nome, pontuacao_maxima) KEY(nome) VALUES (?, ?)";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, jogador.getNome());
            pstmt.setInt(2, jogador.getPontuacaoMaxima());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Erro ao inserir/atualizar jogador: " + e.getMessage());
        }
    }

    /**
     * Busca um jogador pelo seu ID.
     */
    @Override
    public Jogador buscarPorId(int id) {
        String sql = "SELECT * FROM jogador WHERE id = ?";
        Jogador jogador = null;
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                jogador = new Jogador();
                jogador.setId(rs.getInt("id"));
                jogador.setNome(rs.getString("nome"));
                jogador.setPontuacaoMaxima(rs.getInt("pontuacao_maxima"));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar jogador por ID: " + e.getMessage());
        }
        return jogador;
    }

    /**
     * Atualiza os dados de um jogador (baseado no ID).
     */
    @Override
    public void atualizar(Jogador jogador) {
        String sql = "UPDATE jogador SET nome = ?, pontuacao_maxima = ? WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, jogador.getNome());
            pstmt.setInt(2, jogador.getPontuacaoMaxima());
            pstmt.setInt(3, jogador.getId());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar jogador: " + e.getMessage());
        }
    }

    /**
     * Deleta um jogador pelo seu ID.
     */
    @Override
    public void deletar(int id) {
        String sql = "DELETE FROM jogador WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Erro ao deletar jogador: " + e.getMessage());
        }
    }

    /**
     * Retorna o Top N jogadores por pontuação.
     */
    @Override
    public List<Jogador> getRanking(int topN) {
        List<Jogador> ranking = new ArrayList<>();
        String sql = "SELECT * FROM jogador ORDER BY pontuacao_maxima DESC LIMIT ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, topN);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Jogador jogador = new Jogador();
                jogador.setId(rs.getInt("id"));
                jogador.setNome(rs.getString("nome"));
                jogador.setPontuacaoMaxima(rs.getInt("pontuacao_maxima"));
                ranking.add(jogador);
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar ranking: " + e.getMessage());
        }
        return ranking;
    }
}