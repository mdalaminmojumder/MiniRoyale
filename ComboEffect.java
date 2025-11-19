package effects;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;

/**
 * ComboEffect - AGGRESSIVE visual effect for combo streaks
 * Shows dramatic combo displays for 3+ hit streaks
 */
public class ComboEffect {
    private int comboCount; // Current combo number
    private int life; // Lifetime
    private int maxLife; // Maximum lifetime
    private float scale; // Scale animation
    private double y; // Y position (centered on screen)
    private double rotation; // Rotation angle for dramatic effect
    private float glowIntensity; // Glow pulsing intensity
    private int shakeOffsetX, shakeOffsetY; // Screen shake offset
    private boolean isNewCombo; // True when combo just increased
    
    /**
     * Constructor - creates an aggressive combo effect
     * @param comboCount The combo number (3, 4, 5, etc.)
     * @param isNewCombo True if this is a newly increased combo
     */
    public ComboEffect(int comboCount, boolean isNewCombo) {
        this.comboCount = comboCount;
        this.isNewCombo = isNewCombo;
        this.maxLife = 40; // Shorter, simpler lifetime
        this.life = maxLife;
        this.scale = 1.0f; // Fixed scale
        this.y = 120; // Top center of screen
        this.rotation = 0;
        this.glowIntensity = 1.0f;
        this.shakeOffsetX = 0;
        this.shakeOffsetY = 0;
    }
    
    /**
     * Update the combo effect with simple minimal animation
     */
    public void update() {
        // Simple fade out - no complex animations
        life--;
    }
    
    /**
     * Update combo count (for updating existing effect)
     */
    public void updateCombo(int newCombo) {
        if (newCombo > comboCount) {
            comboCount = newCombo;
            isNewCombo = true;
            life = maxLife; // Reset life on combo increase
        }
    }
    
    /**
     * Check if combo effect is still alive
     * @return true if alive
     */
    public boolean isAlive() {
        return life > 0;
    }
    
    /**
     * Get combo count
     */
    public int getComboCount() {
        return comboCount;
    }
    
    /**
     * Get screen shake offset for camera
     */
    public int[] getShakeOffset() {
        return new int[]{shakeOffsetX, shakeOffsetY};
    }
    
    /**
     * Draw the simple minimal combo effect on screen
     * @param g2d Graphics2D for drawing
     */
    public void draw(Graphics2D g2d) {
        // Calculate opacity - simple fade out
        int alpha = (int)(255 * (life / (float)maxLife));
        if (alpha > 255) alpha = 255;
        
        // Simple color scheme
        Color comboColor;
        if (comboCount >= 8) {
            comboColor = new Color(200, 100, 200, alpha); // Purple
        } else if (comboCount >= 5) {
            comboColor = new Color(200, 100, 0, alpha); // Orange
        } else {
            comboColor = new Color(220, 180, 0, alpha); // Gold
        }
        
        // Simple text display - no rotation, no shake offset, no particles
        int centerX = 640; // Screen center
        int fontSize = 36; // Fixed smaller size
        Font font = new Font("Arial", Font.BOLD, fontSize);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        
        String text = "COMBO x" + comboCount;
        int textWidth = fm.stringWidth(text);
        int textX = centerX - textWidth / 2;
        int textY = (int)y + fontSize / 3;
        
        // Simple shadow
        g2d.setColor(new Color(0, 0, 0, alpha / 2));
        g2d.drawString(text, textX + 1, textY + 1);
        
        // Main text
        g2d.setColor(comboColor);
        g2d.drawString(text, textX, textY);
    }
}

