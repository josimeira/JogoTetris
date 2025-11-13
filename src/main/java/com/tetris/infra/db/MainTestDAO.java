 
package com.tetris.infra.db;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

// Esta classe serve como teste rápido do CRUD
public class MainTestDAO {
    
    private static final String JDBC_URL = "jdbc:h2:mem:tetrisdb;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASS = "";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASS)) {
            System.out.println("Conexão estabelecida!");
            
            // 1. Criar Tabela
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE TABLE IF NOT EXISTS jogador (id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100), pontuacao_maxima INT)");
                System.out.println("Tabela 'jogador' criada.");
            }
            
            // 2. Inserir (Create) - Usando PreparedStatement
            String sqlInsert = "INSERT INTO jogador (nome, pontuacao_maxima) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setString(1, "PlayerOne");
                pstmt.setInt(2, 15000);
                pstmt.executeUpdate();
                
                pstmt.setString(1, "PlayerTwo");
                pstmt.setInt(2, 22000);
                pstmt.executeUpdate();
                System.out.println("Jogadores inseridos.");
            }

            // 3. Buscar (Read) - ResultSet
            System.out.println("\n--- Ranking (Top 10) ---");
            String sqlSelect = "SELECT nome, pontuacao_maxima FROM jogador ORDER BY pontuacao_maxima DESC LIMIT 10";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlSelect)) {
                
                while (rs.next()) {
                    String nome = rs.getString("nome");
                    int pontos = rs.getInt("pontuacao_maxima");
                    System.out.printf("Nome: %s, Pontos: %d\n", nome, pontos);
                }
            }
            
            // 4. Atualizar (Update)
            String sqlUpdate = "UPDATE jogador SET pontuacao_maxima = ? WHERE nome = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                pstmt.setInt(1, 25000); // Nova pontuação
                pstmt.setString(2, "PlayerTwo"); // Condição
                int linhasAfetadas = pstmt.executeUpdate();
                System.out.println("\nUpdate realizado. Linhas afetadas: " + linhasAfetadas);
            }
            
            // 5. Deletar (Delete)
            // (Exemplo omitido para manter os dados para a próxima leitura)
            
            // ... Teste de Transações e PartidaDAO ...
            // Para salvar uma partida (PartidaDAO), você usaria:
            // conn.setAutoCommit(false);
            // try {
            //   salvarDadosPartida(conn, ...);
            //   salvarMovimentos(conn, ...);
            //   conn.commit();
            // } catch (SQLException e) {
            //   conn.rollback();
            // } finally {
            //   conn.setAutoCommit(true);
            // }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}