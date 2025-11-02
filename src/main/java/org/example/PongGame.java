package org.example;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class PongGame extends JPanel implements Runnable, KeyListener{
    static final int WIDTH = 800, HEIGHT = 600;

    Thread gameThread;

    int paddleWidth = 10, paddleHeight = 80;
    int leftY = HEIGHT/4 - paddleHeight/4;
    int rightY = HEIGHT/4 - paddleHeight/4;

    int leftScore = 0, rightScore = 0;

    int ballSize = 20;
    int ballX = WIDTH/2 - ballSize/2;
    int ballY = HEIGHT/2 - ballSize/2;
    int ballVelX = 4, ballVelY = 3;

    boolean upW = false, downS = false, upArrow = false, downArrow = false;

            public PongGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        start();
    }

    public void start() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        while (true) {
            update();
            repaint();
            try {
                Thread.sleep(1000 / 60); // ~60 FPS
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    void update() {
        // player movement
        if (upW) leftY -= 6;
        if (downS) leftY += 6;
        if (upArrow) rightY -= 6;
        if (downArrow) rightY += 6;

        leftY = Math.max(0, Math.min(HEIGHT - paddleHeight, leftY));
        rightY = Math.max(0, Math.min(HEIGHT - paddleHeight, rightY));

        // ball movement
        ballX += ballVelX;
        ballY += ballVelY;

        // bounce from top/bottom
        if (ballY <= 0 || ballY + ballSize >= HEIGHT) ballVelY = -ballVelY;

        // left paddle collision
        if (ballX <= paddleWidth && ballY + ballSize >= leftY && ballY <= leftY + paddleHeight) {
            ballVelX = Math.abs(ballVelX);
            int hit = (ballY + ballSize/2) - (leftY + paddleHeight/2);
            ballVelY = hit / 8;
            if (ballVelY == 0) ballVelY = (Math.random() < 0.5) ? 1 : -1;
        }

        // right paddle collision
        if (ballX + ballSize >= WIDTH - paddleWidth && ballY + ballSize >= rightY && ballY <= rightY + paddleHeight) {
            ballVelX = -Math.abs(ballVelX);
            int hit = (ballY + ballSize/2) - (rightY + paddleHeight/2);
            ballVelY = hit / 8;
            if (ballVelY == 0) ballVelY = (Math.random() < 0.5) ? 1 : -1;
        }

        // scoring
        if (ballX < 0) {
            rightScore++;
            resetBall();
        }
        if (ballX > WIDTH) {
            leftScore++;
            resetBall();
        }
    }

    void resetBall() {
        ballX = WIDTH/2 - ballSize/2;
        ballY = HEIGHT/2 - ballSize/2;
        ballVelX = (Math.random() < 0.5) ? 4 : -4;
        ballVelY = (int)(Math.random()*4 - 2);
        if (ballVelY == 0) ballVelY = 1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.WHITE);

        // paddles
        g2.fillRect(0, leftY, paddleWidth, paddleHeight);
        g2.fillRect(WIDTH - paddleWidth, rightY, paddleWidth, paddleHeight);

        // ball
        g2.fillOval(ballX, ballY, ballSize, ballSize);

        // center line
        for (int y = 0; y < HEIGHT; y += 30) {
            g2.fillRect(WIDTH/2 - 2, y, 4, 20);
        }

        // score
        g2.setFont(new Font("Arial", Font.BOLD, 36));
        g2.drawString(String.valueOf(leftScore), WIDTH/4, 50);
        g2.drawString(String.valueOf(rightScore), WIDTH*3/4, 50);
    }

    // KeyListener
    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W) upW = true;
        if (k == KeyEvent.VK_S) downS = true;
        if (k == KeyEvent.VK_UP) upArrow = true;
        if (k == KeyEvent.VK_DOWN) downArrow = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W) upW = false;
        if (k == KeyEvent.VK_S) downS = false;
        if (k == KeyEvent.VK_UP) upArrow = false;
        if (k == KeyEvent.VK_DOWN) downArrow = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Pong");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        PongGame game = new PongGame();
        frame.add(game);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
