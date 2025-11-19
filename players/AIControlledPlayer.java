package players;

import java.util.Random;

/**
 * AI-controlled player with intelligent movement and combat
 * Moves, jumps, and fights autonomously
 */
public class AIControlledPlayer extends Player {
    private double velocityX;
    private double velocityY;
    private boolean onGround;
    private boolean isJumping;
    private boolean facingRight;
    
    // AI behavior
    private Random random;
    private int actionCooldown;
    private int movementDecision;
    private int jumpCooldown;
    private boolean isWalking;
    private int walkFrame;
    
    // AI states
    private static final int AI_IDLE = 0;
    private static final int AI_APPROACH = 1;
    private static final int AI_RETREAT = 2;
    private static final int AI_STRAFE = 3;
    
    private int aiState;
    private int stateTimer;
    
    public AIControlledPlayer(String name, int x, int y) {
        super(name, x, y);
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = false;
        this.isJumping = false;
        this.facingRight = false;
        this.random = new Random();
        this.actionCooldown = 0;
        this.movementDecision = 0;
        this.jumpCooldown = 0;
        this.aiState = AI_IDLE;
        this.stateTimer = 0;
        this.isWalking = false;
        this.walkFrame = 0;
    }
    
    @Override
    public void makeDecision(Player opponent) {
        // AI decision making for combat
        double healthPercent = (double) health / maxHealth;
        double opponentHealthPercent = (double) opponent.getHealth() / opponent.getMaxHealth();
        
        // Check opponent's weapon and adapt
        boolean opponentHasKnife = opponent.getCurrentWeapon() != null && 
                                   opponent.getCurrentWeapon().getType().equals("MELEE");
        
        if (healthPercent < 0.3) {
            aiState = AI_RETREAT;
        } else if (opponentHealthPercent < 0.4) {
            aiState = AI_APPROACH;
        } else if (opponentHasKnife) {
            // If opponent has knife, keep distance
            aiState = AI_STRAFE;
        } else if (random.nextDouble() < 0.6) {
            aiState = AI_APPROACH;
        } else {
            aiState = AI_STRAFE;
        }
    }
    
    public void updateAI(Player opponent) {
        if (actionCooldown > 0) actionCooldown--;
        if (jumpCooldown > 0) jumpCooldown--;
        
        stateTimer++;
        if (stateTimer > 120) {
            stateTimer = 0;
            makeDecision(opponent);
        }
        
        int distanceToOpponent = Math.abs(opponent.getX() - x);
        boolean opponentOnLeft = opponent.getX() < x;
        facingRight = !opponentOnLeft;
        
        // Adapt weapon based on distance and opponent's weapon
        boolean opponentHasKnife = opponent.getCurrentWeapon() != null && 
                                   opponent.getCurrentWeapon().getType().equals("MELEE");
        
        if (distanceToOpponent < 150 && opponentHasKnife) {
            // Close range with knife opponent - use gun
            if (currentWeapon == null || currentWeapon.getType().equals("MELEE")) {
                setCurrentWeapon(new Gun());
            }
        } else if (distanceToOpponent > 300) {
            // Long range - use gun
            if (currentWeapon == null || currentWeapon.getType().equals("MELEE")) {
                setCurrentWeapon(new Gun());
            }
        }
        
        switch (aiState) {
            case AI_APPROACH:
                if (distanceToOpponent > 200) {
                    velocityX = opponentOnLeft ? -3.5 : 3.5;
                    isWalking = true;
                    if (onGround && jumpCooldown == 0 && random.nextDouble() < 0.05) {
                        velocityY = -14;
                        isJumping = true;
                        jumpCooldown = 60;
                    }
                } else {
                    velocityX = 0;
                    isWalking = false;
                }
                break;
                
            case AI_RETREAT:
                if (distanceToOpponent < 400) {
                    velocityX = opponentOnLeft ? 3.5 : -3.5;
                    isWalking = true;
                    if (onGround && jumpCooldown == 0 && random.nextDouble() < 0.1) {
                        velocityY = -14;
                        isJumping = true;
                        jumpCooldown = 60;
                    }
                } else {
                    velocityX = 0;
                    isWalking = false;
                }
                break;
                
            case AI_STRAFE:
                if (movementDecision == 0) {
                    movementDecision = random.nextInt(3) - 1;
                }
                velocityX = movementDecision * 2.5;
                isWalking = Math.abs(velocityX) > 0.5;
                if (onGround && jumpCooldown == 0 && random.nextDouble() < 0.03) {
                    velocityY = -12;
                    isJumping = true;
                    jumpCooldown = 80;
                }
                if (stateTimer % 40 == 0) {
                    movementDecision = 0;
                }
                break;
                
            default:
                velocityX *= 0.9;
                isWalking = false;
                break;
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

