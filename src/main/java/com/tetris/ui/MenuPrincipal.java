package com.tetris.ui;

import javax.swing.*;
import java.awt.*;

import com.tetris.domain.Partida;
import com.tetris.domain.Pontuacao;
import com.tetris.domain.RankingDAO;
import com.tetris.infra.db.RankingDAOImpl;
import com.tetris.infra.file.GerenciadorSave;

public class MenuPrincipal extends JFrame {
    
    private GerenciadorSave gerenciadorSave;
    private RankingDAO rankingDAO;
    
    public MenuPrincipal() {
        this.gerenciadorSave = new GerenciadorSave();
        this.rankingDAO = new RankingDAOImpl();
        ((RankingDAOImpl) rankingDAO).criarTabelaSeNaoExistir();
        
        setTitle("Tetris - Menu Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 550);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        JLabel titulo = new JLabel("TETRIS");
        titulo.setFont(new Font("Arial", Font.BOLD, 48));
        titulo.setForeground(Color.CYAN);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titulo);
        
        panel.add(Box.createRigidArea(new Dimension(0, 50)));
        
        JButton btnNovoJogo = criarBotao("🎮 Novo Jogo");
        btnNovoJogo.addActionListener(e -> novoJogo());
        panel.add(btnNovoJogo);
        
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnCarregar = criarBotao("💾 Carregar Jogo");
        btnCarregar.setEnabled(gerenciadorSave.existePartidaSalva());
        btnCarregar.addActionListener(e -> carregarJogo());
        panel.add(btnCarregar);
        
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnDoisJogadores = criarBotao("👥 Dois Jogadores");
        btnDoisJogadores.addActionListener(e -> doisJogadores());
        panel.add(btnDoisJogadores);
        
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnIAvsJogador = criarBotao("🤖 Jogar contra IA");
        btnIAvsJogador.addActionListener(e -> jogarContraIA());
        panel.add(btnIAvsJogador);
        
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnRanking = criarBotao("🏆 Ranking");
        btnRanking.addActionListener(e -> mostrarRanking());
        panel.add(btnRanking);
        
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnSair = criarBotao("❌ Sair");
        btnSair.addActionListener(e -> System.exit(0));
        panel.add(btnSair);
        
        add(panel);
    }
    
    private JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(300, 50));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
        return btn;
    }
    
    private void novoJogo() {
        String nome = JOptionPane.showInputDialog(this, 
                "Digite seu nome:", 
                "Novo Jogo", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (nome != null && !nome.trim().isEmpty()) {
            Partida partida = new Partida(nome.trim());
            Tetris tetris = new Tetris(partida);
            tetris.iniciar();
            this.setVisible(false);
        }
    }
    
    private void carregarJogo() {
        Partida partida = gerenciadorSave.carregarPartida();
        if (partida != null) {
            Tetris tetris = new Tetris(partida);
            tetris.iniciar();
            this.setVisible(false);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar o jogo salvo!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void doisJogadores() {
        String nome1 = JOptionPane.showInputDialog(this, 
                "Digite o nome do Jogador 1:", 
                "Jogador 1", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (nome1 == null || nome1.trim().isEmpty()) return;
        
        String nome2 = JOptionPane.showInputDialog(this, 
                "Digite o nome do Jogador 2:", 
                "Jogador 2", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (nome2 == null || nome2.trim().isEmpty()) return;
        
        TetrisDoisJogadores jogo = new TetrisDoisJogadores(nome1.trim(), nome2.trim());
        jogo.iniciar();
        this.setVisible(false);
    }
    
    private void jogarContraIA() {
        String nome = JOptionPane.showInputDialog(this, 
                "Digite seu nome:", 
                "Jogar contra IA", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (nome != null && !nome.trim().isEmpty()) {
            TetrisIAvsJogador jogo = new TetrisIAvsJogador(nome.trim());
            jogo.iniciar();
            this.setVisible(false);
        }
    }
    
    private void mostrarRanking() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════\n");
        sb.append("      🏆 TOP 10 RANKING 🏆\n");
        sb.append("═══════════════════════════════════\n\n");
        
        var ranking = rankingDAO.getTop10();
        if (ranking.isEmpty()) {
            sb.append("  Nenhuma pontuação registrada\n");
        } else {
            for (int i = 0; i < ranking.size(); i++) {
                Pontuacao p = ranking.get(i);
                sb.append(String.format("%2d. %-20s %8d\n", 
                        i + 1, 
                        p.getNomeJogador(), 
                        p.getPontos()));
            }
        }
        
        sb.append("\n═══════════════════════════════════");
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setEditable(false);
        
        JOptionPane.showMessageDialog(this,
                textArea,
                "Ranking",
                JOptionPane.PLAIN_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuPrincipal menu = new MenuPrincipal();
            menu.setVisible(true);
        });
    }
}