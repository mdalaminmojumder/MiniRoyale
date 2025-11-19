package physics;

/**
 * Enhanced Player class with physics-based movement
 * Characters are grounded and obey gravity
 */
public abstract class PlayerPhysics extends Player {
    protected double velocityX;
    protected double velocityY;
    protected boolean onGround;
    protected boolean isJumping;
    protected double recoilForce;
    protected int recoilFrames;
    
    public PlayerPhysics(String name, int x, int y) {
        super(name, x, y);
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = false;
        this.isJumping = false;
        this.recoilForce = 0;
        this.recoilFrames = 0;
    }
    
    public void updatePhysics() {
        // Apply gravity
        if (!onGround) {
            velocityY = PhysicsEngine.applyGravity(velocityY);
        }
        
        // Update position
        x += (int)velocityX;
        y += (int)velocityY;
        
        // Check ground collision
        onGround = PhysicsEngine.isOnGround(y, velocityY);
        
        if (onGround) {
            y = (int)PhysicsEngine.GROUND_LEVEL;
            velocityY = 0;
            isJumping = false;
        }
        
        // Apply friction/air resistance
        velocityX = PhysicsEngine.applyFriction(velocityX, onGround);
        
        // Apply recoil
        if (recoilFrames > 0) {
            x -= (int)(recoilForce / 2);
            recoilFrames--;
        }
        
        // Keep player in bounds
        if (x < 50) x = 50;
        if (x > 1200) x = 1200;
    }
    
    public void jump() {
        if (onGround && !isJumping) {
            velocityY = PhysicsEngine.JUMP_FORCE;
            isJumping = true;
            onGround = false;
        }
    }
    
    public void moveLeft() {
        velocityX = -5;
    }
    
    public void moveRight() {
        velocityX = 5;
    }
    
    public void applyRecoil(String weaponType) {
        recoilForce = PhysicsEngine.calculateRecoil(weaponType);
        recoilFrames = 10;
    }
    
    public boolean isOnGround() {
        return onGround;
    }
    
    public double getVelocityX() {
        return velocityX;
    }
    
    public double getVelocityY() {
        return velocityY;
    }
}

