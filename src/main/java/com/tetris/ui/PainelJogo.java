package com.tetris.ui;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;

import com.tetris.domain.Partida;
import com.tetris.domain.Tabuleiro;
import com.tetris.domain.Tetromino;
import com.tetris.domain.Posicao;

public class PainelJogo extends JPanel {

    private final Partida partida;
    
    private static final int TAMANHO_BLOCO = 30;
    private static final int ALTURA_VISIVEL = 20;

    public PainelJogo(Partida partida) {
        this.partida = partida;
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        desenharTabuleiro(g);
        desenharPeca(g, partida.getPecaAtual(), null);
        desenharProximaPeca(g);
        desenharUI(g);
        
        if (partida.isPausado()) {
            desenharPausa(g);
            return;
        }
        
        if (!partida.isEmAndamento()) {
            desenharGameOver(g);
        }
    }

    private void desenharTabuleiro(Graphics g) {
        Color[][] grid = partida.getTabuleiro().getGrid();
        for (int r = 4; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] != null) {
                    desenharBloco(g, c, r - 4, grid[r][c]);
                }
            }
        }
        
        g.setColor(Color.DARK_GRAY);
        for (int r = 0; r < ALTURA_VISIVEL; r++) {
            g.drawLine(0, r * TAMANHO_BLOCO, Tabuleiro.LARGURA * TAMANHO_BLOCO, r * TAMANHO_BLOCO);
        }
        for (int c = 0; c < Tabuleiro.LARGURA; c++) {
            g.drawLine(c * TAMANHO_BLOCO, 0, c * TAMANHO_BLOCO, ALTURA_VISIVEL * TAMANHO_BLOCO);
        }
    }

    private void desenharPeca(Graphics g, Tetromino tetromino, Color corOpcional) {
        if (tetromino == null) return;
        
        int[][] forma = tetromino.getForma();
        Posicao pos = tetromino.getPosicao();
        Color cor = (corOpcional != null) ? corOpcional : tetromino.getCor();

        for (int r = 0; r < forma.length; r++) {
            for (int c = 0; c < forma[r].length; c++) {
                if (forma[r][c] == 1) {
                    int xGrid = pos.getX() + c;
                    int yGrid = pos.getY() + r;
                    if (yGrid >= 4) {
                         desenharBloco(g, xGrid, yGrid - 4, cor);
                    }
                }
            }
        }
    }

    private void desenharProximaPeca(Graphics g) {
        g.setColor(Color.WHITE);
        g.drawString("Próxima:", (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO, 50);
        
        Tetromino proxima = partida.getProximaPeca();
        if (proxima == null) return;
        
        int[][] forma = proxima.getForma();
        Color cor = proxima.getCor();
        
        for (int r = 0; r < forma.length; r++) {
            for (int c = 0; c < forma[r].length; c++) {
                if (forma[r][c] == 1) {
                    int xPx = (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO + c * TAMANHO_BLOCO;
                    int yPx = 70 + r * TAMANHO_BLOCO;
                    
                    g.setColor(cor);
                    g.fillRect(xPx, yPx, TAMANHO_BLOCO - 1, TAMANHO_BLOCO - 1);
                }
            }
        }
    }
    
    private void desenharUI(Graphics g) {
        g.setColor(Color.WHITE);
        g.drawString("Jogador: " + partida.getNomeJogador(), (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO, 170);
        g.drawString("Pontos: " + partida.getPontuacao(), (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO, 200);
        g.drawString("Nível: " + partida.getNivel(), (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO, 230);
        
        g.setColor(Color.GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        g.drawString("P - Pausar", (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO, 500);
        g.drawString("S - Salvar", (Tabuleiro.LARGURA + 1) * TAMANHO_BLOCO, 520);
    }
    
    private void desenharPausa(Graphics g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("PAUSADO", Tabuleiro.LARGURA * TAMANHO_BLOCO / 2 - 100, ALTURA_VISIVEL * TAMANHO_BLOCO / 2);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString("Pressione P ou ESC para continuar", Tabuleiro.LARGURA * TAMANHO_BLOCO / 2 - 120, ALTURA_VISIVEL * TAMANHO_BLOCO / 2 + 40);
    }
    
    private void desenharGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, ALTURA_VISIVEL * TAMANHO_BLOCO / 2 - 50, (Tabuleiro.LARGURA + 6) * TAMANHO_BLOCO, 100);
        
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("GAME OVER", Tabuleiro.LARGURA * TAMANHO_BLOCO / 2 - 80, ALTURA_VISIVEL * TAMANHO_BLOCO / 2);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString("Pontuação: " + partida.getPontuacao(), Tabuleiro.LARGURA * TAMANHO_BLOCO / 2 - 50, ALTURA_VISIVEL * TAMANHO_BLOCO / 2 + 30);
    }

    private void desenharBloco(Graphics g, int xGrid, int yGrid, Color cor) {
        int xPx = xGrid * TAMANHO_BLOCO;
        int yPx = yGrid * TAMANHO_BLOCO;
        
        g.setColor(cor);
        g.fillRect(xPx, yPx, TAMANHO_BLOCO - 1, TAMANHO_BLOCO - 1);
    }
}