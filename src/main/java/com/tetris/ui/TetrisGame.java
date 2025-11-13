package com.tetris.ui;

import com.tetris.domain.Difficulty;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.Random;

/**
 * Painel principal do jogo Tetris. Contém a grade, a lógica de queda,
 * movimento, rotação, colisão, e pontuação.
 */
public class TetrisGame extends JPanel {

    // --- Configurações do Jogo ---
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    private static final int BLOCK_SIZE = 30; // Tamanho em pixels de cada bloco
    private static final Color EMPTY_COLOR = new Color(20, 20, 20); // Cor de fundo da grade

    private final Difficulty difficulty;
    private final Random random = new Random();

    // --- Estado do Jogo ---
    // A grade do jogo: 0 para vazio, 1-7 para blocos coloridos fixados
    private int[][] board; 
    private PieceInstance currentPiece;
    private PieceInstance nextPiece;
    private Timer gameTimer;
    private boolean isPaused = false;
    private boolean isGameOver = false;

    // --- Pontuação e UI ---
    private long score = 0;
    private int linesCleared = 0;
    private int level = 1;

    // Referências para os componentes UI (para Main.java atualizar)
    private JLabel scoreLabel;
    private JLabel levelLabel;
    private NextPiecePanel nextPiecePanel;
    
    // --- Construtor ---
    public TetrisGame(Difficulty difficulty) {
        this.difficulty = difficulty;
        initBoard();
        
        // Define o tamanho preferencial do painel
        setPreferredSize(new Dimension(BOARD_WIDTH * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE));
        setBackground(EMPTY_COLOR);
        
        // Adiciona o listener para controle do teclado
        addKeyListener(new GameKeyAdapter());
        setFocusable(true);
    }
    
    // --- Métodos de Inicialização e Controle ---

    private void initBoard() {
        board = new int[BOARD_HEIGHT][BOARD_WIDTH];
        // Inicializa todas as células como vazias (0)
        for (int[] row : board) {
            Arrays.fill(row, 0);
        }
        spawnNewPiece();
    }

    /**
     * Inicia o timer do jogo (início do loop de queda).
     */
    public void start() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
        
