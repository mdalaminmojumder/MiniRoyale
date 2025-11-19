import background.BackgroundElement; // Import parent class
import java.awt.Graphics2D; // For drawing
import java.awt.Color; // For colors

/**
 * Cloud - Represents a cloud in the sky background
 * Extends BackgroundElement to inherit position, movement, and drawing capabilities
 * Clouds drift slowly across the sky
 */
public class Cloud extends BackgroundElement {
    // Cloud visual properties
    private int cloudWidth; // Actual width of the cloud (can vary)
    private int cloudHeight; // Actual height of the cloud (can vary)
    
    /**
     * Constructor - creates a cloud at a specific position
     * @param x Starting X coordinate
     * @param y Starting Y coordinate
     * @param speed Movement speed (how fast cloud drifts)
     */
    public Cloud(double x, double y, double speed) {
        // Call parent constructor with random size
        super((int)x, (int)y, 100, 50, speed);
        
        // Set random cloud size (makes clouds look more natural)
        this.cloudWidth = 80 + (int)(Math.random() * 40); // Random width between 80-120
        this.cloudHeight = 30 + (int)(Math.random() * 20); // Random height between 30-50
    }
    
    /**
     * Update the cloud (called every frame)
     * Moves the cloud slowly across the screen
     */
    @Override
    public void update() {
        // Move cloud horizontally (drifts slowly to the right)
        x += (int)(speed * 0.3); // Move at 30% of speed (slow drift)
        
        // If cloud goes off screen, wrap around to the left (optional)
        // This would create infinite scrolling clouds
    }
    
    /**
     * Draw the cloud on the screen
     * Draws a fluffy cloud using multiple overlapping circles
     * @param g2d Graphics2D object for drawing
     */
    @Override
    public void draw(Graphics2D g2d) {
        // Set cloud color (white with transparency)
        g2d.setColor(new Color(255, 255, 255, 180)); // Semi-transparent white
        
        // Draw fluffy cloud using multiple overlapping circles
        // This creates a natural, puffy cloud appearance
        g2d.fillOval((int)x, (int)y, cloudWidth/2, cloudHeight); // Left part of cloud
        g2d.fillOval((int)x + cloudWidth/4, (int)y - cloudHeight/3, cloudWidth/2, cloudHeight); // Top part
        g2d.fillOval((int)x + cloudWidth/2, (int)y, cloudWidth/2, cloudHeight); // Right part
        g2d.fillOval((int)x + cloudWidth/3, (int)y + cloudHeight/4, cloudWidth/3, cloudHeight/2); // Bottom part
    }
}

