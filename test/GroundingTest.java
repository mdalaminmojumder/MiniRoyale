package test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * SIMPLE GROUNDING TEST - Run this to verify physics work
 * If this works, the problem is in your main game integration
 */
public class GroundingTest extends JPanel implements ActionListener, KeyListener {
    
    int playerX = 200;
    int playerY = 100;
    double velocityX = 0;
    double velocityY = 0;
    final double GRAVITY = 0.8;
    final int GROUND_Y = 500;
    boolean onGround = false;
    boolean leftPressed = false;
    boolean rightPressed = false;
    Timer timer;
    
    public GroundingTest() {
        timer = new Timer(16, this);
        timer.start();
        addKeyListener(this);
        setFocusable(true);
        setBackground(new Color(135, 206, 250));
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (leftPressed) velocityX = -5;
        else if (rightPressed) velocityX = 5;
        else velocityX = 0;
        
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > 20) velocityY = 20;
        }
        
        playerY += (int)velocityY;
        
        if (playerY >= GROUND_Y) {
            playerY = GROUND_Y;
            velocityY = 0;
            onGround = true;
        } else {
            onGround = false;
        }
        
        playerX += (int)velocityX;
        if (playerX < 0) playerX = 0;
        if (playerX > 1200) playerX = 1200;
        
        repaint();
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(0, GROUND_Y, getWidth(), GROUND_Y);
        
        g2d.setColor(new Color(34, 139, 34));
        g2d.fillRect(0, GROUND_Y, getWidth(), 220);
        
        g2d.setColor(Color.RED);
        g2d.fillRect(playerX - 20, playerY - 60, 40, 60);
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Y: " + playerY + " | Ground: " + GROUND_Y + " | OnGround: " + onGround, 20, 30);
        g2d.drawString("A/D=Move W=Jump", 20, getHeight() - 20);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_A) leftPressed = true;
        if (e.getKeyCode() == KeyEvent.VK_D) rightPressed = true;
        if (e.getKeyCode() == KeyEvent.VK_W && onGround) {
            velocityY = -16;
            onGround = false;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_A) leftPressed = false;
        if (e.getKeyCode() == KeyEvent.VK_D) rightPressed = false;
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Grounding Test");
        GroundingTest test = new GroundingTest();
        frame.add(test);
        frame.setSize(1280, 720);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        test.requestFocus();
    }
}

