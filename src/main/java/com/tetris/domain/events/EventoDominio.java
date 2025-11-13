package com.tetris.domain.events;

/**
 * Interface base para todos os eventos de domínio do sistema
 */
public interface EventoDominio {
    /**
     * Retorna o timestamp de quando o evento ocorreu
     */
    long getTimestamp();
    
    /**
     * Retorna o tipo do evento
     */
    String getTipoEvento();
}