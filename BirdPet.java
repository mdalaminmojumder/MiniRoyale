package entities;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.BasicStroke;

/**
 * BirdPet - AI-controlled cute bird companion that follows and helps the player
 * Can attack enemies automatically (5 pecks per match, 10% damage each)
 */
public class BirdPet extends GameObject {
    private double targetX, targetY; // Target position (player position)
    private double velocityX, velocityY; // Movement velocity
    private int health; // Bird health
    private int maxHealth; // Maximum health
    private int pecksUsed; // Number of pecks used this match
    private static final int MAX_PECKS = 5; // Increased pecks - more helpful!
    private int attackCooldown; // Cooldown between attacks
    private int animFrame; // Animation frame
    private boolean isAttacking; // True when attacking
    private int attackFrame; // Attack animation frame
    private double direction; // Facing direction (1 = right, -1 = left)
    
    // Facial animation states
    private int blinkTimer = 0; // Timer for blinking
    private boolean isBlinking = false; // Currently blinking
    private int blinkFrame = 0; // Blink animation frame
    private String expression = "happy"; // happy, excited, attacking, dancing
    
    // Dance animation
    private boolean isDancing = false; // True when player wins - dance mode!
    private int danceFrame = 0; // Dance animation frame
    
    // Wing animation
    private double wingFlap = 0; // Wing flapping animation
    
    // AI state
    private GameObject targetEnemy; // Current target enemy
    private int detectionRange = 250; // Increased range - more helpful
    private int attackRange = 60; // Increased attack range
    
    /**
     * Constructor - creates a bird pet
     * @param x Starting X position
     * @param y Starting Y position
     */
    public BirdPet(int x, int y) {
        super(x, y, 28, 24); // 28x24 pixel bird
        this.targetX = x;
        this.targetY = y;
        this.velocityX = 0;
        this.velocityY = 0;
        this.health = 50;
        this.maxHealth = 50;
        this.pecksUsed = 0;
        this.attackCooldown = 0;
        this.animFrame = 0;
        this.isAttacking = false;
        this.attackFrame = 0;
        this.direction = 1;
        this.targetEnemy = null;
    }
    
    /**
     * Update method required by GameObject (not used, use updateAI instead)
     */
    @Override
    public void update() {
        // This method is required by GameObject but we use updateAI instead
        // for more specific AI behavior
    }
    
    /**
     * Update the bird's AI behavior
     * @param playerX Player X position (to follow)
     * @param playerY Player Y position (to follow)
     * @param enemies List of enemies to potentially attack
     */
    public void updateAI(int playerX, int playerY, java.util.List<? extends GameObject> enemies) {
        // Update animations
        animFrame++;
        updateDance();
        wingFlap = Math.sin(animFrame * 0.4) * 8; // Wing flapping animation
        
        // Update expression based on current state
        if (isDancing) {
            expression = "dancing";
        } else if (isAttacking) {
            expression = "attacking";
        } else {
            expression = "happy";
        }
        
        // Find nearest enemy within detection range
        targetEnemy = null;
        double nearestDistance = detectionRange;
        
        for (GameObject enemy : enemies) {
            if (enemy == null) continue;
            double dx = enemy.getX() - x;
            double dy = enemy.getY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance < nearestDistance && distance < detectionRange) {
                nearestDistance = distance;
                targetEnemy = enemy;
            }
        }
        
        // Update expression after checking for enemies
        if (!isDancing && !isAttacking) {
            if (targetEnemy != null) {
                expression = "excited"; // Excited when enemy nearby
            } else {
                expression = "happy";
            }
        }
        
        updateFacialAnimation();
        
        // If dancing, skip AI logic and just dance!
        if (isDancing) {
            return;
        }
        
        // Update attack cooldown
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        
        // Update attack animation
        if (isAttacking) {
            attackFrame++;
            if (attackFrame > 15) {
                isAttacking = false;
                attackFrame = 0;
            }
        }
        
