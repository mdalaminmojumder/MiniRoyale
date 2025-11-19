package players;

/**
 * Fully controllable player with keyboard input
 * Extends PlayerPhysics for grounded movement
 */
public class ControllablePlayer extends Player {
    private double velocityX;
    private double velocityY;
    private boolean onGround;
    private boolean isJumping;
    private boolean facingRight;
    
    // Movement constants
    private static final double WALK_SPEED = 4.0;
    private static final double RUN_SPEED = 7.0;
    private static final double CROUCH_SPEED = 2.0;
    private static final double JUMP_POWER = -16.0;
    private static final double MAX_SPEED = 10.0;
    
    // Animation
    private int walkFrame;
    private boolean isWalking;
    private boolean isCrouching;
    
    public ControllablePlayer(String name, int x, int y) {
        super(name, x, y);
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = false;
        this.isJumping = false;
        this.facingRight = true;
        this.walkFrame = 0;
        this.isWalking = false;
        this.isCrouching = false;
    }
    
    @Override
    public void makeDecision(Player opponent) {
        // Player is controlled by keyboard, not AI
    }
    
    public void handleInput(InputController input) {
        // Determine movement speed
        double moveSpeed = WALK_SPEED;
        if (input.isRunning()) {
            moveSpeed = RUN_SPEED;
        } else if (input.isCrouching()) {
            moveSpeed = CROUCH_SPEED;
            isCrouching = true;
        } else {
            isCrouching = false;
        }
        
        // Horizontal movement
        if (input.isMovingLeft()) {
            velocityX = -moveSpeed; // A = backward
            facingRight = false;
            isWalking = true;
        } else if (input.isMovingRight()) {
            velocityX = moveSpeed; // D = forward
            facingRight = true;
            isWalking = true;
        } else {
            isWalking = false;
        }
        
        // Jump - W key
        if (input.isJumping() && onGround && !isJumping) {
            velocityY = JUMP_POWER;
            isJumping = true;
            onGround = false;
            currentState = ATTACKING; // Use attacking state for jump animation
        }
        
        // Shooting - Space
        if (input.isShooting()) {
            currentState = ATTACKING;
        }
    }
    
    public void updatePhysics() {
        // ALWAYS apply gravity (unless on ground)
        if (!onGround) {
            velocityY += PhysicsEngine.GRAVITY;
            if (velocityY > PhysicsEngine.MAX_FALL_SPEED) {
                velocityY = PhysicsEngine.MAX_FALL_SPEED;
            }
        }
        
        // Update vertical position FIRST
        y += (int)velocityY;
        
        // Ground collision - CRITICAL FIX
        if (y >= PhysicsEngine.GROUND_LEVEL) {
            y = (int)PhysicsEngine.GROUND_LEVEL; // Snap to ground
            velocityY = 0; // Stop falling
            onGround = true;
            isJumping = false;
        } else {
            onGround = false;
        }
        
        // Update horizontal position
        x += (int)velocityX;
        
        // Apply friction ONLY on ground
        if (onGround) {
            velocityX *= PhysicsEngine.FRICTION;
        } else {
            velocityX *= PhysicsEngine.AIR_RESISTANCE;
        }
        
        // Limit horizontal speed
        if (Math.abs(velocityX) > MAX_SPEED) {
            velocityX = MAX_SPEED * (velocityX > 0 ? 1 : -1);
        }
        
        // Keep in bounds
        if (x < 50) {
            x = 50;
            velocityX = 0;
        }
        if (x > 1200) {
            x = 1200;
            velocityX = 0;
        }
        
        // Update walk animation
        if (isWalking && onGround) {
            walkFrame++;
        } else {
            walkFrame = 0;
        }
        
        // Update base animation
        updateAnimation(0.016);
    }
    
    public boolean isFacingRight() {
        return facingRight;
    }
    
    public boolean isOnGround() {
        return onGround;
    }
    
    public boolean isWalking() {
        return isWalking;
    }
    
    public boolean isCrouching() {
        return isCrouching;
    }
    
    public int getWalkFrame() {
        return walkFrame;
    }
    
    public double getVelocityX() {
        return velocityX;
    }
    
    public double getVelocityY() {
        return velocityY;
    }
}

