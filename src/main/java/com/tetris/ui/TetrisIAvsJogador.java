package com.tetris.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import com.tetris.domain.*;
import com.tetris.domain.events.PartidaListener;
import com.tetris.ia.TetrisIA;
import com.tetris.infra.db.RankingDAOImpl;

public class TetrisIAvsJogador extends JFrame {
    
    private Partida partidaIA;
    private Partida partidaJogador;
    private PainelJogoDuplo painelIA;
    private PainelJogoDuplo painelJogador;
    private Timer gameLoopIA;
    private Timer gameLoopJogador;
    private Timer timerIA;
    private TetrisIA ia;
    private RankingDAO rankingDAO;
    private JLabel statusLabel;
    private boolean iaProcessando = false;
    
    public TetrisIAvsJogador(String nomeJogador) {
        this.partidaIA = new Partida("🤖 IA Tetris");
        this.partidaJogador = new Partida(nomeJogador);
        this.ia = new TetrisIA();
        this.rankingDAO = new RankingDAOImpl();
        
        setTitle("Tetris - Jogador vs IA");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel painelJogos = new JPanel(new GridLayout(1, 2, 10, 0));
        painelJogos.setBackground(Color.BLACK);
        
        painelIA = new PainelJogoDuplo(partidaIA);
        painelJogador = new PainelJogoDuplo(partidaJogador);
        
        painelJogos.add(painelIA);
        painelJogos.add(painelJogador);
        
        add(painelJogos, BorderLayout.CENTER);
        
        statusLabel = new JLabel("🤖 IA vs 👤 VOCÊ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 24));
        statusLabel.setForeground(Color.CYAN);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(Color.DARK_GRAY);
        statusLabel.setPreferredSize(new Dimension(0, 40));
        add(statusLabel, BorderLayout.NORTH);
        
        JPanel instrucoes = new JPanel();
        instrucoes.setBackground(Color.DARK_GRAY);
        JLabel inst = new JLabel("Você: Setas + Espaço (rodar) | P = Pausar");
        inst.setForeground(Color.WHITE);
        inst.setHorizontalAlignment(SwingConstants.CENTER);
        instrucoes.add(inst);
        add(instrucoes, BorderLayout.SOUTH);
        
        // Game loop jogador
        gameLoopJogador = new Timer(partidaJogador.getDelayJogo(), e -> {
            if (partidaJogador.isEmAndamento() && !partidaJogador.isPausado()) {
                partidaJogador.tick();
                painelJogador.repaint();
                gameLoopJogador.setDelay(partidaJogador.getDelayJogo());
                atualizarStatus();
            } else if (!partidaJogador.isEmAndamento()) {
                gameLoopJogador.stop();
                verificarVencedor();
            }
        });
        
        // Game loop IA
        gameLoopIA = new Timer(partidaIA.getDelayJogo(), e -> {
            if (partidaIA.isEmAndamento() && !partidaIA.isPausado()) {
                partidaIA.tick();
                painelIA.repaint();
                gameLoopIA.setDelay(partidaIA.getDelayJogo());
                atualizarStatus();
            } else if (!partidaIA.isEmAndamento()) {
                gameLoopIA.stop();
                verificarVencedor();
            }
        });
        
        // Timer para IA tomar decisões (com proteção anti-travamento)
        timerIA = new Timer(300, e -> {
            if (partidaIA.isEmAndamento() && !partidaIA.isPausado() && !iaProcessando) {
                iaProcessando = true;
                // Executa IA em thread separada
                new Thread(() -> {
                    try {
                        executarJogadaIA();
                    } catch (Exception ex) {
                        System.err.println("Erro na IA: " + ex.getMessage());
                    } finally {
                        iaProcessando = false;
                    }
                }).start();
            }
        });
        
        // Controles do jogador
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (partidaJogador.isEmAndamento()) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_LEFT:
                            partidaJogador.moverEsquerda();
                            break;
                        case KeyEvent.VK_RIGHT:
                            partidaJogador.moverDireita();
                            break;
                        case KeyEvent.VK_DOWN:
                            partidaJogador.moverBaixo();
                            break;
                        case KeyEvent.VK_UP:
                            partidaJogador.cairRapido();
                            break;
                        case KeyEvent.VK_SPACE:
                            partidaJogador.rotacionar();
                            break;
                    }
                    painelJogador.repaint();
                }
                
