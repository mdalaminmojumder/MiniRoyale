package game;

import javax.swing.*;
import java.awt.*;

/**
 * Main game panel with custom rendering and animations
 */
public class GamePanel extends JPanel {
    private GameEngine gameEngine;
    private Timer gameTimer;
    
    private static final Color SKY_TOP = new Color(135, 206, 250);
    private static final Color SKY_BOTTOM = new Color(176, 224, 230);
    private static final Color GROUND_COLOR = new Color(101, 67, 33);
    private static final Color GRASS_COLOR = new Color(34, 139, 34);
    
    private int cloudOffset = 0;
    
    public GamePanel(GameEngine engine) {
        this.gameEngine = engine;
        setPreferredSize(new Dimension(1280, 720));
        setBackground(SKY_TOP);
        
        // Game loop - 60 FPS
        gameTimer = new Timer(16, e -> {
            gameEngine.update();
            repaint();
        });
        gameTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Enable anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw background
        drawBackground(g2d);
        
        // Draw players
        drawPlayer(g2d, gameEngine.getHumanPlayer(), true);
        drawPlayer(g2d, gameEngine.getAIPlayer(), false);
        
        // Draw projectiles
        for (Projectile proj : gameEngine.getProjectiles()) {
            proj.render(g2d);
        }
        
        // Draw particles
        for (Particle particle : gameEngine.getParticles()) {
            particle.render(g2d);
        }
        
        // Draw UI overlays
        drawHealthBars(g2d);
        drawPlayerInfo(g2d);
        
        // Update cloud animation
        cloudOffset = (cloudOffset + 1) % 2000;
    }
    
    private void drawBackground(Graphics2D g2d) {
        // Sky gradient
        GradientPaint skyGradient = new GradientPaint(
            0, 0, SKY_TOP,
            0, 500, SKY_BOTTOM
        );
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, getWidth(), 500);
        
        // Animated clouds
        g2d.setColor(new Color(255, 255, 255, 100));
        drawCloud(g2d, 100 - cloudOffset / 4, 80);
        drawCloud(g2d, 400 - cloudOffset / 3, 120);
        drawCloud(g2d, 800 - cloudOffset / 5, 60);
        drawCloud(g2d, 1100 - cloudOffset / 4, 100);
        
        // Ground
        g2d.setColor(GRASS_COLOR);
        g2d.fillRect(0, 500, getWidth(), 220);
        
        // Ground detail
        g2d.setColor(GROUND_COLOR);
        g2d.fillRect(0, 600, getWidth(), 120);
        
