package effects;

import java.awt.Graphics2D; // For drawing
import java.awt.Color; // For colors

/**
 * BloodEffect - Represents a blood splatter particle effect
 * This class handles blood particles that appear when characters take damage
 * Blood particles fall down due to gravity and fade out over time
 */
public class BloodEffect {
    // Position of the blood particle
    private double x; // X coordinate
    private double y; // Y coordinate
    
    // Movement
    private double velocityX; // Horizontal velocity (speed in X direction)
    private double velocityY; // Vertical velocity (speed in Y direction)
    
    // Lifetime
    private int life; // How many frames the blood particle will last
    private static final int MAX_LIFE = 30; // Maximum lifetime in frames
    
    // Visual properties
    private int size; // Size of the blood particle
    private Color bloodColor; // Color of the blood (red)
    
    /**
     * Constructor - creates a blood effect at a specific position
     * @param startX Starting X coordinate
     * @param startY Starting Y coordinate
     */
    public BloodEffect(int startX, int startY) {
        this.x = startX; // Set starting X position
        this.y = startY; // Set starting Y position
        
        // Set random velocity for blood splatter (spreads in all directions)
        this.velocityX = (Math.random() - 0.5) * 4; // Random horizontal velocity (-2 to +2)
        this.velocityY = (Math.random() - 0.5) * 4 - 2; // Random vertical velocity (slightly upward)
        this.life = MAX_LIFE; // Start with full lifetime
        this.size = 6; // Blood particle size
        this.bloodColor = new Color(200, 0, 0); // Dark red color for blood
    }
    
    /**
     * Update the blood effect (called every frame)
     * Moves the blood particle and applies gravity
     */
    public void update() {
        // Move the blood particle
        x += velocityX; // Move horizontally
        y += velocityY; // Move vertically
        
        // Apply gravity (blood falls down)
        velocityY += 0.3; // Increase downward velocity (gravity effect)
        
        // Decrease life (effect fades out over time)
        life--; // Reduce life by 1 each frame
    }
    
    /**
     * Check if the blood effect is still alive
     * @return true if life > 0, false otherwise
     */
    public boolean isAlive() {
        return life > 0; // Alive if life is greater than 0
    }
    
    /**
     * Get the current life value
     * @return Current life (0 to MAX_LIFE)
     */
    public int getLife() {
        return life; // Return current life
    }
    
    /**
     * Draw the blood effect on the screen
     * @param g2d Graphics2D object for drawing
     */
    public void draw(Graphics2D g2d) {
        // Calculate opacity based on remaining life (fades out as life decreases)
        int alpha = (int)(life * 8.5); // Convert life to alpha value (0-255)
        if (alpha > 255) alpha = 255; // Don't exceed maximum alpha
        
        // Set blood color with opacity (fades out over time)
        g2d.setColor(new Color(bloodColor.getRed(), bloodColor.getGreen(), bloodColor.getBlue(), alpha));
        
        // Draw blood as a filled circle (oval)
        g2d.fillOval((int)x, (int)y, size, size);
    }
}
