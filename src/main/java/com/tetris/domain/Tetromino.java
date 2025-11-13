package com.tetris.domain;

import java.awt.Color;
import java.io.Serializable;

public class Tetromino implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private TipoTetromino tipo;
    private int[][] forma;
    private Color cor;
    private Posicao posicao;
    
    public Tetromino(TipoTetromino tipo) {
        this.tipo = tipo;
        this.forma = copiarForma(tipo.getForma());
        this.cor = tipo.getCor();
        this.posicao = new Posicao(0, 0);
    }
    
    private int[][] copiarForma(int[][] original) {
        int[][] copia = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copia[i] = original[i].clone();
        }
        return copia;
    }
    
    public Color getCor() {
        return cor;
    }
    
    public TipoTetromino getTipo() {
        return tipo;
    }
    
    public int[][] getForma() {
        return forma;
    }
    
    public Posicao getPosicao() {
        return posicao;
    }
    
    public void setPosicao(Posicao posicao) {
        this.posicao = posicao;
    }
    
    public void rotacionar() {
        int linhas = forma.length;
        int colunas = forma[0].length;
        int[][] novaForma = new int[colunas][linhas];
        
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                novaForma[j][linhas - 1 - i] = forma[i][j];
            }
        }
        
        this.forma = novaForma;
    }
    
    public void mover(int deltaX, int deltaY) {
        this.posicao = new Posicao(
            posicao.getX() + deltaX,
            posicao.getY() + deltaY
        );
    }
}