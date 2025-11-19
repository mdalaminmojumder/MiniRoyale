package effects;

import java.awt.Graphics2D;
import java.awt.Color;

/**
 * SparkEffect - Bright sparks that appear on impacts and weapon hits
 * Creates a burst of small bright particles for visual impact
 */
public class SparkEffect {
    private double x, y; // Position
    private double velocityX, velocityY; // Velocity
    private int life; // Lifetime
    private int maxLife; // Maximum lifetime
    private Color color; // Spark color
    private int size; // Spark size
    
    /**
     * Constructor - creates a spark particle
     * @param x Starting X position
     * @param y Starting Y position
     * @param angle Direction angle in radians
     * @param speed Speed of the spark
     * @param color Color of the spark
     */
    public SparkEffect(double x, double y, double angle, double speed, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.maxLife = 15 + (int)(Math.random() * 10); // Random lifetime
        this.life = maxLife;
        this.size = 3 + (int)(Math.random() * 3); // Random size
        
        // Calculate velocity from angle and speed
        this.velocityX = Math.cos(angle) * speed;
        this.velocityY = Math.sin(angle) * speed;
    }
    
    /**
     * Update the spark (called every frame)
     */
    public void update() {
        // Move spark
        x += velocityX;
        y += velocityY;
        
        // Apply gravity and air resistance
        velocityY += 0.2; // Gravity
        velocityX *= 0.98; // Air resistance
        velocityY *= 0.98;
        
        // Decrease life
        life--;
    }
    
    /**
     * Check if spark is still alive
     * @return true if alive
     */
    public boolean isAlive() {
        return life > 0;
    }
    
    /**
     * Draw the spark on screen
     * @param g2d Graphics2D for drawing
     */
    public void draw(Graphics2D g2d) {
        // Calculate opacity
        int alpha = (int)(255 * (life / (float)maxLife));
        if (alpha > 255) alpha = 255;
        
        // Draw spark as bright circle
        Color drawColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        g2d.setColor(drawColor);
        g2d.fillOval((int)x - size/2, (int)y - size/2, size, size);
        
        // Draw bright core
        g2d.setColor(new Color(255, 255, 255, alpha / 2));
        g2d.fillOval((int)x - size/4, (int)y - size/4, size/2, size/2);
    }
}