        // Grass tufts
        g2d.setColor(new Color(50, 150, 50));
        for (int i = 0; i < getWidth(); i += 40) {
            int offset = (i / 10) % 5;
            g2d.fillOval(i + offset, 495, 15, 10);
        }
    }
    
    private void drawCloud(Graphics2D g2d, int x, int y) {
        // Wrap around
        if (x < -100) x += getWidth() + 200;
        
        g2d.fillOval(x, y, 60, 40);
        g2d.fillOval(x + 30, y - 10, 70, 50);
        g2d.fillOval(x + 60, y, 60, 40);
    }
    
    private void drawPlayer(Graphics2D g2d, Player player, boolean facingRight) {
        int x = player.getX();
        int y = player.getY();
        int state = player.getCurrentState();
        double animProgress = player.getAnimationProgress();
        int frame = player.getAnimationFrame();
        
        // Draw shield effect if defending
        if (player.isDefending() || state == Player.DEFENDING) {
            drawShieldEffect(g2d, x, y);
        }
        
        // Draw stick figure character
        drawStickFigure(g2d, x, y, state, animProgress, frame, facingRight);
        
        // Draw weapon indicator
        if (player.getCurrentWeapon() != null) {
            drawWeapon(g2d, x, y, player.getCurrentWeapon(), facingRight);
        }
    }
    
    private void drawStickFigure(Graphics2D g2d, int x, int y, int state, 
                                  double animProgress, int frame, boolean facingRight) {
        g2d.setStroke(new BasicStroke(4));
        g2d.setColor(Color.BLACK);
        
        // Head
        int headX = x;
        int headY = y - 80;
        
        // Head bob based on state - reduced for stability
        if (state == Player.HIT) {
            headX += (int)(Math.sin(animProgress * Math.PI * 2) * 3);
        } else if (state == Player.ATTACKING) {
            headY -= (int)(Math.sin(animProgress * Math.PI) * 2);
        }
        
        g2d.fillOval(headX - 15, headY - 15, 30, 30);
        
        // Eyes
        g2d.setColor(Color.WHITE);
        if (state == Player.DEFEAT) {
            // X eyes for defeat
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(headX - 8, headY - 5, headX - 3, headY);
            g2d.drawLine(headX - 8, headY, headX - 3, headY - 5);
            g2d.drawLine(headX + 3, headY - 5, headX + 8, headY);
            g2d.drawLine(headX + 3, headY, headX + 8, headY - 5);
        } else {
            g2d.fillOval(headX - 8, headY - 5, 5, 5);
            g2d.fillOval(headX + 3, headY - 5, 5, 5);
        }
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(4));
        
        // Body
        int bodyTop = y - 50;
        int bodyBottom = y - 10;
        g2d.drawLine(x, bodyTop, x, bodyBottom);
        
        // Arms
        int armY = y - 35;
        int armAngle = (int)(Math.sin(frame * 0.05) * 5);
        
        if (state == Player.ATTACKING) {
            // Attack pose - arm extended
            int direction = facingRight ? 1 : -1;
            g2d.drawLine(x, armY, x + (40 * direction), armY - 10);
            g2d.drawLine(x, armY, x - (20 * direction), armY + 5);
        } else if (state == Player.DEFENDING) {
            // Defensive pose - arms up
            g2d.drawLine(x, armY, x - 25, armY - 20);
            g2d.drawLine(x, armY, x + 25, armY - 20);
        } else if (state == Player.VICTORY) {
            // Victory pose - arms up
            g2d.drawLine(x, armY, x - 30, y - 70);
            g2d.drawLine(x, armY, x + 30, y - 70);
        } else {
            // Idle/walking animation
            g2d.drawLine(x, armY, x - 25, armY + armAngle);
            g2d.drawLine(x, armY, x + 25, armY - armAngle);
        }
        
        // Legs - reduced movement for stability
        int legAngle = (int)(Math.sin(frame * 0.08) * 8);
        
        if (state == Player.DEFEAT) {
            // Fallen pose
            g2d.drawLine(x, bodyBottom, x - 30, bodyBottom + 20);
            g2d.drawLine(x, bodyBottom, x + 30, bodyBottom + 20);
        } else {
            // Standing/walking
            g2d.drawLine(x, bodyBottom, x - 15, y + 30 + legAngle);
            g2d.drawLine(x, bodyBottom, x + 15, y + 30 - legAngle);
        }
    }
    
    private void drawWeapon(Graphics2D g2d, int x, int y, Weapon weapon, boolean facingRight) {
        int direction = facingRight ? 1 : -1;
        
        if (weapon.getType().equals("RANGED")) {
            // Draw gun
            g2d.setColor(new Color(64, 64, 64));
            g2d.fillRect(x + (20 * direction), y - 40, 25 * direction, 8);
            g2d.fillRect(x + (15 * direction), y - 45, 10 * direction, 15);
        } else if (weapon.getType().equals("MELEE")) {
            // Draw knife
            g2d.setColor(new Color(192, 192, 192));
            int[] xPoints = {x + (15 * direction), x + (30 * direction), x + (20 * direction)};
            int[] yPoints = {y - 35, y - 35, y - 50};
            g2d.fillPolygon(xPoints, yPoints, 3);
        }
    }
    
    private void drawShieldEffect(Graphics2D g2d, int x, int y) {
        g2d.setColor(new Color(255, 215, 0, 80));
        g2d.setStroke(new BasicStroke(3));
        
        for (int i = 0; i < 3; i++) {
            int radius = 50 + (i * 10);
            g2d.drawOval(x - radius / 2, y - 50 - radius / 2, radius, radius);
        }
    }
    
    private void drawHealthBars(Graphics2D g2d) {
        // Human player health bar
        drawHealthBar(g2d, gameEngine.getHumanPlayer(), 50, 30);
        
        // AI player health bar
        drawHealthBar(g2d, gameEngine.getAIPlayer(), getWidth() - 350, 30);
    }
    
    private void drawHealthBar(Graphics2D g2d, Player player, int x, int y) {
        int barWidth = 300;
        int barHeight = 30;
        
        // Background
        g2d.setColor(new Color(40, 40, 40));
        g2d.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
        
        // Health fill
        double healthPercent = (double) player.getHealth() / player.getMaxHealth();
        int fillWidth = (int) (barWidth * healthPercent);
        
        Color healthColor;
        if (healthPercent > 0.6) {
            healthColor = new Color(0, 255, 100);
        } else if (healthPercent > 0.3) {
            healthColor = new Color(255, 200, 0);
        } else {
            healthColor = new Color(255, 50, 50);
        }
        
        g2d.setColor(healthColor);
        g2d.fillRoundRect(x, y, fillWidth, barHeight, 10, 10);
        
        // Border
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, barWidth, barHeight, 10, 10);
        
        // HP text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial Black", Font.BOLD, 14));
        String hpText = player.getHealth() + " / " + player.getMaxHealth();
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (barWidth - fm.stringWidth(hpText)) / 2;
        int textY = y + (barHeight + fm.getAscent()) / 2 - 2;
        g2d.drawString(hpText, textX, textY);
    }
    
    private void drawPlayerInfo(Graphics2D g2d) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        // Human player info
        g2d.setColor(Color.WHITE);
        g2d.drawString(gameEngine.getHumanPlayer().getName(), 50, 20);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2d.drawString("Level " + gameEngine.getHumanPlayer().getLevel() + 
                      " | XP: " + gameEngine.getHumanPlayer().getExperience() + "/100", 50, 70);
        
        // AI player info
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2d.drawString(gameEngine.getAIPlayer().getName(), getWidth() - 350, 20);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2d.drawString("Level " + gameEngine.getAIPlayer().getLevel() + 
                      " | XP: " + gameEngine.getAIPlayer().getExperience() + "/100", 
                      getWidth() - 350, 70);
        
        // Turn indicator
        if (!gameEngine.isGameOver()) {
            g2d.setFont(new Font("Arial Black", Font.BOLD, 20));
            String turnText = gameEngine.isPlayerTurn() ? "YOUR TURN" : "AI TURN";
            Color turnColor = gameEngine.isPlayerTurn() ? 
                new Color(0, 255, 170) : new Color(255, 100, 100);
            g2d.setColor(turnColor);
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(turnText, (getWidth() - fm.stringWidth(turnText)) / 2, 30);
        }
    }
    
    public void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }
}

