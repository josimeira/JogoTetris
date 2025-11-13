
package com.tetris.domain;

/**
 * Enum que define as configurações de dificuldade do jogo,
 * incluindo a velocidade de queda da peça (em milissegundos)
 * e o multiplicador de pontuação.
 */
public enum Difficulty {
    EASY("Fácil", 1000, 1.0),    // Queda a cada 1000ms (1 segundo)
    MEDIUM("Médio", 600, 1.5),    // Queda a cada 600ms
    HARD("Difícil", 300, 2.0);    // Queda a cada 300ms

    private final String name;
    private final int fallSpeed; // Velocidade de queda em ms
    private final double scoreMultiplier;

    Difficulty(String name, int fallSpeed, double scoreMultiplier) {
        this.name = name;
        this.fallSpeed = fallSpeed;
        this.scoreMultiplier = scoreMultiplier;
    }

    public String getName() {
        return name;
    }

    public int getFallSpeed() {
        return fallSpeed;
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }
}
