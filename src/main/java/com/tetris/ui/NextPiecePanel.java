package com.tetris.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Painel Swing para exibir a próxima peça do Tetris.
 * Requer acesso à classe aninhada PieceInstance dentro de TetrisGame.
 * Para evitar circularidade de classes, TetrisGame.PieceInstance é referenciado
 * via casting.
 */
public class NextPiecePanel extends JPanel {

    // Tamanho do bloco deve ser o mesmo usado em TetrisGame para consistência
    private final int BLOCK_SIZE = 30;
    private TetrisGame.PieceInstance nextPiece;

    public NextPiecePanel() {
        // O painel precisa ser grande o suficiente para exibir qualquer peça 4x4
        int preferredSize = 4 * BLOCK_SIZE + 20; // 4 blocos + margem
        setPreferredSize(new Dimension(preferredSize, preferredSize));
        setBackground(Color.DARK_GRAY.darker()); // Cor de fundo para contraste
    }

    /**
     * Define a próxima peça a ser desenhada e solicita uma nova pintura.
     * O objeto deve ser um PieceInstance (classe aninhada de TetrisGame).
     */
    public void setNextPiece(Object piece) {
        try {
            this.nextPiece = (TetrisGame.PieceInstance) piece;
            repaint();
        } catch (ClassCastException e) {
            System.err.println("Objeto inválido passado para NextPiecePanel: Não é um TetrisGame.PieceInstance.");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Inter", Font.BOLD, 18));
        g2d.drawString("PRÓXIMA PEÇA:", 10, 25);

        if (nextPiece == null) return;

        int[][] shape = nextPiece.getShape();
        Color color = nextPiece.getColor();
        int rows = shape.length;
        int cols = shape[0].length;

        // Centraliza o desenho da peça no painel (ajuste manual)
        int offsetX = (getWidth() - (cols * BLOCK_SIZE)) / 2;
        int offsetY = 40; // Abaixo do texto "PRÓXIMA PEÇA"

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (shape[row][col] != 0) {
                    drawBlock(g2d, offsetX + col * BLOCK_SIZE, offsetY + row * BLOCK_SIZE, color);
                }
            }
        }
    }

    /**
     * Desenha um único bloco na posição de tela fornecida.
     * (Lógica de desenho copiada de TetrisGame para consistência visual)
     */
    private void drawBlock(Graphics2D g2d, int screenX, int screenY, Color color) {
        // Desenha o bloco principal
        g2d.setColor(color);
        g2d.fillRect(screenX, screenY, BLOCK_SIZE, BLOCK_SIZE);

        // Desenha a borda (efeito 3D)
        g2d.setColor(color.darker().darker()); // Sombra
        g2d.drawRect(screenX, screenY, BLOCK_SIZE, BLOCK_SIZE);

        // Destaque (Light)
        g2d.setColor(color.brighter());
        g2d.drawLine(screenX + 1, screenY + 1, screenX + BLOCK_SIZE - 2, screenY + 1);
        g2d.drawLine(screenX + 1, screenY + 1, screenX + 1, screenY + BLOCK_SIZE - 2);
    }
}
