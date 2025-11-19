package entities;

import java.awt.Graphics2D; // For drawing graphics

/**
 * GameObject - Parent class for all game objects
 * This is an abstract class that all game entities extend from
 * Provides common properties and methods that all game objects need
 */
public abstract class GameObject {
    // Position - where the object is on the screen
    protected int x; // X coordinate (horizontal position)
    protected int y; // Y coordinate (vertical position)
    
    // Size - dimensions of the object
    protected int width; // Width of the object
    protected int height; // Height of the object
    
    // Active state - whether the object is currently active in the game
    protected boolean active = true; // True if object is active, false if should be removed
    
    /**
     * Constructor - creates a game object at a specific position
     * @param x X coordinate (horizontal position)
     * @param y Y coordinate (vertical position)
     * @param width Width of the object
     * @param height Height of the object
     */
    public GameObject(int x, int y, int width, int height) {
        this.x = x; // Store X position
        this.y = y; // Store Y position
        this.width = width; // Store width
        this.height = height; // Store height
    }
    
    /**
     * Update the object (called every frame)
     * This method must be overridden by child classes
     */
    public abstract void update();
    
    /**
     * Draw the object on the screen
     * This method must be overridden by child classes
     * @param g2d Graphics2D object for drawing
     */
    public abstract void draw(Graphics2D g2d);
    
    // Getter methods - allow other classes to read the object's properties
    public int getX() { return x; } // Get X position
    public int getY() { return y; } // Get Y position
    public int getWidth() { return width; } // Get width
    public int getHeight() { return height; } // Get height
    public boolean isActive() { return active; } // Check if object is active
    
    // Setter methods - allow other classes to change the object's properties
    public void setX(int x) { this.x = x; } // Set X position
    public void setY(int y) { this.y = y; } // Set Y position
    public void setWidth(int width) { this.width = width; } // Set width
    public void setHeight(int height) { this.height = height; } // Set height
    public void setActive(boolean active) { this.active = active; } // Set active state
}

