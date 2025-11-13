package com.tetris.domain;

import java.awt.Color;
import java.io.Serializable;

/**
 * Representa o estado do tabuleiro (a "grid") com as peças fixadas.
 */
public class Tabuleiro implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    public static final int LARGURA = 10;
    public static final int ALTURA = 20;

    private final Color[][] grid;

    public Tabuleiro() {
        this.grid = new Color[ALTURA + 4][LARGURA]; 
    }

    private boolean estaOcupado(int x, int y) {
        if (x < 0 || x >= LARGURA) {
            return true;
        }
        if (y >= ALTURA + 4) {
            return true;
        }
        if (y < 0) { 
            return false;
        }
        return grid[y][x] != null;
    }

    public boolean podeMover(Tetromino tetromino) {
        int[][] forma = tetromino.getForma();
        Posicao pos = tetromino.getPosicao();

        for (int r = 0; r < forma.length; r++) {
            for (int c = 0; c < forma[r].length; c++) {
                if (forma[r][c] == 1) {
                    int xGrid = pos.getX() + c;
                    int yGrid = pos.getY() + r;
                    
                    if (estaOcupado(xGrid, yGrid)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public void fixarPeca(Tetromino tetromino) {
        int[][] forma = tetromino.getForma();
        Posicao pos = tetromino.getPosicao();
        Color cor = tetromino.getCor();

        for (int r = 0; r < forma.length; r++) {
            for (int c = 0; c < forma[r].length; c++) {
                if (forma[r][c] == 1) {
                    int xGrid = pos.getX() + c;
                    int yGrid = pos.getY() + r;
                    
                    if (yGrid >= 0 && yGrid < grid.length && xGrid >= 0 && xGrid < grid[0].length) {
                        grid[yGrid][xGrid] = cor;
                    }
                }
            }
        }
    }

    public int limparLinhasCompletas() {
        int linhasLimpas = 0;
        
        for (int r = grid.length - 1; r >= 0; r--) {
            if (isLinhaCompleta(r)) {
                linhasLimpas++;
                descerLinhas(r);
                r++; 
            }
        }
        return linhasLimpas;
    }

    private boolean isLinhaCompleta(int r) {
        for (int c = 0; c < LARGURA; c++) {
            if (grid[r][c] == null) {
                return false;
            }
        }
        return true;
    }

    private void descerLinhas(int linhaLimpada) {
        for (int r = linhaLimpada; r > 0; r--) {
            grid[r] = grid[r - 1];
        }
        grid[0] = new Color[LARGURA];
    }
    
    public Color[][] getGrid() {
        return grid;
    }
}