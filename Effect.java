import entities.GameObject; // Import parent class
import java.awt.Graphics2D; // For drawing

/**
 * Effect - Parent class for all visual effects in the game
 * Extends GameObject to inherit position, size, and drawing capabilities
 * This is an abstract class that all effects (blood, bullets, hits, etc.) extend from
 */
public abstract class Effect extends GameObject {
    // Effect lifetime
    protected int life; // How many frames the effect will last (decrements each frame)
    protected int maxLife; // Maximum lifetime of the effect
    
    /**
     * Constructor - creates an effect at a specific position
     * @param x X coordinate
     * @param y Y coordinate
     * @param width Width of the effect
     * @param height Height of the effect
     * @param maxLife Maximum lifetime in frames
     */
    public Effect(int x, int y, int width, int height, int maxLife) {
        super(x, y, width, height); // Call parent GameObject constructor
        this.maxLife = maxLife; // Store maximum lifetime
        this.life = maxLife; // Start with full lifetime
    }
    
    /**
     * Update the effect (called every frame)
     * This method must be overridden by child classes
     */
    @Override
    public abstract void update();
    
    /**
     * Draw the effect on the screen
     * This method must be overridden by child classes
     * @param g2d Graphics2D object for drawing
     */
    @Override
    public abstract void draw(Graphics2D g2d);
    
    /**
     * Check if the effect is still alive (has life remaining)
     * @return true if life > 0, false otherwise
     */
    public boolean isAlive() {
        return life > 0; // Alive if life is greater than 0
    }
    
    /**
     * Get the remaining lifetime as a percentage (0.0 to 1.0)
     * @return Life percentage (1.0 = just created, 0.0 = about to die)
     */
    public double getLifePercent() {
        if (maxLife <= 0) return 0.0; // Avoid division by zero
        return (double)life / maxLife; // Return life as percentage
    }
    
    // Getter methods
    public int getLife() { return life; } // Get current life
    public int getMaxLife() { return maxLife; } // Get max life
}

