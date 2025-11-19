package effects;

import java.awt.Graphics2D;

/**
 * ScreenShake - Handles camera shake effects for impacts and explosions
 * Creates a realistic screen shake when hits occur or explosions happen
 */
public class ScreenShake {
    private float intensity; // Current shake intensity (0.0 to 1.0)
    private float duration; // How long the shake lasts (in frames)
    private float currentDuration; // Current time remaining
    private float frequency; // How fast the shake oscillates
    
    // Shake offset (applied to camera)
    private float offsetX;
    private float offsetY;
    
    /**
     * Constructor - creates a screen shake effect
     * @param intensity How strong the shake is (0.0 to 1.0)
     * @param duration How long it lasts (in frames)
     */
    public ScreenShake(float intensity, float duration) {
        this.intensity = intensity;
        this.duration = duration;
        this.currentDuration = duration;
        this.frequency = 15.0f + (intensity * 10.0f); // More subtle, realistic frequency
    }
    
    /**
     * Update the screen shake (called every frame)
     * Calculates the current shake offset based on time and intensity
     */
    public void update() {
        if (currentDuration > 0) {
            // Calculate progress (1.0 = just started, 0.0 = ending)
            float progress = currentDuration / duration;
            
            // Decay intensity over time (starts strong, fades out)
            float currentIntensity = intensity * progress;
            
            // Calculate shake offset using sine waves for smooth oscillation
            float shakeAmount = currentIntensity * 5.0f; // Max 5 pixels - more realistic and minimal
            offsetX = (float)(Math.sin(currentDuration * frequency / 15.0) * shakeAmount);
            offsetY = (float)(Math.cos(currentDuration * frequency / 12.0) * shakeAmount);
            
            // Decrease duration
            currentDuration--;
        } else {
            // Shake finished
            offsetX = 0;
            offsetY = 0;
        }
    }
    
    /**
     * Apply the shake transform to graphics context
     * @param g2d Graphics2D to apply transform to
     */
    public void applyTransform(Graphics2D g2d) {
        if (isActive()) {
            g2d.translate(offsetX, offsetY);
        }
    }
    
    /**
     * Check if shake is still active
     * @return true if shake is still happening
     */
    public boolean isActive() {
        return currentDuration > 0;
    }
    
    /**
     * Add more intensity to existing shake (for multiple impacts)
     * @param additionalIntensity Additional shake intensity to add
     */
    public void addIntensity(float additionalIntensity) {
        intensity = Math.min(1.0f, intensity + additionalIntensity);
        currentDuration = Math.max(currentDuration, duration * 0.5f); // Extend duration
    }
    
    // Getters
    public float getOffsetX() { return offsetX; }
    public float getOffsetY() { return offsetY; }
}

