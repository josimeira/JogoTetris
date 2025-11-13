package com.tetris.domain;

import java.io.Serializable;

public class Pontuacao implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String nomeJogador;
    private int pontos;
    
    public Pontuacao() {}
    
    public Pontuacao(String nomeJogador, int pontos) {
        this.nomeJogador = nomeJogador;
        this.pontos = pontos;
    }
    
    public String getNomeJogador() {
        return nomeJogador;
    }
    
    public void setNomeJogador(String nomeJogador) {
        this.nomeJogador = nomeJogador;
    }
    
    public int getPontos() {
        return pontos;
    }
    
    public void setPontos(int pontos) {
        this.pontos = pontos;
    }
    
    @Override
    public String toString() {
        return nomeJogador + ": " + pontos + " pontos";
    }
}