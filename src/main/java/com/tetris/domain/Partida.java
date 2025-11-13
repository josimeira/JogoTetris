package com.tetris.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.io.Serializable;

import com.tetris.domain.events.PartidaListener;

/**
 * Entidade principal que gerencia o estado de uma partida de Tetris.
 */
public class Partida implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final Tabuleiro tabuleiro;
    private Tetromino pecaAtual;
    private Tetromino proximaPeca;
    
    private boolean emAndamento;
    private boolean pausado;
    private int pontuacao;
    private int nivel;
    private int totalLinhasLimpas;
    private String nomeJogador;
    
    private final Random random = new Random();
    
    // Lista de "ouvintes" para os Eventos de Domínio (transient = não serializa)
    private transient List<PartidaListener> listeners = new ArrayList<>();

    public Partida() {
        this("Jogador");
    }
    
    public Partida(String nomeJogador) {
        this.nomeJogador = nomeJogador;
        this.tabuleiro = new Tabuleiro();
        this.emAndamento = true;
        this.pausado = false;
        this.pontuacao = 0;
        this.nivel = 1;
        this.totalLinhasLimpas = 0;
        gerarNovaPeca();
        gerarNovaPeca();
    }
    
    public void addListener(PartidaListener listener) {
        if (listeners == null) {
            listeners = new ArrayList<>();
        }
        listeners.add(listener);
    }

    private void gerarNovaPeca() {
        this.pecaAtual = this.proximaPeca;
        TipoTetromino proximoTipo = TipoTetromino.values()[random.nextInt(TipoTetromino.values().length)];
        this.proximaPeca = new Tetromino(proximoTipo);
        this.proximaPeca.setPosicao(new Posicao(Tabuleiro.LARGURA / 2 - 2, 0));

        if (pecaAtual != null && !tabuleiro.podeMover(pecaAtual)) {
            this.emAndamento = false;
            if (listeners != null) {
                listeners.forEach(l -> l.onGameOver(pontuacao));
            }
        }
    }
    
    public void tick() {
        if (!emAndamento || pausado) return;
        
        if (!moverBaixo()) {
            tabuleiro.fixarPeca(pecaAtual);
            
            if (listeners != null) {
                listeners.forEach(l -> l.onPecaFixada(pecaAtual));
            }
            
            int linhasLimpas = tabuleiro.limparLinhasCompletas();
            if (linhasLimpas > 0) {
                atualizarPontuacao(linhasLimpas);
            }
            gerarNovaPeca();
        }
    }
    
    private void atualizarPontuacao(int linhasLimpas) {
        int pontosGanhos;
        switch (linhasLimpas) {
            case 1: pontosGanhos = 100 * nivel; break;
            case 2: pontosGanhos = 300 * nivel; break;
            case 3: pontosGanhos = 500 * nivel; break;
            case 4: pontosGanhos = 800 * nivel; break;
            default: pontosGanhos = 0;
        }
        this.pontuacao += pontosGanhos;
        
        this.totalLinhasLimpas += linhasLimpas;
        
        int novoNivel = (totalLinhasLimpas / 10) + 1;
        if (novoNivel > this.nivel) {
            this.nivel = novoNivel;
            if (listeners != null) {
                listeners.forEach(l -> l.onNivelChange(this.nivel));
            }
        }
    }
    
    public boolean moverBaixo() {
        if (pausado) return false;
        
        Posicao posAtual = pecaAtual.getPosicao();
        pecaAtual.mover(0, 1);
        if (tabuleiro.podeMover(pecaAtual)) {
            return true;
        } else {
            pecaAtual.setPosicao(posAtual);
            return false;
        }
    }
    
    public void moverEsquerda() {
        if (pausado) return;
        
        Posicao posAtual = pecaAtual.getPosicao();
        pecaAtual.mover(-1, 0);
        if (!tabuleiro.podeMover(pecaAtual)) {
            pecaAtual.setPosicao(posAtual);
        }
    }
    
    public void moverDireita() {
        if (pausado) return;
        
        Posicao posAtual = pecaAtual.getPosicao();
        pecaAtual.mover(1, 0);
        if (!tabuleiro.podeMover(pecaAtual)) {
            pecaAtual.setPosicao(posAtual);
        }
    }
    
    public void rotacionar() {
        if (pausado) return;
        
        pecaAtual.rotacionar();
        if (!tabuleiro.podeMover(pecaAtual)) {
            pecaAtual.rotacionar();
            pecaAtual.rotacionar();
            pecaAtual.rotacionar();
        }
    }
    
    public void cairRapido() {
        if (pausado) return;
        
        while(moverBaixo()) {
        }
    }
    
    public boolean isPausado() {
        return pausado;
    }
    
    public void togglePausa() {
        if (emAndamento) {
            pausado = !pausado;
        }
    }
    
    public void pausar() {
        if (emAndamento) {
            pausado = true;
        }
    }
    
    public void despausar() {
        pausado = false;
    }
    
    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public Tetromino getPecaAtual() {
        return pecaAtual;
    }
    
    public Tetromino getProximaPeca() {
        return proximaPeca;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getNivel() {
        return nivel;
    }

    public boolean isEmAndamento() {
        return emAndamento;
    }
    
    public String getNomeJogador() {
        return nomeJogador;
    }
    
    public void setNomeJogador(String nomeJogador) {
        this.nomeJogador = nomeJogador;
    }
    
    public int getDelayJogo() {
        if (nivel > 20) return 100;
        return Math.max(100, 1000 - (nivel - 1) * 45);
    }
}