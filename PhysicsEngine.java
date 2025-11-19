package physics;

/**
 * Physics engine for realistic character movement and gravity
 */
public class PhysicsEngine {
    // Physics constants
    public static final double GRAVITY = 0.8;
    public static final double GROUND_LEVEL = 500;
    public static final double JUMP_FORCE = -15;
    public static final double MAX_FALL_SPEED = 20;
    public static final double FRICTION = 0.85;
    public static final double AIR_RESISTANCE = 0.98;
    
    // Collision detection
    public static boolean isOnGround(double y, double velocityY) {
        return y >= GROUND_LEVEL && velocityY >= 0;
    }
    
    public static double applyGravity(double velocityY) {
        velocityY += GRAVITY;
        if (velocityY > MAX_FALL_SPEED) {
            velocityY = MAX_FALL_SPEED;
        }
        return velocityY;
    }
    
    public static double applyFriction(double velocityX, boolean onGround) {
        if (onGround) {
            return velocityX * FRICTION;
        } else {
            return velocityX * AIR_RESISTANCE;
        }
    }
    
    public static double constrainToGround(double y) {
        if (y > GROUND_LEVEL) {
            return GROUND_LEVEL;
        }
        return y;
    }
    
    // Recoil physics for weapons
    public static double calculateRecoil(String weaponType) {
        switch (weaponType) {
            case "RIFLE":
                return 8.0;
            case "PISTOL":
                return 5.0;
            case "SHOTGUN":
                return 12.0;
            case "SNIPER":
                return 15.0;
            default:
                return 3.0;
        }
    }
    
    // Bullet drop physics
    public static double calculateBulletDrop(double distance, String weaponType) {
        double dropFactor = 0.001;
        switch (weaponType) {
            case "SNIPER":
                dropFactor = 0.0005;
                break;
            case "RIFLE":
                dropFactor = 0.0008;
                break;
            case "PISTOL":
                dropFactor = 0.0012;
                break;
        }
        return distance * distance * dropFactor;
    }
}

