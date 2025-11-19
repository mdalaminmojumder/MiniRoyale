package effects;

import java.awt.Graphics2D;
import java.awt.Color;

/**
 * AmmoReleaseEffect - Visual effect showing bullets being released from gun
 * Small, precise animation showing ammo leaving the weapon
 */
public class AmmoReleaseEffect {
    private double x, y; // Position (gun muzzle)
    private double velocityX, velocityY; // Velocity
    private int life; // Lifetime
    private int maxLife; // Maximum lifetime
    private int size; // Particle size
    private Color color; // Bullet color
    
    /**
     * Constructor - creates ammo release effect
     * @param x Starting X position (gun muzzle)
     * @param y Starting Y position (gun muzzle)
     * @param angle Direction angle in radians
     * @param speed Speed of bullet
     */
    public AmmoReleaseEffect(double x, double y, double angle, double speed) {
        this.x = x;
        this.y = y;
        this.maxLife = 8; // Short lifetime for quick effect
        this.life = maxLife;
        this.size = 4; // Small, precise size
        
        // Calculate velocity
        this.velocityX = Math.cos(angle) * speed;
        this.velocityY = Math.sin(angle) * speed;
        
        // Bullet color (brass/gold)
        this.color = new Color(255, 200, 100);
    }
    
    /**
     * Update the effect
     */
    public void update() {
        x += velocityX;
        y += velocityY;
        life--;
    }
    
    /**
     * Check if effect is alive
     */
    public boolean isAlive() {
        return life > 0;
    }
    
    /**
     * Draw the ammo release effect
     */
    public void draw(Graphics2D g2d) {
        int alpha = (int)(255 * (life / (float)maxLife));
        if (alpha > 255) alpha = 255;
        
        // Draw bullet casing
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2d.fillOval((int)x - size/2, (int)y - size/2, size, size);
        
        // Bright core
        g2d.setColor(new Color(255, 255, 200, alpha));
        g2d.fillOval((int)x - size/4, (int)y - size/4, size/2, size/2);
    }
}