        // AI Decision: Attack enemy or follow player
        if (targetEnemy != null && pecksUsed < MAX_PECKS && attackCooldown <= 0 && 
            nearestDistance < attackRange) {
            // Attack enemy!
            isAttacking = true;
            attackFrame = 0;
            pecksUsed++;
            attackCooldown = 80; // Faster cooldown - more helpful!
            direction = (targetEnemy.getX() > x) ? 1 : -1;
            
            // Move towards enemy slightly during attack
            double attackDx = targetEnemy.getX() - x;
            double attackDy = targetEnemy.getY() - y;
            double attackDist = Math.sqrt(attackDx * attackDx + attackDy * attackDy);
            if (attackDist > 0) {
                velocityX = (attackDx / attackDist) * 3;
                velocityY = (attackDy / attackDist) * 3;
            }
        } else if (targetEnemy != null && nearestDistance < detectionRange) {
            // Move towards enemy
            double dx = targetEnemy.getX() - x;
            double dy = targetEnemy.getY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance > 0) {
                velocityX = (dx / distance) * 2.5;
                velocityY = (dy / distance) * 2.5;
            }
            direction = (targetEnemy.getX() > x) ? 1 : -1;
        } else {
            // Follow player (stay slightly behind/around player)
            double followDistance = 40; // Stay 40 pixels from player
            double dx = playerX - x;
            double dy = playerY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance > followDistance) {
                // Move towards player
                if (distance > 0) {
                    velocityX = (dx / distance) * 2.0;
                    velocityY = (dy / distance) * 2.0;
                }
            } else {
                // Slow down when close
                velocityX *= 0.8;
                velocityY *= 0.8;
            }
            direction = (playerX > x) ? 1 : -1;
        }
        
        // Apply velocity with damping
        x += (int)velocityX;
        y += (int)velocityY;
        velocityX *= 0.9; // Air resistance
        velocityY *= 0.9;
        
        // Keep bird on ground level (same as player)
        if (y > 500) {
            y = 500;
            velocityY = 0;
        }
    }
    
    /**
     * Set dance mode - bird celebrates when player wins!
     */
    public void startDancing() {
        isDancing = true;
        danceFrame = 0;
        expression = "dancing";
    }
    
    /**
     * Stop dancing
     */
    public void stopDancing() {
        isDancing = false;
        expression = "happy";
    }
    
    /**
     * Update dance animation
     */
    private void updateDance() {
        if (isDancing) {
            danceFrame++;
        }
    }
    
    /**
     * Update facial animations (blinking, expressions)
     */
    private void updateFacialAnimation() {
        // Blinking animation
        if (isDancing) {
            // Rapid blinking when dancing (excited!)
            blinkTimer++;
            if (blinkTimer > 5 && !isBlinking) {
                isBlinking = true;
                blinkFrame = 0;
                blinkTimer = 0;
            }
        } else {
            // Normal blinking
            blinkTimer++;
            if (blinkTimer > 60 && !isBlinking) { // Blink every ~2 seconds
                isBlinking = true;
                blinkFrame = 0;
                blinkTimer = 0;
            }
        }
        
        if (isBlinking) {
            blinkFrame++;
            if (blinkFrame > 4) { // Quick blink
                isBlinking = false;
            }
        }
    }
    
    public void updateAIWithObjects(int playerX, int playerY, java.util.List<Object> enemies) {
        // Find nearest enemy by accessing x and y fields via reflection
        int nearestEnemyX = -1;
        int nearestEnemyY = -1;
        double nearestDistance = detectionRange;
        
        for (Object enemy : enemies) {
            if (enemy == null) continue;
            try {
                // Access x and y fields directly (they are public in AnimatedPlayer)
                java.lang.reflect.Field xField = enemy.getClass().getField("x");
                java.lang.reflect.Field yField = enemy.getClass().getField("y");
                int enemyX = xField.getInt(enemy);
                int enemyY = yField.getInt(enemy);
                
                double dx = enemyX - x;
                double dy = enemyY - y;
                double distance = Math.sqrt(dx * dx + dy * dy);
                
                if (distance < nearestDistance && distance < detectionRange) {
                    nearestDistance = distance;
                    nearestEnemyX = enemyX;
                    nearestEnemyY = enemyY;
                }
            } catch (Exception e) {
                // Skip enemies we can't access
                continue;
            }
        }
        
        // Update animations
        animFrame++;
        updateDance();
        wingFlap = Math.sin(animFrame * 0.4) * 8; // Wing flapping animation
        
        // Update expression based on enemy detection
        if (isDancing) {
            expression = "dancing";
        } else if (isAttacking) {
            expression = "attacking";
        } else if (nearestEnemyX >= 0) {
            expression = "excited"; // Excited when enemy nearby
        } else {
            expression = "happy";
        }
        
        updateFacialAnimation();
        
        // If dancing, skip AI logic and just dance!
        if (isDancing) {
            return;
        }
        
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        
        if (isAttacking) {
            attackFrame++;
            if (attackFrame > 15) {
                isAttacking = false;
                attackFrame = 0;
            }
        }
        
        // AI Decision: Attack enemy or follow player
        if (nearestEnemyX >= 0 && pecksUsed < MAX_PECKS && attackCooldown <= 0 && 
            nearestDistance < attackRange) {
            isAttacking = true;
            attackFrame = 0;
            pecksUsed++;
            attackCooldown = 80; // Faster cooldown - more helpful!
            direction = (nearestEnemyX > x) ? 1 : -1;
            
            double attackDx = nearestEnemyX - x;
            double attackDy = nearestEnemyY - y;
            double attackDist = Math.sqrt(attackDx * attackDx + attackDy * attackDy);
            if (attackDist > 0) {
                velocityX = (attackDx / attackDist) * 3;
                velocityY = (attackDy / attackDist) * 3;
            }
        } else if (nearestEnemyX >= 0 && nearestDistance < detectionRange) {
            double dx = nearestEnemyX - x;
            double dy = nearestEnemyY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance > 0) {
                velocityX = (dx / distance) * 2.5;
                velocityY = (dy / distance) * 2.5;
            }
            direction = (nearestEnemyX > x) ? 1 : -1;
        } else {
            double followDistance = 40;
            double dx = playerX - x;
            double dy = playerY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance > followDistance) {
                if (distance > 0) {
                    velocityX = (dx / distance) * 2.0;
                    velocityY = (dy / distance) * 2.0;
                }
            } else {
                velocityX *= 0.8;
                velocityY *= 0.8;
            }
            direction = (playerX > x) ? 1 : -1;
        }
        
        x += (int)velocityX;
        y += (int)velocityY;
        velocityX *= 0.9;
        velocityY *= 0.9;
        
        if (y > 500) {
            y = 500;
            velocityY = 0;
        }
    }
    
    /**
     * Check if bird is currently attacking
     * @return true if attacking
     */
    public boolean isAttacking() {
        return isAttacking && attackFrame < 10;
    }
    
    /**
     * Get damage dealt by bird peck (10% of max health)
     * @param enemyMaxHealth Enemy's max health
     * @return Damage amount
     */
    public int getBiteDamage(int enemyMaxHealth) {
        return (int)(enemyMaxHealth * 0.10); // 10% damage (kept method name for compatibility)
    }
    
    /**
     * Reset pecks for new match
     */
    public void resetBites() {
        pecksUsed = 0;
    }
    
    /**
     * Get number of bites used (for compatibility)
     */
    public int getBitesUsed() {
        return pecksUsed;
    }
    
    /**
     * Get max bites (for compatibility)
     */
    public int getMaxBites() {
        return MAX_PECKS;
    }
    
    /**
     * Draw the cute bird on screen
     * @param g2d Graphics2D for drawing
     */
    @Override
    public void draw(Graphics2D g2d) {
        // Dance animation - bouncy dance when player wins!
        double danceBounce = 0;
        double danceWiggle = 0;
        if (isDancing) {
            // Cute bouncy dance - up and down movement
            danceBounce = Math.sin(danceFrame * 0.3) * 8; // Big bounce!
            danceWiggle = Math.sin(danceFrame * 0.5) * 6; // Side wiggle
        }
        
        // Bird body animation - cute bouncy movement
        double bodyBounce = Math.sin(animFrame * 0.2) * 2;
        
        // Attack animation - lean forward
        int attackLean = isAttacking ? (int)(Math.sin(attackFrame * 0.5) * 8) : 0;
        
        int drawX = x + attackLean * (int)direction + (int)danceWiggle;
        int drawY = y - (int)bodyBounce - (int)danceBounce;
        
        // Shadow under bird for depth
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval(drawX - 2, y + 2, width + 4, 6);
        
        // Cute bird body - round and fluffy!
        // Main body with gradient effect - bright yellow/orange bird
        g2d.setColor(new Color(255, 220, 100)); // Bright sunny yellow
        g2d.fillOval(drawX, drawY, width, height);
        
        // Soft inner highlight for cuteness
        g2d.setColor(new Color(255, 240, 150, 180));
        g2d.fillOval(drawX + 3, drawY + 3, width - 6, height - 8);
        
        // Additional subtle highlight on top
        g2d.setColor(new Color(255, 250, 180, 120));
        g2d.fillOval(drawX + 4, drawY + 4, width - 8, (height - 8) / 2);
        
        // Soft outline for definition
        g2d.setColor(new Color(240, 200, 80, 100));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(drawX, drawY, width, height);
        
        // Cute bird head - round and perfect!
        int headSize = 24; // Big head for cuteness!
        int headX = drawX + (int)(direction * 6);
        int headY = drawY - 10; // Higher head position
        if (isDancing) {
            headSize = 26; // Extra big when dancing!
        }
        
        // Head shadow for depth
        g2d.setColor(new Color(240, 200, 80, 80));
        g2d.fillOval(headX + 1, headY + 1, headSize, headSize);
        
        // Main head color - bright yellow
        g2d.setColor(new Color(255, 220, 100)); // Same bright yellow
        g2d.fillOval(headX, headY, headSize, headSize);
        
        // Head highlight - makes it look rounder and cuter
        g2d.setColor(new Color(255, 245, 180, 200));
        g2d.fillOval(headX + 2, headY + 2, headSize - 4, (headSize - 4) / 2);
        
        // Soft head outline
        g2d.setColor(new Color(240, 200, 80, 120));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(headX, headY, headSize, headSize);
        
        // Cute wings - animated flapping!
        double wingAngle = wingFlap;
        if (isDancing) {
            wingAngle = Math.sin(danceFrame * 0.6) * 15; // Extra flapping when dancing!
        }
        
        // Left wing
        g2d.setColor(new Color(255, 200, 80)); // Slightly darker yellow
        int wingX = headX + (int)(direction * 4);
        int wingY = headY + 8;
        int[] leftWingX = {
            wingX,
            wingX + (int)(Math.cos(Math.toRadians(wingAngle)) * 8 * direction),
            wingX + (int)(Math.cos(Math.toRadians(wingAngle + 20)) * 6 * direction)
        };
        int[] leftWingY = {
            wingY,
            wingY + (int)(Math.sin(Math.toRadians(wingAngle)) * 8),
            wingY + (int)(Math.sin(Math.toRadians(wingAngle + 20)) * 6)
        };
        g2d.fillPolygon(leftWingX, leftWingY, 3);
        
        // Right wing
        int[] rightWingX = {
            wingX + 12,
            wingX + 12 + (int)(Math.cos(Math.toRadians(-wingAngle)) * 8 * direction),
            wingX + 12 + (int)(Math.cos(Math.toRadians(-wingAngle + 20)) * 6 * direction)
        };
        int[] rightWingY = {
            wingY,
            wingY + (int)(Math.sin(Math.toRadians(-wingAngle)) * 8),
            wingY + (int)(Math.sin(Math.toRadians(-wingAngle + 20)) * 6)
        };
        g2d.fillPolygon(rightWingX, rightWingY, 3);
        
        // Wing highlights
        g2d.setColor(new Color(255, 230, 120, 150));
        g2d.fillPolygon(new int[]{leftWingX[0], leftWingX[1], leftWingX[2]}, 
                       new int[]{leftWingY[0] + 1, leftWingY[1], leftWingY[2]}, 3);
        g2d.fillPolygon(new int[]{rightWingX[0], rightWingX[1], rightWingX[2]}, 
                       new int[]{rightWingY[0] + 1, rightWingY[1], rightWingY[2]}, 3);
        
        // BIG CUTE EYES - on sides of head like a real bird!
        // Eye shadows for depth
        g2d.setColor(new Color(200, 200, 200, 60));
        g2d.fillOval(headX + 3, headY + 8, 6, 7);
        g2d.fillOval(headX + 15, headY + 8, 6, 7);
        
        // Bright white eyes
        g2d.setColor(new Color(255, 255, 255));
        
        // Eye animation - blinking and expressions
        int eyeHeight = 7; // Bird eyes are round
        int eyeY = headY + 8;
        int eyeWidth = 6; // Round eyes
        
        if (isBlinking) {
            // Blinking animation - eyes squint
            eyeHeight = Math.max(1, 7 - blinkFrame * 2);
            eyeY = headY + 8 + (3 - blinkFrame);
        } else if (expression.equals("dancing")) {
            // Dancing - extra sparkly big eyes!
            eyeHeight = 8;
            eyeWidth = 7;
            int sparkle = (int)(Math.sin(danceFrame * 0.8) * 1);
            eyeY = headY + 7 + sparkle;
        } else if (expression.equals("excited")) {
            // Excited - eyes widen slightly
            eyeHeight = 8;
            eyeWidth = 7;
        } else if (expression.equals("attacking")) {
            // Attacking - focused eyes
            eyeHeight = 6;
            eyeWidth = 5;
        }
        
        g2d.fillOval(headX + 4, eyeY, eyeWidth, eyeHeight); // Left eye
        g2d.fillOval(headX + 16, eyeY, eyeWidth, eyeHeight); // Right eye
        
        // Eye outline for definition
        g2d.setColor(new Color(200, 200, 200, 100));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawOval(headX + 4, eyeY, eyeWidth, eyeHeight);
        g2d.drawOval(headX + 16, eyeY, eyeWidth, eyeHeight);
        
        // Pupils - big and round with expression-based movement
        int pupilOffset = (int)(Math.sin(animFrame * 0.1) * 1);
        int pupilSize = 4; // Bird pupils
        
        if (isBlinking) {
            pupilSize = Math.max(1, 4 - blinkFrame);
        } else if (expression.equals("dancing")) {
            // Dancing - pupils move side to side excitedly!
            pupilOffset = (int)(Math.sin(danceFrame * 0.6) * 2);
            pupilSize = 5; // Bigger pupils when excited
        } else if (expression.equals("excited")) {
            pupilSize = 5; // Bigger when excited
        }
        
        // Pupil base - dark black
        g2d.setColor(new Color(30, 30, 30)); // Dark black
        g2d.fillOval(headX + 5 + pupilOffset, eyeY + (eyeHeight - pupilSize) / 2, pupilSize, pupilSize); // Left pupil
        g2d.fillOval(headX + 17 + pupilOffset, eyeY + (eyeHeight - pupilSize) / 2, pupilSize, pupilSize); // Right pupil
        
        // Eye shine - sparkle effect (super cute!)
        if (!isBlinking) {
            // Main shine
            g2d.setColor(new Color(255, 255, 255));
            g2d.fillOval(headX + 6 + pupilOffset, eyeY + 1 + (eyeHeight - pupilSize) / 2, 2, 2);
            g2d.fillOval(headX + 18 + pupilOffset, eyeY + 1 + (eyeHeight - pupilSize) / 2, 2, 2);
            
            // Extra sparkle when excited/dancing
            if (expression.equals("dancing") || expression.equals("excited")) {
                int sparkleX = (int)(Math.sin(danceFrame * 0.5) * 2);
                int sparkleY = (int)(Math.cos(danceFrame * 0.5) * 1);
                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.fillOval(headX + 7 + pupilOffset + sparkleX, eyeY + 2 + (eyeHeight - pupilSize) / 2 + sparkleY, 1, 1);
                g2d.fillOval(headX + 19 + pupilOffset + sparkleX, eyeY + 2 + (eyeHeight - pupilSize) / 2 + sparkleY, 1, 1);
            }
        }
        
        // Cute orange beak - PERFECTED!
        int beakY = headY + 14;
        if (isDancing) {
            beakY += (int)(Math.sin(danceFrame * 0.4) * 1); // Beak bounces when dancing
        }
        
        // Beak shadow
        g2d.setColor(new Color(200, 120, 40, 100));
        g2d.fillOval(headX + 11, beakY + 1, 4, 3);
        
        // Main beak - cute orange triangle
        g2d.setColor(new Color(255, 150, 50)); // Bright orange
        int[] beakX = {headX + 11, headX + 13, headX + 15};
        int[] beakYPoints = {beakY, beakY + 4, beakY};
        g2d.fillPolygon(beakX, beakYPoints, 3);
        
        // Beak highlight
        g2d.setColor(new Color(255, 180, 80));
        g2d.fillOval(headX + 11, beakY, 3, 2);
        
        // Beak line (mouth)
        g2d.setColor(new Color(200, 100, 30));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawLine(headX + 11, beakY + 2, headX + 15, beakY + 2);
        
        // Cute mouth expression - beak opens when excited/dancing!
        if (expression.equals("dancing")) {
            // Dancing - beak opens wide!
            g2d.setColor(new Color(255, 150, 50));
            g2d.fillOval(headX + 10, beakY, 6, 5);
            // Tongue (if you want)
            g2d.setColor(new Color(255, 100, 120));
            g2d.fillOval(headX + 11, beakY + 2, 4, 2);
        } else if (expression.equals("excited")) {
            // Excited - beak slightly open
            g2d.setColor(new Color(255, 150, 50));
            g2d.fillOval(headX + 11, beakY, 4, 3);
        }
        
        // Cute blush cheeks - PERFECTED with gradient effect!
        int blushAlpha = 140;
        int blushSize = 4;
        if (expression.equals("dancing") || expression.equals("excited")) {
            blushAlpha = 200; // Brighter blush when excited
            blushSize = 5; // Bigger blush when excited
        }
        
        // Blush gradient - outer
        g2d.setColor(new Color(255, 180, 200, blushAlpha));
        g2d.fillOval(headX - 2, headY + 10, blushSize, 3);
        g2d.fillOval(headX + 20, headY + 10, blushSize, 3);
        
        // Blush inner - softer
        g2d.setColor(new Color(255, 200, 220, blushAlpha - 40));
        g2d.fillOval(headX - 1, headY + 11, blushSize - 1, 2);
        g2d.fillOval(headX + 21, headY + 11, blushSize - 1, 2);
        
        // Cute tail feathers - PERFECTED!
        int tailX = drawX - (int)(direction * 3);
        int tailY = drawY + 10;
        double tailSwing = Math.sin(animFrame * 0.15) * 10;
        if (isDancing) {
            // Extra wiggly tail when dancing!
            tailSwing = Math.sin(danceFrame * 0.8) * 20; // Much more wiggly!
        }
        
        // Tail feathers - multiple feathers for cuteness!
        g2d.setColor(new Color(255, 200, 80)); // Slightly darker yellow
        for (int i = 0; i < 3; i++) {
            double featherAngle = tailSwing + (i - 1) * 8;
            int featherEndX = tailX + (int)(Math.cos(Math.toRadians(featherAngle)) * 12 * direction);
            int featherEndY = tailY + (int)(Math.sin(Math.toRadians(featherAngle)) * 12);
            
            // Feather shape
            int[] featherX = {
                tailX,
                featherEndX - 2,
                featherEndX,
                featherEndX + 2
            };
            int[] featherY = {
                tailY + i * 2,
                featherEndY - 1,
                featherEndY,
                featherEndY - 1
            };
            g2d.fillPolygon(featherX, featherY, 4);
        }
        
        // Tail feather highlights
        g2d.setColor(new Color(255, 230, 140, 150));
        for (int i = 0; i < 3; i++) {
            double featherAngle = tailSwing + (i - 1) * 8;
            int featherEndX = tailX + (int)(Math.cos(Math.toRadians(featherAngle)) * 12 * direction);
            int featherEndY = tailY + (int)(Math.sin(Math.toRadians(featherAngle)) * 12);
            g2d.fillOval(featherEndX - 2, featherEndY - 2, 4, 4);
        }
        
        // Attack effect (when pecking) - softer color
        if (isAttacking && attackFrame < 10) {
            g2d.setColor(new Color(255, 150, 150, 120)); // Softer red
            int peckX = headX + (int)(direction * 16);
            int peckY = headY + 12;
            g2d.fillOval(peckX - 3, peckY - 3, 6, 6);
        }
        
        // Health bar (small, above bird)
        if (health < maxHealth) {
            int barWidth = 30;
            int barHeight = 3;
            g2d.setColor(new Color(100, 100, 100));
            g2d.fillRect(drawX + (width - barWidth)/2, drawY - 12, barWidth, barHeight);
            double healthPercent = (double)health / maxHealth;
            g2d.setColor(new Color(0, 255, 0));
            g2d.fillRect(drawX + (width - barWidth)/2, drawY - 12, (int)(barWidth * healthPercent), barHeight);
        }
    }
    
    // Getters
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
}

