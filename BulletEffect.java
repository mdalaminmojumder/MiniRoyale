package effects;

import java.awt.Graphics2D; // For drawing
import java.awt.Color; // For colors

/**
 * BulletEffect - Represents a bullet trail effect when guns fire
 * Shows a bullet moving from shooter to target position
 * The bullet travels in a straight line toward its target
 */
public class BulletEffect {
    // Position
    private double x; // Current X coordinate
    private double y; // Current Y coordinate
    
    // Target position - where the bullet is heading
    private double targetX; // Target X coordinate
    private double targetY; // Target Y coordinate
    
    // Movement
    private double velocityX; // Horizontal velocity
    private double velocityY; // Vertical velocity
    
    // Bullet properties
    private boolean active; // True if bullet is still moving, false if hit target
    private static final double BULLET_SPEED = 20.0; // Speed of bullet (pixels per frame)
    private static final int HIT_DISTANCE = 30; // Distance from target to consider hit
    
    /**
     * Constructor - creates a bullet effect from start to target position
     * @param startX Starting X coordinate (where bullet starts)
     * @param startY Starting Y coordinate (where bullet starts)
     * @param targetX Target X coordinate (where bullet is heading)
     * @param targetY Target Y coordinate (where bullet is heading)
     */
    public BulletEffect(int startX, int startY, int targetX, int targetY) {
        this.x = startX; // Set starting X position
        this.y = startY; // Set starting Y position
        this.targetX = targetX; // Store target X
        this.targetY = targetY; // Store target Y
        this.active = true; // Bullet starts active
        
        // Calculate direction from start to target
        double dx = targetX - startX; // Horizontal distance to target
        double dy = targetY - startY; // Vertical distance to target
        double distance = Math.sqrt(dx * dx + dy * dy); // Total distance to target
        
        // Avoid division by zero (if start and target are the same)
        if (distance < 1) {
            distance = 1; // Set minimum distance to 1
        }
        
        // Calculate velocity (direction * speed)
        // Divide by distance to get unit vector (direction), then multiply by speed
        this.velocityX = (dx / distance) * BULLET_SPEED; // Horizontal velocity
        this.velocityY = (dy / distance) * BULLET_SPEED; // Vertical velocity
    }
    
    /**
     * Update the bullet effect (called every frame)
     * Moves the bullet toward its target
     */
    public void update() {
        // Move the bullet
        x += (int)velocityX; // Move horizontally
        y += (int)velocityY; // Move vertically
        
        // Check if bullet has reached its target
        double dx = targetX - x; // Remaining horizontal distance
        double dy = targetY - y; // Remaining vertical distance
        double distance = Math.sqrt(dx * dx + dy * dy); // Distance to target
        
        // If bullet is close enough to target, mark as inactive (hit)
        if (distance < HIT_DISTANCE) {
            active = false; // Bullet hit target, mark as inactive
        }
    }
    
    /**
     * Check if bullet is still active (hasn't hit target yet)
     * @return true if active, false if hit target
     */
    public boolean isActive() {
        return active; // Return active state
    }
    
    /**
     * Draw the bullet effect on the screen
     * @param g2d Graphics2D object for drawing
     */
    public void draw(Graphics2D g2d) {
        // Draw bullet as a bright yellow circle
        g2d.setColor(new Color(255, 200, 0)); // Bright yellow color
        g2d.fillOval((int)x - 5, (int)y - 5, 10, 10); // Draw circle (centered on x,y)
    }
}

