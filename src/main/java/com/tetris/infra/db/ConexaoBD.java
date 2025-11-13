 
package com.tetris.infra.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Classe utilitária para gerenciar a conexão JDBC com o banco de dados H2.
 */
public class ConexaoBD {
    
    // URL de conexão para um banco H2 em memória.
    // "tetrisdb" é o nome do banco.
    // "DB_CLOSE_DELAY=-1" impede que o banco em memória seja apagado
    // enquanto a aplicação (JVM) estiver rodando.
    private static final String JDBC_URL = "jdbc:h2:mem:tetrisdb;DB_CLOSE_DELAY=-1";
    
    // Credenciais padrão do H2
    private static final String USER = "sa";
    private static final String PASS = "";

    // Bloco estático para registrar o driver (opcional com JDBC 4+, mas boa prática)
    static {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver JDBC do H2 não encontrado!", e);
        }
    }

    /**
     * Obtém uma nova conexão com o banco de dados.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASS);
    }
    
    /**
     * Método utilitário para criar a tabela 'jogador' se ela não existir.
     * Deve ser chamado uma vez na inicialização da aplicação.
     */
    public static void inicializarSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE TABLE IF NOT EXISTS jogador (" +
                         "id INT AUTO_INCREMENT PRIMARY KEY, " +
                         "nome VARCHAR(100) NOT NULL UNIQUE, " + // Nome deve ser único
                         "pontuacao_maxima INT DEFAULT 0" +
                         ")";
                         
            stmt.execute(sql);
            System.out.println("Schema do banco de dados inicializado com sucesso.");
            
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar o schema do banco de dados:");
            e.printStackTrace();
        }
    }

    // --- Teste Rápido ---
    // Você pode rodar este 'main' para verificar se a conexão funciona.
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Conexão com H2 (in-memory) estabelecida com sucesso!");
                inicializarSchema(); // Tenta criar a tabela
            } else {
                System.err.println("Falha ao obter conexão.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}