        // O tempo de queda é baseado na dificuldade
        gameTimer = new Timer(difficulty.getFallSpeed(), new GameLoopListener());
        gameTimer.start();
    }
    
    /**
     * Listener principal do timer (controla a queda da peça e o loop do jogo).
     */
    private class GameLoopListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!isPaused && !isGameOver) {
                moveDown();
            }
            repaint(); // Repinta a cada tick do timer
        }
    }

    // --- Métodos de Setter (Chamados por Main.java) ---

    public void setNextPiecePanel(NextPiecePanel nextPiecePanel) {
        this.nextPiecePanel = nextPiecePanel;
        this.nextPiecePanel.setNextPiece(nextPiece);
    }

    public void setScoreLabel(JLabel scoreLabel) {
        this.scoreLabel = scoreLabel;
    }

    public void setLevelLabel(JLabel levelLabel) {
        this.levelLabel = levelLabel;
    }

    // --- Lógica do Jogo (Movimento, Colisão, Queda) ---

    /**
     * Tenta mover a peça atual para as coordenadas (newX, newY).
     */
    private boolean tryMove(int newX, int newY, int[][] newShape) {
        int rows = newShape.length;
        int cols = newShape[0].length;

        // Verifica a colisão com bordas e blocos fixados
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (newShape[row][col] != 0) {
                    int boardX = newX + col;
                    int boardY = newY + row;

                    // 1. Colisão Horizontal ou Vertical com Bordas
                    if (boardX < 0 || boardX >= BOARD_WIDTH || boardY >= BOARD_HEIGHT) {
                        return false;
                    }

                    // 2. Colisão com o Teto (Permitido, mas sinaliza Game Over se for queda)
                    if (boardY < 0) continue; 
                    
                    // 3. Colisão com Bloco Fixado
                    if (board[boardY][boardX] != 0) {
                        return false;
                    }
                }
            }
        }

        // Se o movimento for válido, atualiza a posição e a forma
        currentPiece.x = newX;
        currentPiece.y = newY;
        currentPiece.shape = newShape;
        return true;
    }
    
    /**
     * Tenta mover a peça para baixo. Fixa a peça se colidir.
     */
    private void moveDown() {
        if (!tryMove(currentPiece.x, currentPiece.y + 1, currentPiece.shape)) {
            // Se não conseguiu mover para baixo, a peça deve ser fixada
            fixPiece();
            
            // Verifica linhas completas
            int lines = clearLines();
            updateScore(lines);
            
            // Tenta gerar a próxima peça
            spawnNewPiece();

            // Verifica Game Over (se a nova peça não puder se mover)
            if (!tryMove(currentPiece.x, currentPiece.y, currentPiece.shape)) {
                gameOver();
            }
        }
    }
    
    /**
     * Move a peça para a esquerda.
     */
    private void moveLeft() {
        if (isPaused || isGameOver) return;
        tryMove(currentPiece.x - 1, currentPiece.y, currentPiece.shape);
        repaint();
    }

    /**
     * Move a peça para a direita.
     */
    private void moveRight() {
        if (isPaused || isGameOver) return;
        tryMove(currentPiece.x + 1, currentPiece.y, currentPiece.shape);
        repaint();
    }
    
    /**
     * Gira a peça atual (em sentido horário).
     */
    private void rotate() {
        if (isPaused || isGameOver) return;
        
        int[][] currentShape = currentPiece.shape;
        int rows = currentShape.length;
        int cols = currentShape[0].length;
        
        // Cria a nova forma (rotacionada)
        int[][] newShape = new int[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                newShape[j][rows - 1 - i] = currentShape[i][j];
            }
        }
        
        // Tenta rotacionar (sem wall kick simples, só tenta mover se não colidir)
        if (tryMove(currentPiece.x, currentPiece.y, newShape)) {
            // Rotação bem-sucedida
        } else {
            // Tenta pequenos deslocamentos (wall kick simplificado)
            if (tryMove(currentPiece.x + 1, currentPiece.y, newShape)) return;
            if (tryMove(currentPiece.x - 1, currentPiece.y, newShape)) return;
            if (tryMove(currentPiece.x, currentPiece.y - 1, newShape)) return; // Tenta descer
        }
        
        repaint();
    }

    /**
     * Fixa a peça atual na grade do jogo.
     */
    private void fixPiece() {
        int rows = currentPiece.shape.length;
        int cols = currentPiece.shape[0].length;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (currentPiece.shape[row][col] != 0) {
                    int boardY = currentPiece.y + row;
                    int boardX = currentPiece.x + col;

                    if (boardY >= 0 && boardY < BOARD_HEIGHT && boardX >= 0 && boardX < BOARD_WIDTH) {
                        // O valor do bloco é o índice do Tetromino (1-7)
                        board[boardY][boardX] = currentPiece.type.ordinal() + 1;
                    }
                }
            }
        }
    }
    
    /**
     * Move a peça atual o mais rápido possível para baixo (hard drop).
     */
    private void hardDrop() {
        if (isPaused || isGameOver) return;
        
        int dropDistance = 0;
        // Calcula a distância máxima de queda
        while (tryMove(currentPiece.x, currentPiece.y + dropDistance + 1, currentPiece.shape)) {
            dropDistance++;
        }
        
        if (dropDistance > 0) {
            // Move a peça para a posição final
            currentPiece.y += dropDistance;
            score += dropDistance * level; // Pontua o hard drop
            updateUI(); 
        }

        // Fixa imediatamente após o hard drop
        fixPiece();
        int lines = clearLines();
        updateScore(lines);
        spawnNewPiece();

        // Verifica Game Over
        if (!tryMove(currentPiece.x, currentPiece.y, currentPiece.shape)) {
            gameOver();
        }
        
        repaint();
    }


    /**
     * Verifica e limpa as linhas completas.
     * @return O número de linhas limpas.
     */
    private int clearLines() {
        int lines = 0;
        
        for (int row = BOARD_HEIGHT - 1; row >= 0; row--) {
            boolean isFull = true;
            for (int col = 0; col < BOARD_WIDTH; col++) {
                if (board[row][col] == 0) {
                    isFull = false;
                    break;
                }
            }

            if (isFull) {
                lines++;
                // Move todas as linhas acima para baixo
                for (int k = row; k > 0; k--) {
                    board[k] = board[k - 1];
                }
                // A linha do topo se torna vazia
                board[0] = new int[BOARD_WIDTH];
                row++; // Verifica a mesma linha novamente, pois a linha acima caiu
            }
        }
        return lines;
    }
    
    /**
     * Atualiza a pontuação e o nível baseado nas linhas limpas.
     */
    private void updateScore(int lines) {
        if (lines == 0) return;

        // Base score: 100 * linhas, 300 * 2 linhas, 500 * 3 linhas, 800 * 4 linhas
        int baseScore = 0;
        switch (lines) {
            case 1: baseScore = 100; break;
            case 2: baseScore = 300; break;
            case 3: baseScore = 500; break;
            case 4: baseScore = 800; break; // Tetris!
        }
        
        // Aplica o multiplicador de dificuldade e nível
        score += Math.round(baseScore * difficulty.getScoreMultiplier() * level);
        linesCleared += lines;
        
        // Lógica simples de aumento de nível (a cada 10 linhas)
        int newLevel = (linesCleared / 10) + 1;
        if (newLevel > level) {
            level = newLevel;
            // Aumenta a velocidade do jogo
            updateGameSpeed();
        }
        
        updateUI();
    }
    
    /**
     * Atualiza a velocidade do Timer baseada no novo nível.
     */
    private void updateGameSpeed() {
        // Reduz o delay baseado no nível
        int newDelay = (int) (difficulty.getFallSpeed() / Math.pow(1.1, level - 1));
        newDelay = Math.max(newDelay, 50); // Mínimo de 50ms (muito rápido!)

        if (gameTimer != null) {
            gameTimer.setDelay(newDelay);
        }
    }
    
    /**
     * Atualiza os rótulos de pontuação e nível na barra lateral.
     */
    private void updateUI() {
        if (scoreLabel != null) {
            scoreLabel.setText("Pontuação: " + score);
        }
        if (levelLabel != null) {
            levelLabel.setText("Nível: " + level);
        }
        if (nextPiecePanel != null) {
             nextPiecePanel.setNextPiece(nextPiece);
        }
    }

    /**
     * Gera uma nova peça para ser a próxima peça (fila) e move a próxima
     * peça para a posição atual.
     */
    private void spawnNewPiece() {
        if (nextPiece == null) {
            // Se for a primeira vez, gera a próxima e a atual
            currentPiece = generateRandomPiece();
            nextPiece = generateRandomPiece();
        } else {
            // Move a próxima peça para a peça atual
            currentPiece = nextPiece;
            // Gera uma nova peça para a fila
            nextPiece = generateRandomPiece();
        }
        
        // Posiciona a nova peça no topo e centro
        currentPiece.x = (BOARD_WIDTH / 2) - (currentPiece.shape[0].length / 2);
        currentPiece.y = 0;
        
        // Atualiza o painel da próxima peça
        updateUI();
    }
    
    /**
     * Cria uma PieceInstance aleatória.
     */
    private PieceInstance generateRandomPiece() {
        Tetromino[] allTypes = Tetromino.values();
        Tetromino type = allTypes[random.nextInt(allTypes.length)];
        return new PieceInstance(type);
    }

    /**
     * Altera o estado do jogo para Game Over.
     */
    private void gameOver() {
        isGameOver = true;
        if (gameTimer != null) {
            gameTimer.stop();
        }
        JOptionPane.showMessageDialog(this, 
                                      "FIM DE JOGO!\nSua Pontuação Final: " + score + "\nLinhas: " + linesCleared, 
                                      "Game Over", 
                                      JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Alterna o estado de pausa do jogo.
     */
    private void togglePause() {
        if (isGameOver) return;
        isPaused = !isPaused;
        
        if (isPaused) {
            gameTimer.stop();
            repaint(); // Para desenhar a tela de pausa
        } else {
            gameTimer.start();
        }
    }


    // --- Desenho (Rendering) ---

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // 1. Desenha a Grade Fixada (Matriz 'board')
        drawFixedBlocks(g2d);
        
        // 2. Desenha a Peça Atual
        if (currentPiece != null && !isGameOver) {
            drawCurrentPiece(g2d);
        }
        
        // 3. Desenha a Tela de Pausa ou Game Over (se aplicável)
        if (isPaused) {
            drawOverlay(g2d, "PAUSA (Pressione P para Continuar)");
        }
        if (isGameOver) {
            drawOverlay(g2d, "FIM DE JOGO");
        }
        
        // Borda da grade (opcional, para definir o limite visual)
        g2d.setColor(Color.WHITE);
        g2d.drawRect(0, 0, BOARD_WIDTH * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE);
    }
    
    /**
     * Desenha todos os blocos já fixados na grade.
     */
    private void drawFixedBlocks(Graphics2D g2d) {
        for (int row = 0; row < BOARD_HEIGHT; row++) {
            for (int col = 0; col < BOARD_WIDTH; col++) {
                int blockType = board[row][col];
                if (blockType != 0) {
                    // Mapeia o índice (1-7) para a cor correta do Tetromino
                    Color color = Tetromino.values()[blockType - 1].color;
                    int x = col * BLOCK_SIZE;
                    int y = row * BLOCK_SIZE;
                    drawBlock(g2d, x, y, color);
                }
            }
        }
    }
    
    /**
     * Desenha a peça que está caindo.
     */
    private void drawCurrentPiece(Graphics2D g2d) {
        int rows = currentPiece.shape.length;
        int cols = currentPiece.shape[0].length;
        Color color = currentPiece.getColor();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (currentPiece.shape[row][col] != 0) {
                    int x = (currentPiece.x + col) * BLOCK_SIZE;
                    int y = (currentPiece.y + row) * BLOCK_SIZE;
                    
                    // Desenha apenas se o bloco estiver visível na tela
                    if (y >= 0) { 
                        drawBlock(g2d, x, y, color);
                    }
                }
            }
        }
    }
    
    /**
     * Desenha um único bloco na posição de tela fornecida com efeito 3D.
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
    
    /**
     * Desenha uma sobreposição de texto para Pausa ou Game Over.
     */
    private void drawOverlay(Graphics2D g2d, String message) {
        // Fundo semitransparente
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Texto
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Inter", Font.BOLD, 36));
        
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        
        g2d.drawString(message, x, y);
    }
    
    // --- Controle de Teclado ---

    private class GameKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (isGameOver) return;
            
            int key = e.getKeyCode();

            switch (key) {
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    if (!isPaused) moveLeft();
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    if (!isPaused) moveRight();
                    break;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                    if (!isPaused) moveDown(); // Queda suave
                    break;
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                    if (!isPaused) rotate();
                    break;
                case KeyEvent.VK_SPACE:
                    if (!isPaused) hardDrop(); // Queda brusca
                    break;
                case KeyEvent.VK_P:
                    togglePause();
                    break;
            }
        }
    }


    // --- Classes Aninhadas ---

    /**
     * Define as 7 formas de Tetromino, suas cores e matrizes iniciais.
     * O índice (ordinal) + 1 é usado como valor de ID na grade (board).
     */
    private enum Tetromino {
        I(new int[][]{{1, 1, 1, 1}}, Color.CYAN),
        J(new int[][]{{1, 0, 0}, {1, 1, 1}}, Color.BLUE),
        L(new int[][]{{0, 0, 1}, {1, 1, 1}}, Color.ORANGE),
        O(new int[][]{{1, 1}, {1, 1}}, Color.YELLOW),
        S(new int[][]{{0, 1, 1}, {1, 1, 0}}, Color.GREEN),
        T(new int[][]{{0, 1, 0}, {1, 1, 1}}, new Color(128, 0, 128)), // Púrpura
        Z(new int[][]{{1, 1, 0}, {0, 1, 1}}, Color.RED);

        private final int[][] initialShape;
        private final Color color;

        Tetromino(int[][] shape, Color color) {
            this.initialShape = shape;
            this.color = color;
        }
    }

    /**
     * Representa uma instância específica de uma peça em queda (posição e rotação).
     */
    public class PieceInstance {
        private final Tetromino type;
        private int x; // Posição X no tabuleiro (coluna)
        private int y; // Posição Y no tabuleiro (linha)
        private int[][] shape; // Forma atual (rotacionada)

        public PieceInstance(Tetromino type) {
            this.type = type;
            this.shape = type.initialShape;
            this.x = 0;
            this.y = 0;
        }

        // Métodos Getters
        public int[][] getShape() { return shape; }
        public Color getColor() { return type.color; }
        // Outros getters podem ser adicionados se necessário
    }
}