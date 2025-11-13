package com.tetris.domain;

import java.awt.Color;

public enum TipoTetromino {
    I(new Color(0, 240, 240), new int[][] {
        {1, 1, 1, 1}
    }),
    O(new Color(240, 240, 0), new int[][] {
        {1, 1},
        {1, 1}
    }),
    T(new Color(160, 0, 240), new int[][] {
        {0, 1, 0},
        {1, 1, 1}
    }),
    S(new Color(0, 240, 0), new int[][] {
        {0, 1, 1},
        {1, 1, 0}
    }),
    Z(new Color(240, 0, 0), new int[][] {
        {1, 1, 0},
        {0, 1, 1}
    }),
    J(new Color(0, 0, 240), new int[][] {
        {1, 0, 0},
        {1, 1, 1}
    }),
    L(new Color(240, 160, 0), new int[][] {
        {0, 0, 1},
        {1, 1, 1}
    });
    
    private final Color cor;
    private final int[][] forma;
    
    TipoTetromino(Color cor, int[][] forma) {
        this.cor = cor;
        this.forma = forma;
    }
    
    public Color getCor() {
        return cor;
    }
    
    public int[][] getForma() {
        return forma;
    }
}