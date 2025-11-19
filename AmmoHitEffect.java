package effects;

import java.awt.Graphics2D;
import java.awt.Color;

/**
 * AmmoHitEffect - Visual effect showing bullet impact on enemy body
 * Clear, slightly smaller animation showing precise bullet hits
 */
public class AmmoHitEffect {
    private double x, y; // Impact position
    private int life; // Lifetime
    private int maxLife; // Maximum lifetime
    private float scale; // Scale animation
    private Color color; // Impact color
    
    /**
     * Constructor - creates ammo hit effect
     * @param x Impact X position
     * @param y Impact Y position
     */
    public AmmoHitEffect(double x, double y) {
        this.x = x;
        this.y = y;
        this.maxLife = 12; // Short, precise effect
        this.life = maxLife;
        this.scale = 0.3f; // Start small
        this.color = new Color(255, 200, 100); // Brass/gold impact
    }
    
    /**
     * Update the effect
     */
    public void update() {
        // Scale up then fade
        if (life > maxLife * 0.5) {
            scale = Math.min(1.0f, scale + 0.15f);
        } else {
            scale = Math.max(0.2f, scale - 0.1f);
        }
        life--;
    }
    
    /**
     * Check if effect is alive
     */
    public boolean isAlive() {
        return life > 0;
    }
    
    /**
     * Draw the ammo hit effect
     */
    public void draw(Graphics2D g2d) {
        int alpha = (int)(255 * (life / (float)maxLife));
        if (alpha > 255) alpha = 255;
        
        int size = (int)(8 * scale); // Small, precise size
        
        // Impact flash (bright center)
        g2d.setColor(new Color(255, 255, 200, alpha));
        g2d.fillOval((int)x - size/2, (int)y - size/2, size, size);
        
        // Impact ring
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha / 2));
        g2d.setStroke(new java.awt.BasicStroke(1.5f));
        g2d.drawOval((int)x - size, (int)y - size, size * 2, size * 2);
        
        // Small sparks
        for (int i = 0; i < 4; i++) {
            double angle = (Math.PI * 2 / 4) * i + (maxLife - life) * 0.3;
            int sparkX = (int)(x + Math.cos(angle) * size * 0.8);
            int sparkY = (int)(y + Math.sin(angle) * size * 0.8);
            g2d.setColor(new Color(255, 200, 100, alpha / 2));
            g2d.fillOval(sparkX - 1, sparkY - 1, 2, 2);
        }
    }
}