                if (e.getKeyCode() == KeyEvent.VK_P) {
                    partidaIA.togglePausa();
                    partidaJogador.togglePausa();
                    painelIA.repaint();
                    painelJogador.repaint();
                }
            }
        });
        
        // Listeners
        partidaIA.addListener(new PartidaListener() {
            @Override
            public void onGameOver(int pontuacaoFinal) {
                rankingDAO.salvarPontuacao("🤖 IA", pontuacaoFinal);
            }
            @Override
            public void onPecaFixada(Tetromino peca) {}
            @Override
            public void onNivelChange(int novoNivel) {}
        });
        
        partidaJogador.addListener(new PartidaListener() {
            @Override
            public void onGameOver(int pontuacaoFinal) {
                rankingDAO.salvarPontuacao(partidaJogador.getNomeJogador(), pontuacaoFinal);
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
    
    private void executarJogadaIA() {
        try {
            // Timeout de segurança
            long inicio = System.currentTimeMillis();
            long timeout = 500; // 500ms máximo
            
            TetrisIA.Jogada melhorJogada = ia.encontrarMelhorJogada(partidaIA);
            
            // Verifica se não demorou demais
            if (System.currentTimeMillis() - inicio > timeout) {
                System.out.println("IA demorou muito, usando jogada simples");
                partidaIA.cairRapido();
                return;
            }
            
            if (melhorJogada != null) {
                // Aplica rotações (limitado a 3)
                int rotacoes = Math.min(melhorJogada.getRotacoes(), 3);
                for (int i = 0; i < rotacoes; i++) {
                    partidaIA.rotacionar();
                    Thread.sleep(10);
                }
                
                // Move horizontalmente com limite de segurança
                Posicao posAtual = partidaIA.getPecaAtual().getPosicao();
                int posAlvo = melhorJogada.getPosicaoX();
                int movimentos = 0;
                int maxMovimentos = 15;
                
                while (posAtual.getX() < posAlvo && movimentos < maxMovimentos) {
                    int xAntes = posAtual.getX();
                    partidaIA.moverDireita();
                    Thread.sleep(10);
                    posAtual = partidaIA.getPecaAtual().getPosicao();
                    if (posAtual.getX() == xAntes) break;
                    movimentos++;
                }
                
                movimentos = 0;
                while (posAtual.getX() > posAlvo && movimentos < maxMovimentos) {
                    int xAntes = posAtual.getX();
                    partidaIA.moverEsquerda();
                    Thread.sleep(10);
                    posAtual = partidaIA.getPecaAtual().getPosicao();
                    if (posAtual.getX() == xAntes) break;
                    movimentos++;
                }
                
                // Desce rápido
                Thread.sleep(50);
                partidaIA.cairRapido();
            } else {
                // Sem jogada válida, apenas desce
                partidaIA.cairRapido();
            }
            
        } catch (Exception e) {
            System.err.println("Erro executando jogada IA: " + e.getMessage());
            try {
                partidaIA.cairRapido();
            } catch (Exception ex) {
                // Ignora
            }
        }
    }
    
    private void atualizarStatus() {
        SwingUtilities.invokeLater(() -> {
            String status = String.format("🤖 %d pts | 👤 %s: %d pts", 
                    partidaIA.getPontuacao(),
                    partidaJogador.getNomeJogador(),
                    partidaJogador.getPontuacao());
            statusLabel.setText(status);
        });
    }
    
    private void verificarVencedor() {
        SwingUtilities.invokeLater(() -> {
            if (!partidaIA.isEmAndamento() && !partidaJogador.isEmAndamento()) {
                String vencedor;
                if (partidaIA.getPontuacao() > partidaJogador.getPontuacao()) {
                    vencedor = "🤖 IA VENCEU!";
                } else if (partidaJogador.getPontuacao() > partidaIA.getPontuacao()) {
                    vencedor = "🎉 VOCÊ VENCEU!";
                } else {
                    vencedor = "EMPATE!";
                }
                
                String mensagem = String.format(
                        "FIM DE JOGO!\n\n" +
                        "🤖 IA: %d pontos\n" +
                        "👤 Você: %d pontos\n\n" +
                        "%s",
                        partidaIA.getPontuacao(),
                        partidaJogador.getPontuacao(),
                        vencedor);
                
                JOptionPane.showMessageDialog(this, mensagem, "Resultado", JOptionPane.INFORMATION_MESSAGE);
            } else if (!partidaIA.isEmAndamento()) {
                JOptionPane.showMessageDialog(this,
                        "🤖 IA perdeu!\nVocê continua jogando...",
                        "Game Over - IA",
                        JOptionPane.INFORMATION_MESSAGE);
            } else if (!partidaJogador.isEmAndamento()) {
                JOptionPane.showMessageDialog(this,
                        "Você perdeu!\nIA continua jogando...",
                        "Game Over",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
    }
    
    public void iniciar() {
        setVisible(true);
        gameLoopIA.start();
        gameLoopJogador.start();
        timerIA.start();
        requestFocus();
    }
}