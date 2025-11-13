package com.tetris.ui;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.Dimension;

import com.tetris.domain.Partida;
import com.tetris.domain.Tabuleiro;
import com.tetris.domain.Tetromino;
import com.tetris.domain.RankingDAO;
import com.tetris.domain.events.PartidaListener;
import com.tetris.infra.db.RankingDAOImpl;
import com.tetris.infra.file.GerenciadorSave;

public class Tetris extends JFrame {

    private Partida partida;
    private PainelJogo painelJogo;
    private Timer gameLoop;
    private GerenciadorSave gerenciadorSave;
    private RankingDAO rankingDAO;

    public Tetris(Partida partida) {
        this.partida = partida;
        this.gerenciadorSave = new GerenciadorSave();
        this.rankingDAO = new RankingDAOImpl();
        ((RankingDAOImpl) rankingDAO).criarTabelaSeNaoExistir();
        
        painelJogo = new PainelJogo(partida);
        
        gameLoop = new Timer(partida.getDelayJogo(), e -> {
            if (partida.isEmAndamento() && !partida.isPausado()) {
                partida.tick();
                painelJogo.repaint();
                gameLoop.setDelay(partida.getDelayJogo());
            } else if (!partida.isEmAndamento()) {
                gameLoop.stop();
            }
        });
        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!partida.isEmAndamento()) return;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        partida.moverEsquerda();
                        break;
                    case KeyEvent.VK_RIGHT:
                        partida.moverDireita();
                        break;
                    case KeyEvent.VK_DOWN:
                        partida.moverBaixo();
                        break;
                    case KeyEvent.VK_UP:
                        partida.rotacionar();
                        break;
                    case KeyEvent.VK_SPACE:
                        partida.cairRapido();
                        break;
                    case KeyEvent.VK_P:
                    case KeyEvent.VK_ESCAPE:
                        partida.togglePausa();
                        break;
                    case KeyEvent.VK_S:
                        if (partida.isPausado()) {
                            salvarJogo();
                        }
                        break;
                }
                painelJogo.repaint();
            }
        });
        
        partida.addListener(new PartidaListener() {
            @Override
            public void onGameOver(int pontuacaoFinal) {
                rankingDAO.salvarPontuacao(partida.getNomeJogador(), pontuacaoFinal);
                
                int opcao = JOptionPane.showConfirmDialog(Tetris.this, 
                        "Game Over!\nPontuação: " + pontuacaoFinal + 
                        "\n\nDeseja ver o ranking?", 
                        "Fim de Jogo", 
                        JOptionPane.YES_NO_OPTION);
                
                if (opcao == JOptionPane.YES_OPTION) {
                    mostrarRanking();
                }
                
                gerenciadorSave.deletarPartidaSalva();
            }
            
            @Override
            public void onPecaFixada(Tetromino peca) {
                System.out.println("Peça fixada: " + peca.getTipo());
            }
            
            @Override
            public void onNivelChange(int novoNivel) {
                System.out.println("Nível subiu: " + novoNivel);
            }
        });

        add(painelJogo);
        setTitle("Tetris - " + partida.getNomeJogador());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (partida.isEmAndamento()) {
                    int opcao = JOptionPane.showConfirmDialog(Tetris.this,
                            "Deseja salvar o jogo antes de sair?",
                            "Sair do Jogo",
                            JOptionPane.YES_NO_CANCEL_OPTION);
                    
                    if (opcao == JOptionPane.YES_OPTION) {
                        salvarJogo();
                        dispose();
                    } else if (opcao == JOptionPane.NO_OPTION) {
                        dispose();
                    }
                } else {
                    dispose();
                }
            }
        });
        
        int larguraJanela = (Tabuleiro.LARGURA + 6) * 30;
        int alturaJanela = (Tabuleiro.ALTURA) * 30 + 30;
        painelJogo.setPreferredSize(new Dimension(larguraJanela, alturaJanela));
        pack();
        
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void salvarJogo() {
        if (gerenciadorSave.salvarPartida(partida)) {
            JOptionPane.showMessageDialog(this,
                    "Jogo salvo com sucesso!",
                    "Salvar Jogo",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar o jogo!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarRanking() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════╗\n");
        sb.append("║      🏆 TOP 10 RANKING 🏆      ║\n");
        sb.append("╠════════════════════════════════╣\n");
        
        var ranking = rankingDAO.getTop10();
        if (ranking.isEmpty()) {
            sb.append("║  Nenhuma pontuação registrada  ║\n");
        } else {
            for (int i = 0; i < ranking.size(); i++) {
                var pontuacao = ranking.get(i);
                sb.append(String.format("║ %2d. %-15s %8d ║\n", 
                        i + 1, 
                        pontuacao.getNomeJogador(), 
                        pontuacao.getPontos()));
            }
        }
        
        sb.append("╚════════════════════════════════╝");
        
        JOptionPane.showMessageDialog(this,
                sb.toString(),
                "Ranking",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void iniciar() {
        setVisible(true);
        gameLoop.start();
    }
}