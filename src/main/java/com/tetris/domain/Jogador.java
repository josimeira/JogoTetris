 
package com.tetris.domain;

public class Jogador {
    private int id;
    private String nome;
    private int pontuacaoMaxima;
    
    // Construtores
    public Jogador() {}
    
    public Jogador(String nome) {
        this.nome = nome;
    }
    
    // Getters e Setters (ADICIONE SE NÃO TIVER)
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public int getPontuacaoMaxima() {
        return pontuacaoMaxima;
    }
    
    public void setPontuacaoMaxima(int pontuacaoMaxima) {
        this.pontuacaoMaxima = pontuacaoMaxima;
    }
}
