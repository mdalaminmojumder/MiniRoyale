package game;

import javax.swing.*;
import java.awt.*;

/**
 * Enhanced game panel with full character control and physics rendering
 */
public class EnhancedGamePanel extends JPanel {
    private EnhancedGameEngine gameEngine;
    private Timer gameTimer;
    
    private static final Color SKY_TOP = new Color(135, 206, 250);
    private static final Color SKY_BOTTOM = new Color(176, 224, 230);
    private static final Color GROUND_COLOR = new Color(101, 67, 33);
    private static final Color GRASS_COLOR = new Color(34, 139, 34);
    
    private int cloudOffset = 0;
    
    public EnhancedGamePanel(EnhancedGameEngine engine) {
        this.gameEngine = engine;
        setPreferredSize(new Dimension(1280, 720));
        setBackground(SKY_TOP);
        setFocusable(true);
        
        // Add keyboard listener
        addKeyListener(gameEngine.getInputController());
        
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
        
        // Draw ground line
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(0, (int)PhysicsEngine.GROUND_LEVEL, getWidth(), (int)PhysicsEngine.GROUND_LEVEL);
        
        // Draw players using enhanced renderer
        StickFigureRenderer.drawStickFigure(g2d, gameEngine.getHumanPlayer(), true);
        StickFigureRenderer.drawStickFigure(g2d, gameEngine.getAIPlayer(), 
            gameEngine.getAIPlayer() instanceof AIControlledPlayer ? 
            ((AIControlledPlayer)gameEngine.getAIPlayer()).isFacingRight() : false);
        
        // Draw projectiles
        for (Projectile proj : gameEngine.getProjectiles()) {
            proj.render(g2d);
        }
        
        // Draw blood particles
        for (BloodParticle blood : gameEngine.getBloodParticles()) {
            blood.render(g2d);
        }
        
        // Draw particles
        for (Particle particle : gameEngine.getParticles()) {
            particle.render(g2d);
        }
        
        // Draw UI overlays
        drawHealthBars(g2d);
        drawPlayerInfo(g2d);
        drawControls(g2d);
        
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
        g2d.fillRect(0, (int)PhysicsEngine.GROUND_LEVEL, getWidth(), 220);
        
        // Ground detail
        g2d.setColor(GROUND_COLOR);
        g2d.fillRect(0, (int)PhysicsEngine.GROUND_LEVEL + 100, getWidth(), 120);
        
        // Grass tufts
        g2d.setColor(new Color(50, 150, 50));
        for (int i = 0; i < getWidth(); i += 40) {
            int offset = (i / 10) % 5;
            g2d.fillOval(i + offset, (int)PhysicsEngine.GROUND_LEVEL - 5, 15, 10);
        }
    }
    
    private void drawCloud(Graphics2D g2d, int x, int y) {
        if (x < -100) x += getWidth() + 200;
        
        g2d.fillOval(x, y, 60, 40);
        g2d.fillOval(x + 30, y - 10, 70, 50);
        g2d.fillOval(x + 60, y, 60, 40);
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
    }
    
    private void drawControls(Graphics2D g2d) {
        // Draw control hints with new key mappings
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2d.setColor(new Color(0, 255, 170, 230));
        
        int startY = getHeight() - 140;
        g2d.drawString("CONTROLS:", 20, startY);
        
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2d.setColor(new Color(255, 255, 255, 220));
        g2d.drawString("W: Jump", 20, startY + 25);
        g2d.drawString("A: Move Backward", 20, startY + 45);
        g2d.drawString("D: Move Forward", 20, startY + 65);
        g2d.drawString("F: Run (faster)", 20, startY + 85);
        g2d.drawString("Z: Crouch (slower)", 20, startY + 105);
        g2d.drawString("SPACE: Shoot", 20, startY + 125);
        
        // Weapon info
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2d.setColor(new Color(255, 200, 0, 220));
        g2d.drawString("G: Switch Weapon (Knife ↔ Gun)", 200, startY + 125);
        
        // Current weapon display
        String weaponName = gameEngine.getHumanPlayer().getCurrentWeapon() != null ? 
            gameEngine.getHumanPlayer().getCurrentWeapon().getName() : "None";
        g2d.setColor(new Color(0, 255, 170));
        g2d.drawString("Current: " + weaponName, 200, startY + 105);
    }
    
    public void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }
}

