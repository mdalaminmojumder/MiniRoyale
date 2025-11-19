import entities.GameObject; // Import parent class
import java.awt.Graphics2D; // For drawing

/**
 * BackgroundElement - Parent class for all background decorative elements
 * Extends GameObject to inherit position and drawing capabilities
 * This is an abstract class that all background elements (clouds, birds, trees, etc.) extend from
 */
public abstract class BackgroundElement extends GameObject {
    // Movement
    protected double speed; // Movement speed of the element
    
    /**
     * Constructor - creates a background element at a specific position
     * @param x X coordinate
     * @param y Y coordinate
     * @param width Width of the element
     * @param height Height of the element
     * @param speed Movement speed
     */
    public BackgroundElement(int x, int y, int width, int height, double speed) {
        super(x, y, width, height); // Call parent GameObject constructor
        this.speed = speed; // Store movement speed
    }
    
    /**
     * Update the background element (called every frame)
     * This method must be overridden by child classes
     */
    @Override
    public abstract void update();
    
    /**
     * Draw the background element on the screen
     * This method must be overridden by child classes
     * @param g2d Graphics2D object for drawing
     */
    @Override
    public abstract void draw(Graphics2D g2d);
    
    /**
     * Get the movement speed
     * @return Speed of the element
     */
    public double getSpeed() {
        return speed; // Return speed
    }
    
    /**
     * Set the movement speed
     * @param speed New speed value
     */
    public void setSpeed(double speed) {
        this.speed = speed; // Set new speed
    }
}

