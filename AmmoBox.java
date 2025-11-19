package entities;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.BasicStroke;

/**
 * AmmoBox - Collectible ammo box that gives player ammo when touched
 * Spawns at strategic locations and provides visual feedback when collected
 */
public class AmmoBox extends GameObject {
    private boolean collected; // True if box has been collected
    private int animFrame; // Animation frame for pulsing effect
    private int ammoAmount; // Amount of ammo this box provides
    
    /**
     * Constructor - creates an ammo box at a specific position
     * @param x X coordinate
     * @param y Y coordinate (ground level)
     * @param ammoAmount Amount of ammo to provide (default 15)
     */
    public AmmoBox(int x, int y, int ammoAmount) {
        super(x, y, 40, 30); // 40x30 pixel box
        this.collected = false;
        this.animFrame = 0;
        this.ammoAmount = ammoAmount;
    }
    
    /**
     * Default constructor - creates ammo box with default ammo (15)
     */
    public AmmoBox(int x, int y) {
        this(x, y, 15);
    }
    
    /**
     * Update the ammo box animation
     */
    @Override
    public void update() {
        if (!collected) {
            animFrame++;
        }
    }
    
    /**
     * Check if player collides with this ammo box
     * @param playerX Player X position
     * @param playerY Player Y position
     * @param playerWidth Player width
     * @param playerHeight Player height
     * @return true if collision detected
     */
    public boolean checkCollision(int playerX, int playerY, int playerWidth, int playerHeight) {
        if (collected) return false;
        
        // Simple AABB collision detection
        return playerX < x + width &&
               playerX + playerWidth > x &&
               playerY < y + height &&
               playerY + playerHeight > y;
    }
    
    /**
     * Collect this ammo box
     * @return Amount of ammo provided
     */
    public int collect() {
        if (collected) return 0;
        collected = true;
        return ammoAmount;
    }
    
    /**
     * Check if box has been collected
     * @return true if collected
     */
    public boolean isCollected() {
        return collected;
    }
    
    /**
     * Draw the ammo box on screen
     * @param g2d Graphics2D for drawing
     */
    @Override
    public void draw(Graphics2D g2d) {
        if (collected) return; // Don't draw if collected
        
        // Pulsing glow effect
        double pulse = 1.0 + Math.sin(animFrame * 0.1) * 0.15; // 15% size variation
        int glowSize = (int)(width * pulse);
        int glowOffset = (glowSize - width) / 2;
        
        // Outer glow
        g2d.setColor(new Color(255, 200, 0, 80));
        g2d.fillRoundRect(x - glowOffset, y - glowOffset, glowSize, glowSize + 5, 8, 8);
        
        // Main box - ammo crate style
        // Base
        g2d.setColor(new Color(139, 69, 19)); // Brown wood color
        g2d.fillRoundRect(x, y, width, height, 5, 5);
        
        // Metal bands
        g2d.setColor(new Color(100, 100, 100)); // Dark gray metal
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 5, 5);
        g2d.drawLine(x, y + height/2, x + width, y + height/2);
        
        // Ammo icon (bullet symbol)
        g2d.setColor(new Color(255, 215, 0)); // Gold
        g2d.fillOval(x + width/2 - 4, y + height/2 - 6, 8, 12);
        
        // Highlight
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.fillRoundRect(x + 2, y + 2, width - 4, height/2 - 2, 3, 3);
    }
}

