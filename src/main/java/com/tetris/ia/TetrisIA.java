package com.tetris.ia; 
import com.tetris.domain.*; 
public class TetrisIA { 
    private static final int PESO_ALTURA = -510; 
    private static final int PESO_LINHAS = 760; 
    private static final int PESO_BURACOS = -356; 
    private static final int PESO_RUGOSIDADE = -184; 
    public Jogada encontrarMelhorJogada(Partida partida) { 
        Tetromino peca = partida.getPecaAtual(); 
        Tabuleiro tabuleiro = partida.getTabuleiro(); 
        Jogada melhorJogada = null; 
        double melhorPontuacao = Double.NEGATIVE_INFINITY; 
        for (int rotacoes = 0; rotacoes < 4; rotacoes++) { 
            for (int x = -2; x < Tabuleiro.LARGURA + 2; x++) { 
                Tabuleiro tabuleiroSimulado = simularJogada(tabuleiro, peca, x, rotacoes); 
                if (tabuleiroSimulado != null) { 
                    double pontuacao = avaliarTabuleiro(tabuleiroSimulado); 
                    if (pontuacao > melhorPontuacao) { 
                        melhorPontuacao = pontuacao; 
                        melhorJogada = new Jogada(x, rotacoes); 
                    } 
                } 
            } 
            peca.rotacionar(); 
        } 
        return melhorJogada; 
    } 
    private Tabuleiro simularJogada(Tabuleiro tabuleiroOriginal, Tetromino peca, int posX, int rotacoes) { 
        try { 
            Tabuleiro copia = copiarTabuleiro(tabuleiroOriginal); 
            Tetromino pecaCopia = new Tetromino(peca.getTipo()); 
            for (int i = 0; i < rotacoes; i++) pecaCopia.rotacionar(); 
            pecaCopia.setPosicao(new Posicao(posX, 0)); 
            while (copia.podeMover(pecaCopia)) pecaCopia.mover(0, 1); 
            pecaCopia.mover(0, -1); 
            if (copia.podeMover(pecaCopia)) { copia.fixarPeca(pecaCopia); return copia; } 
            return null; 
        } catch (Exception e) { return null; } 
    } 
    private Tabuleiro copiarTabuleiro(Tabuleiro original) { 
        Tabuleiro copia = new Tabuleiro(); 
        java.awt.Color[][] gridOriginal = original.getGrid(); 
        java.awt.Color[][] gridCopia = copia.getGrid(); 
        for (int r = 0; r < gridOriginal.length; r++) 
            for (int c = 0; c < gridOriginal[r].length; c++) 
                gridCopia[r][c] = gridOriginal[r][c]; 
        return copia; 
    } 
    private double avaliarTabuleiro(Tabuleiro tabuleiro) { 
        return (PESO_ALTURA * calcularAlturaAgregada(tabuleiro)) + (PESO_LINHAS * contarLinhasCompletas(tabuleiro)) + (PESO_BURACOS * contarBuracos(tabuleiro)) + (PESO_RUGOSIDADE * calcularRugosidade(tabuleiro)); 
    } 
    private int calcularAlturaAgregada(Tabuleiro tabuleiro) { 
        java.awt.Color[][] grid = tabuleiro.getGrid(); int alturaTotal = 0; 
        for (int c = 0; c < Tabuleiro.LARGURA; c++) { 
            for (int r = 0; r < grid.length; r++) { 
                if (grid[r][c] != null) { alturaTotal += (grid.length - r); break; } 
            } 
        } 
        return alturaTotal; 
    } 
    private int contarLinhasCompletas(Tabuleiro tabuleiro) { 
        java.awt.Color[][] grid = tabuleiro.getGrid(); int linhas = 0; 
        for (int r = 0; r < grid.length; r++) { 
            boolean completa = true; 
            for (int c = 0; c < Tabuleiro.LARGURA; c++) if (grid[r][c] == null) { completa = false; break; } 
            if (completa) linhas++; 
        } 
        return linhas; 
    } 
    private int contarBuracos(Tabuleiro tabuleiro) { 
        java.awt.Color[][] grid = tabuleiro.getGrid(); int buracos = 0; 
        for (int c = 0; c < Tabuleiro.LARGURA; c++) { 
            boolean encontrouBloco = false; 
            for (int r = 0; r < grid.length; r++) { 
                if (grid[r][c] != null) encontrouBloco = true; 
                else if (encontrouBloco) buracos++; 
            } 
        } 
        return buracos; 
    } 
    private int calcularRugosidade(Tabuleiro tabuleiro) { 
        java.awt.Color[][] grid = tabuleiro.getGrid(); int[] alturas = new int[Tabuleiro.LARGURA]; 
        for (int c = 0; c < Tabuleiro.LARGURA; c++) 
            for (int r = 0; r < grid.length; r++) 
                if (grid[r][c] != null) { alturas[c] = grid.length - r; break; } 
        int rugosidade = 0; 
        for (int c = 0; c < Tabuleiro.LARGURA - 1; c++) rugosidade += Math.abs(alturas[c] - alturas[c + 1]); 
        return rugosidade; 
    } 
    public static class Jogada { 
        private int posicaoX; private int rotacoes; 
        public Jogada(int posicaoX, int rotacoes) { this.posicaoX = posicaoX; this.rotacoes = rotacoes; } 
        public int getPosicaoX() { return posicaoX; } 
        public int getRotacoes() { return rotacoes; } 
    } 
}
