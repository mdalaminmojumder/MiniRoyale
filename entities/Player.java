import entities.GameObject; // Import parent class
import java.awt.Graphics2D; // For drawing

/**
 * Player - Parent class for all player characters (Human and AI)
 * Extends GameObject to inherit position, size, and drawing capabilities
 * This is an abstract class that defines common player properties and methods
 */
public abstract class Player extends GameObject {
    // Player identity
    protected String name; // Player's name
    protected boolean isHuman; // True if human player, false if AI player
    
    // Health system
    protected int health; // Current health (0 to maxHealth)
    protected int maxHealth; // Maximum health (usually 100)
    
    // Weapon system
    protected String currentWeapon; // Current weapon ("Knife" or "Gun")
    protected int bullets; // Current number of bullets
    protected int maxBullets; // Maximum number of bullets (usually 30)
    
    // Movement
    protected double velocityX; // Horizontal velocity (speed in X direction)
    protected double velocityY; // Vertical velocity (speed in Y direction)
    protected boolean onGround; // True if player is on the ground
    
    // Movement states
    protected boolean movingLeft; // True if moving left
    protected boolean movingRight; // True if moving right
    protected boolean running; // True if running (faster movement)
    protected boolean prone; // True if prone (lying down)
    
    // Game constants
    protected static final double GRAVITY = 0.8; // Gravity strength (pulls player down)
    public static final int GROUND_Y = 500; // Y position of the ground
    protected static final double WALK_SPEED = 2.5; // Normal walking speed
    protected static final double RUN_SPEED = 4.5; // Running speed (faster)
    protected static final double JUMP_POWER = -16.0; // Jump strength (negative = up)
    
    // Position (inherited from game object concept)
    protected int x; // X coordinate
    protected int y; // Y coordinate
    
    /**
     * Constructor - creates a player at a specific position
     * @param name Player's name
     * @param x X coordinate
     * @param y Y coordinate
     * @param isHuman True if human player, false if AI
     */
    public Player(String name, int x, int y, boolean isHuman) {
        this.x = x; // Store X position
        this.y = y; // Store Y position
        this.name = name; // Store player's name
        this.isHuman = isHuman; // Store whether human or AI
        this.health = 100; // Start with 100 health
        this.maxHealth = 100; // Maximum health is 100
        this.currentWeapon = "Knife"; // Start with knife
        this.bullets = 30; // Start with 30 bullets
        this.maxBullets = 30; // Maximum bullets is 30
        this.velocityX = 0; // Start with no horizontal velocity
        this.velocityY = 0; // Start with no vertical velocity
        this.onGround = true; // Player starts on ground
        this.movingLeft = false; // Not moving initially
        this.movingRight = false; // Not moving initially
        this.running = false; // Not running initially
        this.prone = false; // Not prone initially
    }
    
    /**
     * Make the player take damage
     * @param damage Amount of damage to take
     */
    public void takeDamage(int damage) {
        health -= damage; // Reduce health by damage amount
        if (health < 0) {
            health = 0; // Don't allow negative health
        }
    }
    
    /**
     * Heal the player
     * @param amount Amount of health to restore
     */
    public void heal(int amount) {
        health += amount; // Increase health by amount
        if (health > maxHealth) {
            health = maxHealth; // Don't exceed max health
        }
    }
    
    /**
     * Check if player is alive
     * @return true if health > 0, false if dead
     */
    public boolean isAlive() {
        return health > 0; // Alive if health is greater than 0
    }
    
    /**
     * Check if player is dead
     * @return true if health <= 0, false if alive
     */
    public boolean isDead() {
        return health <= 0; // Dead if health is 0 or less
    }
    
    /**
     * Switch weapon between Knife and Gun
     * This method can be overridden by child classes for custom behavior
     */
    public void switchWeapon() {
        // Toggle between Knife and Gun
        if (currentWeapon.equals("Knife")) {
            currentWeapon = "Gun"; // Switch to gun
        } else {
            currentWeapon = "Knife"; // Switch to knife
        }
    }
    
    // Getter methods - allow other classes to read player properties
    public String getName() { return name; } // Get player's name
    public boolean isHuman() { return isHuman; } // Check if human player
    public int getHealth() { return health; } // Get current health
    public int getMaxHealth() { return maxHealth; } // Get max health
    public String getCurrentWeapon() { return currentWeapon; } // Get current weapon
    public int getBullets() { return bullets; } // Get current bullets
    public int getMaxBullets() { return maxBullets; } // Get max bullets
    public boolean isOnGround() { return onGround; } // Check if on ground
    public boolean isMovingLeft() { return movingLeft; } // Check if moving left
    public boolean isMovingRight() { return movingRight; } // Check if moving right
    public boolean isRunning() { return running; } // Check if running
    
    // Setter methods - allow other classes to change player properties
    public void setHealth(int health) { this.health = health; } // Set health
    public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; } // Set max health
    public void setCurrentWeapon(String weapon) { this.currentWeapon = weapon; } // Set weapon
    public void setBullets(int bullets) { this.bullets = bullets; } // Set bullets
    public void setOnGround(boolean onGround) { this.onGround = onGround; } // Set on ground state
    public void setMovingLeft(boolean movingLeft) { this.movingLeft = movingLeft; } // Set moving left
    public void setMovingRight(boolean movingRight) { this.movingRight = movingRight; } // Set moving right
    public void setRunning(boolean running) { this.running = running; } // Set running state
    public int getX() { return x; } // Get X position
    public int getY() { return y; } // Get Y position
    public void setX(int x) { this.x = x; } // Set X position
    public void setY(int y) { this.y = y; } // Set Y position
}

