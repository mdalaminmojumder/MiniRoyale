package effects;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.BasicStroke;

/**
 * HitMarker - Visual indicator that appears when a hit connects
 * Shows a crosshair-style marker at the hit location
 */
public class HitMarker {
    private double x, y; // Position
    private int life; // Lifetime
    private int maxLife; // Maximum lifetime
    private float scale; // Scale factor
    private boolean isCritical; // True if critical hit
    
    /**
     * Constructor - creates a hit marker
     * @param x X position of hit
     * @param y Y position of hit
     * @param isCritical True if this is a critical hit
     */
    public HitMarker(double x, double y, boolean isCritical) {
        this.x = x;
        this.y = y;
        this.isCritical = isCritical;
        this.maxLife = isCritical ? 20 : 15; // Critical hits last longer
        this.life = maxLife;
        this.scale = 0.5f; // Start small
    }
    
    /**
     * Update the hit marker (called every frame)
     */
    public void update() {
        // Animate scale (grow then shrink)
        if (life > maxLife * 0.5) {
            // Growing phase
            scale = Math.min(1.5f, scale + 0.15f);
        } else {
            // Shrinking phase
            scale = Math.max(0.3f, scale - 0.1f);
        }
        
        life--;
    }
    
    /**
     * Check if marker is still alive
     * @return true if alive
     */
    public boolean isAlive() {
        return life > 0;
    }
    
    /**
     * Draw the hit marker on screen
     * @param g2d Graphics2D for drawing
     */
    public void draw(Graphics2D g2d) {
        // Calculate opacity
        int alpha = (int)(255 * (life / (float)maxLife));
        if (alpha > 255) alpha = 255;
        
        // Color based on hit type
        Color markerColor = isCritical ? 
            new Color(255, 215, 0, alpha) : // Gold for critical
            new Color(255, 100, 100, alpha); // Red for normal
        
        g2d.setColor(markerColor);
        g2d.setStroke(new BasicStroke(2.0f * scale));
        
        int size = (int)(20 * scale);
        
        // Draw X shape (crosshair)
        g2d.drawLine((int)x - size, (int)y - size, (int)x + size, (int)y + size);
        g2d.drawLine((int)x - size, (int)y + size, (int)x + size, (int)y - size);
        
        // Draw outer circle for critical hits
        if (isCritical) {
            g2d.setColor(new Color(255, 215, 0, alpha / 2));
            g2d.drawOval((int)x - size - 5, (int)y - size - 5, (size + 5) * 2, (size + 5) * 2);
        }
    }
}

