package entities;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.BasicStroke;

/**
 * CatPet - AI-controlled cat companion that follows and helps the player
 * Can attack enemies automatically (2 bites per match, 10% damage each)
 */
public class CatPet extends GameObject {
    private double targetX, targetY; // Target position (player position)
    private double velocityX, velocityY; // Movement velocity
    private int health; // Cat health
    private int maxHealth; // Maximum health
    private int bitesUsed; // Number of bites used this match
    private static final int MAX_BITES = 5; // Increased bites - more helpful!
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
    
    // AI state
    private GameObject targetEnemy; // Current target enemy
    private int detectionRange = 250; // Increased range - more helpful
    private int attackRange = 60; // Increased attack range
    
    /**
     * Constructor - creates a cat pet
     * @param x Starting X position
     * @param y Starting Y position
     */
    public CatPet(int x, int y) {
        super(x, y, 30, 25); // 30x25 pixel cat
        this.targetX = x;
        this.targetY = y;
        this.velocityX = 0;
        this.velocityY = 0;
        this.health = 50;
        this.maxHealth = 50;
        this.bitesUsed = 0;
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
     * Update the cat's AI behavior
     * @param playerX Player X position (to follow)
     * @param playerY Player Y position (to follow)
     * @param enemies List of enemies to potentially attack
     */
    public void updateAI(int playerX, int playerY, java.util.List<? extends GameObject> enemies) {
        // Update animations
        animFrame++;
        updateDance();
        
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
        if (targetEnemy != null && bitesUsed < MAX_BITES && attackCooldown <= 0 && 
            nearestDistance < attackRange) {
            // Attack enemy!
            isAttacking = true;
            attackFrame = 0;
            bitesUsed++;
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
        
        // Keep cat on ground level (same as player)
        if (y > 500) {
            y = 500;
            velocityY = 0;
        }
    }
    
    /**
     * Update the cat's AI behavior with enemies that have x and y fields
     * Alternative method to accept objects with x and y coordinates
     * @param playerX Player X position (to follow)
     * @param playerY Player Y position (to follow)
     * @param enemies List of enemies with x and y fields to potentially attack
     */
    /**
     * Set dance mode - cat celebrates when player wins!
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
        
        // Expression is updated in updateAI methods based on current state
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
        if (nearestEnemyX >= 0 && bitesUsed < MAX_BITES && attackCooldown <= 0 && 
            nearestDistance < attackRange) {
            isAttacking = true;
            attackFrame = 0;
            bitesUsed++;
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
     * Check if cat is currently attacking
     * @return true if attacking
     */
    public boolean isAttacking() {
        return isAttacking && attackFrame < 10;
    }
    
    /**
     * Get damage dealt by cat bite (10% of max health)
     * @param enemyMaxHealth Enemy's max health
     * @return Damage amount
     */
    public int getBiteDamage(int enemyMaxHealth) {
        return (int)(enemyMaxHealth * 0.10); // 10% damage
    }
    
    /**
     * Reset bites for new match
     */
    public void resetBites() {
        bitesUsed = 0;
    }
    
    /**
     * Draw the cat on screen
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
        
        // Cat body animation - cute bouncy movement
        double bodyBounce = Math.sin(animFrame * 0.2) * 2;
        
        // Attack animation - lean forward
        int attackLean = isAttacking ? (int)(Math.sin(attackFrame * 0.5) * 8) : 0;
        
        int drawX = x + attackLean * (int)direction + (int)danceWiggle;
        int drawY = y - (int)bodyBounce - (int)danceBounce;
        
        // Shadow under cat for depth
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval(drawX - 2, y + 2, width + 4, 6);
        
        // Cute cat body (rounder, softer color) - PERFECTED!
        // Main body with gradient effect
        g2d.setColor(new Color(255, 210, 170)); // Warmer, softer peachy/orange
        g2d.fillOval(drawX, drawY, width, height);
        
        // Soft inner highlight for cuteness - more pronounced
        g2d.setColor(new Color(255, 235, 200, 180));
        g2d.fillOval(drawX + 3, drawY + 3, width - 6, height - 8);
        
        // Additional subtle highlight on top
        g2d.setColor(new Color(255, 245, 220, 120));
        g2d.fillOval(drawX + 4, drawY + 4, width - 8, (height - 8) / 2);
        
        // Soft outline for definition
        g2d.setColor(new Color(240, 190, 150, 100));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(drawX, drawY, width, height);
        
        // Cute cat head (bigger and rounder) - PERFECTED proportions!
        int headSize = 26; // Even bigger head for maximum cuteness!
        int headX = drawX + (int)(direction * 8);
        int headY = drawY - 12; // Higher head position for cuter look
        if (isDancing) {
            headSize = 28; // Extra big when dancing!
        }
        
        // Head shadow for depth
        g2d.setColor(new Color(240, 180, 140, 80));
        g2d.fillOval(headX + 1, headY + 1, headSize, headSize);
        
        // Main head color - warmer and softer
        g2d.setColor(new Color(255, 210, 170)); // Same soft color as body
        g2d.fillOval(headX, headY, headSize, headSize);
        
        // Head highlight - makes it look rounder and cuter
        g2d.setColor(new Color(255, 240, 210, 200));
        g2d.fillOval(headX + 2, headY + 2, headSize - 4, (headSize - 4) / 2);
        
        // Soft head outline
        g2d.setColor(new Color(240, 190, 150, 120));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(headX, headY, headSize, headSize);
        
        // Cute ears (more rounded, fluffier) - PERFECTED!
        // Left ear with better shape
        g2d.setColor(new Color(240, 185, 145)); // Slightly darker but still soft
        int[] earX = {headX + 2, headX + 6, headX + 9};
        int[] earY = {headY - 1, headY - 12, headY - 1};
        g2d.fillPolygon(earX, earY, 3);
        
        // Right ear
        int[] earX2 = {headX + 15, headX + 18, headX + 22};
        g2d.fillPolygon(earX2, earY, 3);
        
        // Ear shadows for depth
        g2d.setColor(new Color(220, 165, 125, 150));
        g2d.fillPolygon(new int[]{headX + 3, headX + 6, headX + 8}, 
                       new int[]{headY - 2, headY - 11, headY - 2}, 3);
        g2d.fillPolygon(new int[]{headX + 16, headX + 18, headX + 21}, 
                       new int[]{headY - 2, headY - 11, headY - 2}, 3);
        
        // Inner ear fluff (cute detail) - bigger and pinker!
        g2d.setColor(new Color(255, 200, 220)); // Softer pink
        g2d.fillOval(headX + 5, headY - 5, 4, 6);
        g2d.fillOval(headX + 16, headY - 5, 4, 6);
        
        // Inner ear highlight
        g2d.setColor(new Color(255, 230, 240, 180));
        g2d.fillOval(headX + 5, headY - 4, 3, 4);
        g2d.fillOval(headX + 17, headY - 4, 3, 4);
        
        // BIG CUTE EYES - PERFECTED for maximum cuteness!
        // Eye shadows for depth
        g2d.setColor(new Color(200, 200, 200, 60));
        g2d.fillOval(headX + 5, headY + 8, 7, 8);
        g2d.fillOval(headX + 13, headY + 8, 7, 8);
        
        // Bright white eyes - bigger and more perfect!
        g2d.setColor(new Color(255, 255, 255)); // Bright white eyes
        
        // Eye animation - blinking and expressions
        int eyeHeight = 9; // Bigger default eyes!
        int eyeY = headY + 6;
        int eyeWidth = 8; // Wider eyes
        
        if (isBlinking) {
            // Blinking animation - eyes squint
            eyeHeight = Math.max(1, 9 - blinkFrame * 2);
            eyeY = headY + 6 + (4 - blinkFrame);
        } else if (expression.equals("dancing")) {
            // Dancing - extra sparkly big eyes!
            eyeHeight = 10;
            eyeWidth = 9;
            int sparkle = (int)(Math.sin(danceFrame * 0.8) * 1);
            eyeY = headY + 5 + sparkle;
        } else if (expression.equals("excited")) {
            // Excited - eyes widen slightly
            eyeHeight = 10;
            eyeWidth = 9;
        } else if (expression.equals("attacking")) {
            // Attacking - focused eyes
            eyeHeight = 8;
            eyeWidth = 7;
        }
        
        g2d.fillOval(headX + 4, eyeY, eyeWidth, eyeHeight); // Left eye
        g2d.fillOval(headX + 12, eyeY, eyeWidth, eyeHeight); // Right eye
        
        // Eye outline for definition
        g2d.setColor(new Color(200, 200, 200, 100));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawOval(headX + 4, eyeY, eyeWidth, eyeHeight);
        g2d.drawOval(headX + 12, eyeY, eyeWidth, eyeHeight);
        
        // Pupils - PERFECTED big and round with expression-based movement
        // Beautiful bright blue pupils with gradient effect
        int pupilOffset = (int)(Math.sin(animFrame * 0.1) * 1);
        int pupilSize = 5; // Bigger pupils!
        
        if (isBlinking) {
            pupilSize = Math.max(1, 5 - blinkFrame);
        } else if (expression.equals("dancing")) {
            // Dancing - pupils move side to side excitedly!
            pupilOffset = (int)(Math.sin(danceFrame * 0.6) * 2);
            pupilSize = 6; // Even bigger pupils when excited
        } else if (expression.equals("excited")) {
            pupilSize = 6; // Bigger when excited
        }
        
        // Pupil base - bright blue
        g2d.setColor(new Color(80, 170, 255)); // Vibrant blue
        g2d.fillOval(headX + 6 + pupilOffset, eyeY + (eyeHeight - pupilSize) / 2, pupilSize, pupilSize); // Left pupil
        g2d.fillOval(headX + 14 + pupilOffset, eyeY + (eyeHeight - pupilSize) / 2, pupilSize, pupilSize); // Right pupil
        
        // Pupil highlight - darker center for depth
        g2d.setColor(new Color(40, 120, 220));
        g2d.fillOval(headX + 7 + pupilOffset, eyeY + 1 + (eyeHeight - pupilSize) / 2, pupilSize - 2, pupilSize - 2);
        g2d.fillOval(headX + 15 + pupilOffset, eyeY + 1 + (eyeHeight - pupilSize) / 2, pupilSize - 2, pupilSize - 2);
        
        // Eye shine - PERFECTED sparkle effect (super cute!)
        if (!isBlinking) {
            // Main shine
            g2d.setColor(new Color(255, 255, 255));
            g2d.fillOval(headX + 7 + pupilOffset, eyeY + 1 + (eyeHeight - pupilSize) / 2, 3, 3);
            g2d.fillOval(headX + 15 + pupilOffset, eyeY + 1 + (eyeHeight - pupilSize) / 2, 3, 3);
            
            // Extra sparkle when excited/dancing
            if (expression.equals("dancing") || expression.equals("excited")) {
                int sparkleX = (int)(Math.sin(danceFrame * 0.5) * 2);
                int sparkleY = (int)(Math.cos(danceFrame * 0.5) * 1);
                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.fillOval(headX + 8 + pupilOffset + sparkleX, eyeY + 2 + (eyeHeight - pupilSize) / 2 + sparkleY, 2, 2);
                g2d.fillOval(headX + 16 + pupilOffset + sparkleX, eyeY + 2 + (eyeHeight - pupilSize) / 2 + sparkleY, 2, 2);
            }
        }
        
        // Cute pink nose - PERFECTED with better shape and shading!
        int noseY = headY + 15;
        if (isDancing) {
            noseY += (int)(Math.sin(danceFrame * 0.4) * 1); // Nose bounces when dancing
        }
        
        // Nose shadow
        g2d.setColor(new Color(240, 130, 160, 100));
        g2d.fillOval(headX + 10, noseY + 1, 5, 4);
        
        // Main nose - cute pink triangle shape
        g2d.setColor(new Color(255, 160, 190)); // Softer pink
        int[] noseX = {headX + 10, headX + 12, headX + 14};
        int[] noseYPoints = {noseY, noseY + 4, noseY};
        g2d.fillPolygon(noseX, noseYPoints, 3);
        
        // Nose highlight
        g2d.setColor(new Color(255, 200, 220));
        g2d.fillOval(headX + 10, noseY, 3, 2);
        
        // Nostrils - cute detail
        g2d.setColor(new Color(220, 120, 150));
        g2d.fillOval(headX + 10, noseY + 1, 1, 1);
        g2d.fillOval(headX + 13, noseY + 1, 1, 1);
        
        // Cute mouth - PERFECTED expression-based mouth animation!
        g2d.setStroke(new BasicStroke(2f)); // Slightly thicker for better visibility
        int mouthY = headY + 17;
        
        if (expression.equals("dancing")) {
            // Dancing - big happy open mouth!
            int mouthOpen = 9 + (int)(Math.sin(danceFrame * 0.5) * 2);
            g2d.setColor(new Color(200, 100, 130));
            g2d.fillOval(headX + 8, mouthY, mouthOpen, 7);
            // Tongue out when dancing (so cute!)
            g2d.setColor(new Color(255, 170, 190)); // Softer pink tongue
            g2d.fillOval(headX + 10, mouthY + 6, 5, 4);
            // Tongue highlight
            g2d.setColor(new Color(255, 200, 220));
            g2d.fillOval(headX + 10, mouthY + 6, 3, 2);
        } else if (expression.equals("excited")) {
            // Excited - wider, happier smile
            g2d.setColor(new Color(200, 120, 150));
            g2d.drawArc(headX + 6, mouthY, 11, 6, 0, 180);
            // Smile highlight
            g2d.setColor(new Color(220, 140, 170, 150));
            g2d.drawArc(headX + 7, mouthY + 1, 9, 4, 0, 180);
        } else if (expression.equals("attacking")) {
            // Attacking - determined pout
            g2d.setColor(new Color(180, 100, 120));
            g2d.drawArc(headX + 8, mouthY + 1, 7, 4, 180, 180);
        } else {
            // Happy - PERFECTED cute smile
            g2d.setColor(new Color(200, 120, 150));
            g2d.drawArc(headX + 8, mouthY, 7, 5, 0, 180);
            // Smile highlight for extra cuteness
            g2d.setColor(new Color(220, 140, 170, 120));
            g2d.drawArc(headX + 9, mouthY + 1, 5, 3, 0, 180);
        }
        
        // Cute blush cheeks - PERFECTED with gradient effect!
        int blushAlpha = 140;
        int blushSize = 5;
        if (expression.equals("dancing") || expression.equals("excited")) {
            blushAlpha = 200; // Brighter blush when excited
            blushSize = 6; // Bigger blush when excited
        }
        
        // Blush gradient - outer
        g2d.setColor(new Color(255, 190, 210, blushAlpha));
        g2d.fillOval(headX - 3, headY + 12, blushSize, 4);
        g2d.fillOval(headX + 21, headY + 12, blushSize, 4);
        
        // Blush inner - softer
        g2d.setColor(new Color(255, 210, 230, blushAlpha - 40));
        g2d.fillOval(headX - 2, headY + 13, blushSize - 2, 3);
        g2d.fillOval(headX + 22, headY + 13, blushSize - 2, 3);
        
        // Whiskers - PERFECTED cute detail!
        g2d.setColor(new Color(200, 180, 160, 150));
        g2d.setStroke(new BasicStroke(1.2f));
        // Left whiskers
        g2d.drawLine(headX - 4, headY + 14, headX - 10, headY + 13);
        g2d.drawLine(headX - 4, headY + 16, headX - 10, headY + 16);
        g2d.drawLine(headX - 4, headY + 18, headX - 10, headY + 19);
        // Right whiskers
        g2d.drawLine(headX + 28, headY + 14, headX + 34, headY + 13);
        g2d.drawLine(headX + 28, headY + 16, headX + 34, headY + 16);
        g2d.drawLine(headX + 28, headY + 18, headX + 34, headY + 19);
        
        // Cute fluffy tail - PERFECTED with better curves and fluff!
        int tailX = drawX - (int)(direction * 5);
        int tailY = drawY + 8;
        double tailSwing = Math.sin(animFrame * 0.15) * 12;
        if (isDancing) {
            // Extra wiggly tail when dancing!
            tailSwing = Math.sin(danceFrame * 0.8) * 25; // Much more wiggly!
        }
        
        // Tail base - thicker and fluffier
        g2d.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // Thicker, rounded tail
        g2d.setColor(new Color(255, 200, 160));
        int tailEndX = tailX + (int)(Math.cos(Math.toRadians(tailSwing)) * 20 * direction);
        int tailEndY = tailY + (int)(Math.sin(Math.toRadians(tailSwing)) * 20);
        g2d.drawLine(tailX, tailY, tailEndX, tailEndY);
        
        // Tail fluff (cute rounded end) - bigger and fluffier!
        g2d.setColor(new Color(255, 200, 160));
        g2d.fillOval(tailEndX - 6, tailEndY - 6, 12, 12);
        
        // Tail fluff highlight
        g2d.setColor(new Color(255, 230, 200, 180));
        g2d.fillOval(tailEndX - 5, tailEndY - 5, 8, 8);
        
        // Tail outline for definition
        g2d.setColor(new Color(240, 190, 150, 120));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(tailEndX - 6, tailEndY - 6, 12, 12);
        
        // Attack effect (when biting) - softer color
        if (isAttacking && attackFrame < 10) {
            g2d.setColor(new Color(255, 150, 150, 120)); // Softer red
            int biteX = headX + (int)(direction * 18);
            int biteY = headY + 10;
            g2d.fillOval(biteX - 4, biteY - 4, 8, 8);
        }
        
        // Health bar (small, above cat)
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
    public int getBitesUsed() { return bitesUsed; }
    public int getMaxBites() { return MAX_BITES; }
}

