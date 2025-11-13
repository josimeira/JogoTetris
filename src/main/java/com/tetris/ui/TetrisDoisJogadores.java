package com.tetris.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import com.tetris.domain.Partida;
import com.tetris.domain.RankingDAO;
import com.tetris.domain.Tetromino;
import com.tetris.domain.events.PartidaListener;
import com.tetris.infra.db.RankingDAOImpl;

public class TetrisDoisJogadores extends JFrame {
    
    private Partida partida1;
    private Partida partida2;
    private PainelJogoDuplo painel1;
    private PainelJogoDuplo painel2;
    private Timer gameLoop1;
    private Timer gameLoop2;
    private RankingDAO rankingDAO;
    private JLabel statusLabel;
    
    public TetrisDoisJogadores(String nomeJogador1, String nomeJogador2) {
        this.partida1 = new Partida(nomeJogador1);
        this.partida2 = new Partida(nomeJogador2);
        this.rankingDAO = new RankingDAOImpl();
        
        setTitle("Tetris - Modo 2 Jogadores");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Painel com os dois jogos lado a lado
        JPanel painelJogos = new JPanel(new GridLayout(1, 2, 10, 0));
        painelJogos.setBackground(Color.BLACK);
        
        painel1 = new PainelJogoDuplo(partida1);
        painel2 = new PainelJogoDuplo(partida2);
        
        painelJogos.add(painel1);
        painelJogos.add(painel2);
        
        add(painelJogos, BorderLayout.CENTER);
        
        // Status
        statusLabel = new JLabel("VS", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 24));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(Color.DARK_GRAY);
        statusLabel.setPreferredSize(new Dimension(0, 40));
        add(statusLabel, BorderLayout.NORTH);
        
        // Instruções
        JPanel instrucoes = new JPanel();
        instrucoes.setBackground(Color.DARK_GRAY);
        instrucoes.setLayout(new GridLayout(1, 2));
        
        JLabel instJ1 = new JLabel("<html><center>Jogador 1: W/A/S/D + Q (rotação)</center></html>");
        instJ1.setForeground(Color.YELLOW);
        instJ1.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel instJ2 = new JLabel("<html><center>Jogador 2: Setas + Espaço (rotação)</center></html>");
        instJ2.setForeground(Color.CYAN);
        instJ2.setHorizontalAlignment(SwingConstants.CENTER);
        
        instrucoes.add(instJ1);
        instrucoes.add(instJ2);
        add(instrucoes, BorderLayout.SOUTH);
        
        // Game loops
        gameLoop1 = new Timer(partida1.getDelayJogo(), e -> {
            if (partida1.isEmAndamento() && !partida1.isPausado()) {
                partida1.tick();
                painel1.repaint();
                gameLoop1.setDelay(partida1.getDelayJogo());
                atualizarStatus();
            } else if (!partida1.isEmAndamento()) {
                gameLoop1.stop();
                verificarVencedor();
            }
        });
        
        gameLoop2 = new Timer(partida2.getDelayJogo(), e -> {
            if (partida2.isEmAndamento() && !partida2.isPausado()) {
                partida2.tick();
                painel2.repaint();
                gameLoop2.setDelay(partida2.getDelayJogo());
                atualizarStatus();
            } else if (!partida2.isEmAndamento()) {
                gameLoop2.stop();
                verificarVencedor();
            }
        });
        
        // Controles
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Controles Jogador 1 (WASD + Q)
                if (partida1.isEmAndamento()) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_A:
                            partida1.moverEsquerda();
                            break;
                        case KeyEvent.VK_D:
                            partida1.moverDireita();
                            break;
                        case KeyEvent.VK_S:
                            partida1.moverBaixo();
                            break;
                        case KeyEvent.VK_W:
                            partida1.cairRapido();
                            break;
                        case KeyEvent.VK_Q:
                            partida1.rotacionar();
                            break;
                    }
                    painel1.repaint();
                }
                
                // Controles Jogador 2 (Setas + Espaço)
                if (partida2.isEmAndamento()) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_LEFT:
                            partida2.moverEsquerda();
                            break;
                        case KeyEvent.VK_RIGHT:
                            partida2.moverDireita();
                            break;
                        case KeyEvent.VK_DOWN:
                            partida2.moverBaixo();
                            break;
                        case KeyEvent.VK_UP:
                            partida2.cairRapido();
                            break;
                        case KeyEvent.VK_SPACE:
                            partida2.rotacionar();
                            break;
                    }
                    painel2.repaint();
                }
                
                // Pausa (P para ambos)
                if (e.getKeyCode() == KeyEvent.VK_P) {
                    partida1.togglePausa();
                    partida2.togglePausa();
                    painel1.repaint();
                    painel2.repaint();
                }
            }
        });
        
        // Listeners
        partida1.addListener(new PartidaListener() {
            @Override
            public void onGameOver(int pontuacaoFinal) {
                rankingDAO.salvarPontuacao(partida1.getNomeJogador(), pontuacaoFinal);
            }
            @Override
            public void onPecaFixada(Tetromino peca) {}
            @Override
            public void onNivelChange(int novoNivel) {}
        });
        
        partida2.addListener(new PartidaListener() {
            @Override
            public void onGameOver(int pontuacaoFinal) {
                rankingDAO.salvarPontuacao(partida2.getNomeJogador(), pontuacaoFinal);
            }
            @Override
            public void onPecaFixada(Tetromino peca) {}
            @Override
            public void onNivelChange(int novoNivel) {}
        });
        
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void atualizarStatus() {
        String status = String.format("%s: %d pts | %s: %d pts", 
                partida1.getNomeJogador(), partida1.getPontuacao(),
                partida2.getNomeJogador(), partida2.getPontuacao());
        statusLabel.setText(status);
    }
    
    private void verificarVencedor() {
        if (!partida1.isEmAndamento() && !partida2.isEmAndamento()) {
            String vencedor;
            if (partida1.getPontuacao() > partida2.getPontuacao()) {
                vencedor = partida1.getNomeJogador();
            } else if (partida2.getPontuacao() > partida1.getPontuacao()) {
                vencedor = partida2.getNomeJogador();
            } else {
                vencedor = "EMPATE";
            }
            
            String mensagem = String.format(
                    "FIM DE JOGO!\n\n" +
                    "%s: %d pontos\n" +
                    "%s: %d pontos\n\n" +
                    "Vencedor: %s",
                    partida1.getNomeJogador(), partida1.getPontuacao(),
                    partida2.getNomeJogador(), partida2.getPontuacao(),
                    vencedor);
            
            JOptionPane.showMessageDialog(this, mensagem, "Resultado", JOptionPane.INFORMATION_MESSAGE);
        } else if (!partida1.isEmAndamento()) {
            JOptionPane.showMessageDialog(this, 
                    partida1.getNomeJogador() + " perdeu!\n" +
                    partida2.getNomeJogador() + " continua jogando...",
                    "Game Over - Jogador 1",
                    JOptionPane.WARNING_MESSAGE);
        } else if (!partida2.isEmAndamento()) {
            JOptionPane.showMessageDialog(this,
                    partida2.getNomeJogador() + " perdeu!\n" +
                    partida1.getNomeJogador() + " continua jogando...",
                    "Game Over - Jogador 2",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
    
    public void iniciar() {
        setVisible(true);
        gameLoop1.start();
        gameLoop2.start();
        requestFocus();
    }
}