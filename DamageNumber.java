package effects;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;

/**
 * DamageNumber - Floating damage text that appears when hits occur
 * Shows damage amount with color coding and smooth animation
 */
public class DamageNumber {
    private double x, y; // Position
    private double velocityX, velocityY; // Movement velocity
    private int damage; // Damage amount to display
    private int life; // Lifetime in frames
    private int maxLife; // Maximum lifetime
    private Color color; // Text color (red for damage, green for heal, etc.)
    private float scale; // Scale factor for size animation
    
    /**
     * Constructor - creates a damage number popup
     * @param x Starting X position
     * @param y Starting Y position
     * @param damage Damage amount to display
     * @param isCritical True if this is a critical hit (larger, different color)
     */
    public DamageNumber(double x, double y, int damage, boolean isCritical) {
        this.x = x;
        this.y = y;
        this.damage = damage;
        this.maxLife = isCritical ? 60 : 45; // Critical hits last longer
        this.life = maxLife;
        this.scale = isCritical ? 1.5f : 1.0f; // Critical hits are bigger
        
        // Random upward velocity with slight horizontal drift
        this.velocityX = (Math.random() - 0.5) * 2.0; // Small horizontal drift
        this.velocityY = -3.0 - (Math.random() * 2.0); // Upward movement
        
        // Color based on damage type
        if (isCritical) {
            this.color = new Color(255, 215, 0); // Gold for critical hits
        } else if (damage > 20) {
            this.color = new Color(255, 100, 100); // Bright red for high damage
        } else {
            this.color = new Color(255, 150, 150); // Light red for normal damage
        }
    }
    
    /**
     * Constructor for healing numbers (green)
     * @param x Starting X position
     * @param y Starting Y position
     * @param healAmount Amount healed
     */
    public DamageNumber(double x, double y, int healAmount) {
        this.x = x;
        this.y = y;
        this.damage = healAmount;
        this.maxLife = 50;
        this.life = maxLife;
        this.scale = 1.2f;
        this.velocityX = (Math.random() - 0.5) * 1.5;
        this.velocityY = -2.5;
        this.color = new Color(100, 255, 100); // Green for healing
    }
    
    /**
     * Update the damage number (called every frame)
     */
    public void update() {
        // Move upward with deceleration
        x += velocityX;
        y += velocityY;
        
        // Apply gravity (slow down upward movement)
        velocityY += 0.15;
        
        // Fade out scale as it disappears
        if (life < maxLife * 0.3) {
            scale = Math.max(0.3f, scale - 0.05f);
        }
        
        // Decrease life
        life--;
    }
    
    /**
     * Check if damage number is still alive
     * @return true if still visible
     */
    public boolean isAlive() {
        return life > 0;
    }
    
    /**
     * Draw the damage number on screen
     * @param g2d Graphics2D for drawing
     */
    public void draw(Graphics2D g2d) {
        // Calculate opacity based on remaining life
        int alpha = (int)(255 * (life / (float)maxLife));
        if (alpha > 255) alpha = 255;
        if (alpha < 0) alpha = 0;
        
        // Create color with opacity
        Color drawColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        g2d.setColor(drawColor);
        
        // Set font size based on scale
        int fontSize = (int)(20 * scale);
        Font font = new Font("Arial", Font.BOLD, fontSize);
        g2d.setFont(font);
        
        // Get text metrics for centering
        FontMetrics fm = g2d.getFontMetrics();
        String text = damage > 0 ? "+" + damage : "" + damage; // Show + for healing
        int textWidth = fm.stringWidth(text);
        
        // Draw text shadow for better visibility
        g2d.setColor(new Color(0, 0, 0, alpha / 3));
        g2d.drawString(text, (int)x - textWidth/2 + 2, (int)y + 2);
        
        // Draw main text
        g2d.setColor(drawColor);
        g2d.drawString(text, (int)x - textWidth/2, (int)y);
    }
}

