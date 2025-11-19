import entities.Player; // Import Player class to work with players

/**
 * HealingFeature - Handles the healing system for players
 * Manages healing process: 3 seconds duration, 15% health recovery, max 2 uses per match
 */
public class HealingFeature {
    // Healing constants
    private static final int HEALING_DURATION_FRAMES = 180; // 3 seconds at 60 FPS (60 * 3 = 180)
    private static final double HEAL_PERCENTAGE = 0.15; // 15% of max health
    private static final int MAX_HEALS_PER_MATCH = 2; // Maximum number of heals allowed
    
    // Track healing state for a player
    private int healCount = 0; // How many times player has healed (starts at 0)
    private boolean isHealing = false; // True if player is currently healing
    private int healingTimer = 0; // Timer for healing process (0 to 180)
    
    /**
     * Start the healing process for a player
     * @param playerHealth Current health of the player
     * @param playerMaxHealth Maximum health of the player
     * @return true if healing started successfully, false if cannot heal
     */
    public boolean startHealing(int playerHealth, int playerMaxHealth) {
        // Check if player can still heal (max 2 times per match)
        if (healCount >= MAX_HEALS_PER_MATCH) {
            return false; // Cannot heal - already used all heals
        }
        
        // Check if player is already healing
        if (isHealing) {
            return false; // Cannot start new healing while already healing
        }
        
        // Check if player's health is not already at maximum
        if (playerHealth >= playerMaxHealth) {
            return false; // Cannot heal - health already at maximum
        }
        
        // Start healing process
        isHealing = true; // Set healing flag to true
        healingTimer = 0; // Reset timer to 0
        return true; // Healing started successfully
    }
    
    /**
     * Update the healing process (call this every frame)
     * @return Amount of health to heal (0 if not complete, or heal amount if complete)
     */
    public int updateHealing() {
        // Check if player is currently healing
        if (!isHealing) {
            return 0; // Not healing, return 0 (no heal)
        }
        
        healingTimer++; // Increment healing timer by 1
        
        // Check if healing is complete (3 seconds = 180 frames)
        if (healingTimer >= HEALING_DURATION_FRAMES) {
            // Healing complete - calculate heal amount
            // Note: Actual health update is done in the calling class
            healCount++; // Increment heal count (one more heal used)
            
            // Stop healing
            isHealing = false; // Set healing flag to false
            healingTimer = 0; // Reset timer
            
            // Return the amount of health to heal (15% of max health)
            // The calling class will apply this to the player
            return (int)(100 * HEAL_PERCENTAGE); // Return 15 (15% of 100 max health)
        }
        
        return 0; // Still healing, return 0 (no heal yet)
    }
    
    /**
     * Calculate the amount of health that will be healed
     * @param maxHealth Maximum health of the player
     * @return Amount of health to heal (15% of max health)
     */
    public int calculateHealAmount(int maxHealth) {
        return (int)(maxHealth * HEAL_PERCENTAGE); // Return 15% of max health
    }
    
    /**
     * Check if player is currently healing
     * @return true if healing in progress, false otherwise
     */
    public boolean isHealing() {
        return isHealing; // Return healing state
    }
    
    /**
     * Get the healing progress (0.0 to 1.0)
     * @return Progress as a decimal (0.0 = just started, 1.0 = complete)
     */
    public double getHealingProgress() {
        // Calculate progress: current timer / total duration
        return (double)healingTimer / HEALING_DURATION_FRAMES;
    }
    
    /**
     * Get remaining seconds in healing process
     * @return Number of seconds remaining (rounded up)
     */
    public int getRemainingSeconds() {
        int remainingFrames = HEALING_DURATION_FRAMES - healingTimer; // Frames left
        double remainingSeconds = remainingFrames / 60.0; // Convert to seconds (60 FPS)
        return (int)Math.ceil(remainingSeconds); // Round up to whole seconds
    }
    
    /**
     * Get how many heals the player has remaining
     * @return Number of heals remaining (0 to MAX_HEALS_PER_MATCH)
     */
    public int getRemainingHeals() {
        return MAX_HEALS_PER_MATCH - healCount; // Total heals minus used heals
    }
    
    /**
     * Get total number of heals used
     * @return Number of heals used (0 to MAX_HEALS_PER_MATCH)
     */
    public int getHealCount() {
        return healCount; // Return heal count
    }
    
    /**
     * Reset healing system (call when starting a new match)
     */
    public void reset() {
        healCount = 0; // Reset heal count to 0
        isHealing = false; // Stop any ongoing healing
        healingTimer = 0; // Reset timer
    }
    
    /**
     * Cancel ongoing healing (if player moves or takes damage)
     */
    public void cancelHealing() {
        isHealing = false; // Stop healing
        healingTimer = 0; // Reset timer (heal count not incremented, so player can try again)
    }
}

