package test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * TEST ALL CONTROLS: W, D, A, F, Z, G, SPACE
 * This will show which keys are being pressed
 */
public class ControlTest extends JPanel implements ActionListener, KeyListener {
    
    int playerX = 200;
    int playerY = 100;
    double velocityX = 0;
    double velocityY = 0;
    final double GRAVITY = 0.8;
    final int GROUND_Y = 500;
    boolean onGround = false;
    
    // Control states
    boolean wPressed = false;      // Jump
    boolean aPressed = false;      // Backward
    boolean dPressed = false;      // Forward
    boolean fPressed = false;      // Run
    boolean zPressed = false;      // Crouch
    boolean gPressed = false;      // Switch weapon
    boolean spacePressed = false;  // Shoot
    
    // Movement speeds
    double walkSpeed = 4.0;
    double runSpeed = 7.0;
    double crouchSpeed = 2.0;
    
    String currentWeapon = "Knife";
    Timer timer;
    
    public ControlTest() {
        timer = new Timer(16, this);
        timer.start();
        addKeyListener(this);
        setFocusable(true);
        setBackground(new Color(135, 206, 250));
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        // Determine movement speed
        double moveSpeed = walkSpeed;
        if (fPressed) {
            moveSpeed = runSpeed;
        } else if (zPressed) {
            moveSpeed = crouchSpeed;
        }
        
        // Horizontal movement
        if (aPressed) {
            velocityX = -moveSpeed;
        } else if (dPressed) {
            velocityX = moveSpeed;
        } else {
            velocityX = 0;
        }
        
        // Apply gravity
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > 20) velocityY = 20;
        }
        
        // Update Y position
        playerY += (int)velocityY;
        
        // Ground collision
        if (playerY >= GROUND_Y) {
            playerY = GROUND_Y;
            velocityY = 0;
            onGround = true;
        } else {
            onGround = false;
        }
        
        // Update X position
        playerX += (int)velocityX;
        if (playerX < 50) playerX = 50;
        if (playerX > 1200) playerX = 1200;
        
        repaint();
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw ground
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(0, GROUND_Y, getWidth(), GROUND_Y);
        
        g2d.setColor(new Color(34, 139, 34));
        g2d.fillRect(0, GROUND_Y, getWidth(), 220);
        
        // Draw player
        Color playerColor = Color.RED;
        if (fPressed) playerColor = new Color(255, 100, 0); // Orange when running
        if (zPressed) playerColor = Color.BLUE; // Blue when crouching
        
        g2d.setColor(playerColor);
        int height = zPressed ? 40 : 60; // Shorter when crouching
        g2d.fillRect(playerX - 20, playerY - height, 40, height);
        
        // Draw weapon indicator
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString(currentWeapon, playerX - 20, playerY - height - 10);
        
        // Draw shooting indicator
        if (spacePressed) {
            g2d.setColor(Color.ORANGE);
            g2d.fillOval(playerX + 25, playerY - 30, 15, 15);
            g2d.drawString("BANG!", playerX + 45, playerY - 25);
        }
        
        // Draw control status - LEFT SIDE
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("=== CONTROL TEST ===", 20, 30);
        
        int y = 60;
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        
        // W key
        g2d.setColor(wPressed ? Color.GREEN : Color.RED);
        g2d.drawString("W - Jump: " + (wPressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        y += 30;
        
        // A key
        g2d.setColor(aPressed ? Color.GREEN : Color.RED);
        g2d.drawString("A - Backward: " + (aPressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        y += 30;
        
        // D key
        g2d.setColor(dPressed ? Color.GREEN : Color.RED);
        g2d.drawString("D - Forward: " + (dPressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        y += 30;
        
        // F key
        g2d.setColor(fPressed ? Color.GREEN : Color.RED);
        g2d.drawString("F - Run: " + (fPressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        y += 30;
        
        // Z key
        g2d.setColor(zPressed ? Color.GREEN : Color.RED);
        g2d.drawString("Z - Crouch: " + (zPressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        y += 30;
        
        // G key
        g2d.setColor(gPressed ? Color.GREEN : Color.RED);
        g2d.drawString("G - Switch Weapon: " + (gPressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        y += 30;
        
        // SPACE key
        g2d.setColor(spacePressed ? Color.GREEN : Color.RED);
        g2d.drawString("SPACE - Shoot: " + (spacePressed ? "PRESSED ✓" : "Not Pressed"), 20, y);
        
        // Draw status info - RIGHT SIDE
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        int rightX = 500;
        int rightY = 60;
        
        g2d.drawString("=== STATUS ===", rightX, 30);
        g2d.drawString("Position: (" + playerX + ", " + playerY + ")", rightX, rightY);
        rightY += 30;
        g2d.drawString("On Ground: " + onGround, rightX, rightY);
        rightY += 30;
        g2d.drawString("Speed: " + String.format("%.1f", Math.abs(velocityX)), rightX, rightY);
        rightY += 30;
        g2d.drawString("Weapon: " + currentWeapon, rightX, rightY);
        rightY += 30;
        
        String mode = "Walking";
        if (fPressed) mode = "RUNNING";
        if (zPressed) mode = "Crouching";
        g2d.drawString("Mode: " + mode, rightX, rightY);
        
        // Instructions at bottom
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("Press each key to test! Green = Working, Red = Not Working", 20, getHeight() - 20);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        // W - Jump
        if (key == KeyEvent.VK_W) {
            wPressed = true;
            if (onGround) {
                velocityY = -16;
                onGround = false;
            }
        }
        
        // A - Backward
        if (key == KeyEvent.VK_A) {
            aPressed = true;
        }
        
        // D - Forward
        if (key == KeyEvent.VK_D) {
            dPressed = true;
        }
        
        // F - Run
        if (key == KeyEvent.VK_F) {
            fPressed = true;
        }
        
        // Z - Crouch
        if (key == KeyEvent.VK_Z) {
            zPressed = true;
        }
        
        // G - Switch weapon
        if (key == KeyEvent.VK_G) {
            gPressed = true;
            // Toggle weapon
            if (currentWeapon.equals("Knife")) {
                currentWeapon = "Gun";
            } else {
                currentWeapon = "Knife";
            }
        }
        
        // SPACE - Shoot
        if (key == KeyEvent.VK_SPACE) {
            spacePressed = true;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (key == KeyEvent.VK_W) wPressed = false;
        if (key == KeyEvent.VK_A) aPressed = false;
        if (key == KeyEvent.VK_D) dPressed = false;
        if (key == KeyEvent.VK_F) fPressed = false;
        if (key == KeyEvent.VK_Z) zPressed = false;
        if (key == KeyEvent.VK_G) gPressed = false;
        if (key == KeyEvent.VK_SPACE) spacePressed = false;
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Control Test - W, D, A, F, Z, G, SPACE");
        ControlTest test = new ControlTest();
        frame.add(test);
        frame.setSize(1280, 720);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        test.requestFocus();
        
        System.out.println("=== CONTROL TEST STARTED ===");
        System.out.println("Press each key to test:");
        System.out.println("W = Jump");
        System.out.println("A = Move Backward");
        System.out.println("D = Move Forward");
        System.out.println("F = Run (faster)");
        System.out.println("Z = Crouch (slower)");
        System.out.println("G = Switch Weapon");
        System.out.println("SPACE = Shoot");
    }
}

