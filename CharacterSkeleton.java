package animation;

import java.awt.*;
import java.awt.geom.*;

/**
 * CharacterSkeleton - Handles realistic character posing and animation
 * using forward kinematics for natural movement.
 */
public class CharacterSkeleton {
    // Fixed anchor points
    public static final int GROUND_Y = 500;  // Ground level (constant)
    
    // Body segment lengths (in pixels)
    public static final int HEAD_SIZE = 20;
    private static final int TORSO_LENGTH = 40;
    private static final int UPPER_LEG_LENGTH = 35;  // Thigh
    private static final int LOWER_LEG_LENGTH = 35;  // Calf
    private static final int FOOT_LENGTH = 15;
    private static final int UPPER_ARM_LENGTH = 28;
    private static final int LOWER_ARM_LENGTH = 25;
    private static final int HAND_SIZE = 10;
    
    // Current pose angles (in degrees)
    private double headAngle = 0;
    private double torsoAngle = 0;
    private double leftHipAngle = 180;
    private double leftKneeAngle = 180;
    private double leftAnkleAngle = 90;
    private double rightHipAngle = 180;
    private double rightKneeAngle = 180;
    private double rightAnkleAngle = 90;
    private double leftShoulderAngle = 0;
    private double leftElbowAngle = 0;
    private double rightShoulderAngle = 0;
    private double rightElbowAngle = 0;
    
    // Current position
    private int x, y;
    private int direction = 1;  // 1 for right, -1 for left
    private boolean isCrouching = false;
    private double crouchProgress = 0;  // 0.0 to 1.0
    
    // Calculated positions (using forward kinematics)
    private Point2D.Double headPos = new Point2D.Double();
    private Point2D.Double neckPos = new Point2D.Double();
    private Point2D.Double leftShoulderPos = new Point2D.Double();
    private Point2D.Double rightShoulderPos = new Point2D.Double();
    private Point2D.Double torsoTop = new Point2D.Double();
    private Point2D.Double torsoBottom = new Point2D.Double();
    private Point2D.Double leftHip = new Point2D.Double();
    private Point2D.Double rightHip = new Point2D.Double();
    private Point2D.Double leftKnee = new Point2D.Double();
    private Point2D.Double rightKnee = new Point2D.Double();
    private Point2D.Double leftAnkle = new Point2D.Double();
    private Point2D.Double rightAnkle = new Point2D.Double();
    private Point2D.Double leftFoot = new Point2D.Double();
    private Point2D.Double rightFoot = new Point2D.Double();
    private Point2D.Double leftElbow = new Point2D.Double();
    private Point2D.Double rightElbow = new Point2D.Double();
    private Point2D.Double leftWrist = new Point2D.Double();
    private Point2D.Double rightWrist = new Point2D.Double();
    private Point2D.Double leftHand = new Point2D.Double();
    private Point2D.Double rightHand = new Point2D.Double();
    
    // Animation
    private int animFrame = 0;
    private double walkCycle = 0;
    private boolean isMoving = false;
    
    public CharacterSkeleton(int x, int y) {
        this.x = x;
        this.y = y;
        calculatePositions();
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        calculatePositions();
    }
    
    public void setDirection(int direction) {
        this.direction = direction > 0 ? 1 : -1;
    }
    
    public void setCrouching(boolean crouching) {
        this.isCrouching = crouching;
    }
    
    public void setMoving(boolean moving) {
        this.isMoving = moving;
    }
    
    public void update() {
        // Update animation frame
        if (isMoving) {
            walkCycle = (walkCycle + 0.1) % (2 * Math.PI);
            
            // Update leg angles based on walk cycle
            double leftLegSwing = Math.sin(walkCycle) * 30;
            double rightLegSwing = Math.sin(walkCycle + Math.PI) * 30;
            
            leftHipAngle = 180 + leftLegSwing;
            rightHipAngle = 180 + rightLegSwing;
            leftKneeAngle = 180 + (Math.sin(walkCycle * 2) * 30);
            rightKneeAngle = 180 + (Math.sin(walkCycle * 2 + Math.PI) * 30);
            
            // Arm swing (opposite to legs)
            leftShoulderAngle = -rightLegSwing * 0.7;
            rightShoulderAngle = -leftLegSwing * 0.7;
            leftElbowAngle = Math.abs(Math.sin(walkCycle * 2)) * 30;
            rightElbowAngle = Math.abs(Math.sin(walkCycle * 2 + Math.PI)) * 30;
        } else {
            // Reset to neutral stance when not moving
            leftHipAngle = 180;
            rightHipAngle = 180;
            leftKneeAngle = 180;
            rightKneeAngle = 180;
            leftShoulderAngle = 0;
            rightShoulderAngle = 0;
            leftElbowAngle = 0;
            rightElbowAngle = 0;
        }
        
        // Update crouch state
        if (isCrouching) {
            crouchProgress = Math.min(1.0, crouchProgress + 0.1);
        } else {
            crouchProgress = Math.max(0.0, crouchProgress - 0.1);
        }
        
        // Apply crouch pose
        if (crouchProgress > 0) {
            // Interpolate between standing and crouching poses
            double t = easeInOutQuad(crouchProgress);
            
            // Torso leans forward when crouching
            torsoAngle = lerp(0, 20, t);
            
            // Legs bend
            leftHipAngle = lerp(leftHipAngle, 100, t);
            rightHipAngle = lerp(rightHipAngle, 100, t);
            leftKneeAngle = lerp(leftKneeAngle, 100, t);
            rightKneeAngle = lerp(rightKneeAngle, 100, t);
            
            // Ankles flex slightly
            leftAnkleAngle = lerp(90, 75, t);
            rightAnkleAngle = lerp(90, 75, t);
            
            // Head tilts forward slightly
            headAngle = lerp(0, 15, t);
            
            // Arms come forward for balance
            leftShoulderAngle = lerp(leftShoulderAngle, 30, t);
            rightShoulderAngle = lerp(rightShoulderAngle, 30, t);
            leftElbowAngle = lerp(leftElbowAngle, 90, t);
            rightElbowAngle = lerp(rightElbowAngle, 90, t);
        }
        
        calculatePositions();
    }
    
    private void calculatePositions() {
        // Clear previous positions
        resetPositions();
        
        // Start from feet (ground up)
        leftFoot.setLocation(x - 10, GROUND_Y);
        rightFoot.setLocation(x + 10, GROUND_Y);
        
        // Calculate ankle positions (slightly above feet)
        leftAnkle.setLocation(
            leftFoot.getX(),
            leftFoot.getY() - 5
        );
        rightAnkle.setLocation(
            rightFoot.getX(),
            rightFoot.getY() - 5
        );
        
        // Calculate knee positions (from ankles)
        leftKnee = calculateJointPosition(
            leftAnkle,
            LOWER_LEG_LENGTH,
            Math.toRadians(180 - leftKneeAngle)
        );
        
        rightKnee = calculateJointPosition(
            rightAnkle,
            LOWER_LEG_LENGTH,
            Math.toRadians(180 - rightKneeAngle)
        );
        
        // Calculate hip positions (from knees)
        leftHip = calculateJointPosition(
            leftKnee,
            UPPER_LEG_LENGTH,
            Math.toRadians(180 - leftHipAngle)
        );
        
        rightHip = calculateJointPosition(
            rightKnee,
            UPPER_LEG_LENGTH,
            Math.toRadians(180 - rightHipAngle)
        );
        
        // Torso bottom is between hips
        torsoBottom.setLocation(
            (leftHip.getX() + rightHip.getX()) / 2,
            (leftHip.getY() + rightHip.getY()) / 2
        );
        
        // Torso top (from bottom, angled)
        torsoTop = calculateJointPosition(
            torsoBottom,
            TORSO_LENGTH,
            Math.toRadians(270 - torsoAngle)
        );
        
        // Shoulder positions (slightly wider than torso)
        double shoulderWidth = TORSO_LENGTH * 0.6;
        leftShoulderPos.setLocation(
            torsoTop.getX() - shoulderWidth/2 * Math.cos(Math.toRadians(torsoAngle)),
            torsoTop.getY() - shoulderWidth/2 * Math.sin(Math.toRadians(torsoAngle))
        );
        
        rightShoulderPos.setLocation(
            torsoTop.getX() + shoulderWidth/2 * Math.cos(Math.toRadians(torsoAngle)),
            torsoTop.getY() + shoulderWidth/2 * Math.sin(Math.toRadians(torsoAngle))
        );
        
        // Neck position (slightly in front of torso)
        neckPos.setLocation(
            torsoTop.getX(),
            torsoTop.getY() - 5
        );
        
        // Head position (from neck)
        headPos = calculateJointPosition(
            neckPos,
            HEAD_SIZE/2,
            Math.toRadians(270 - headAngle)
        );
        
        // Calculate arm positions
        // Left arm
        leftElbow = calculateJointPosition(
            leftShoulderPos,
            UPPER_ARM_LENGTH,
            Math.toRadians(270 - leftShoulderAngle)
        );
        
        leftWrist = calculateJointPosition(
            leftElbow,
            LOWER_ARM_LENGTH,
            Math.toRadians(270 - leftElbowAngle)
        );
        
        leftHand = calculateJointPosition(
            leftWrist,
            HAND_SIZE/2,
            Math.toRadians(270)
        );
        
        // Right arm
        rightElbow = calculateJointPosition(
            rightShoulderPos,
            UPPER_ARM_LENGTH,
            Math.toRadians(270 - rightShoulderAngle)
        );
        
        rightWrist = calculateJointPosition(
            rightElbow,
            LOWER_ARM_LENGTH,
            Math.toRadians(270 - rightElbowAngle)
        );
        
        rightHand = calculateJointPosition(
            rightWrist,
            HAND_SIZE/2,
            Math.toRadians(270)
        );
    }
    
    private Point2D.Double calculateJointPosition(Point2D from, double length, double angleRad) {
        double x = from.getX() + length * Math.cos(angleRad);
        double y = from.getY() + length * Math.sin(angleRad);
        return new Point2D.Double(x, y);
    }
    
    private void resetPositions() {
        headPos.setLocation(0, 0);
        neckPos.setLocation(0, 0);
        leftShoulderPos.setLocation(0, 0);
        rightShoulderPos.setLocation(0, 0);
        torsoTop.setLocation(0, 0);
        torsoBottom.setLocation(0, 0);
        leftHip.setLocation(0, 0);
        rightHip.setLocation(0, 0);
        leftKnee.setLocation(0, 0);
        rightKnee.setLocation(0, 0);
        leftAnkle.setLocation(0, 0);
        rightAnkle.setLocation(0, 0);
        leftFoot.setLocation(0, 0);
        rightFoot.setLocation(0, 0);
        leftElbow.setLocation(0, 0);
        rightElbow.setLocation(0, 0);
        leftWrist.setLocation(0, 0);
        rightWrist.setLocation(0, 0);
        leftHand.setLocation(0, 0);
        rightHand.setLocation(0, 0);
    }
    
    // Helper methods for animation
    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
    
    private double easeInOutQuad(double t) {
        return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
    }
    
    // Getters for rendering
    public Point2D.Double getHeadPos() { return headPos; }
    public Point2D.Double getNeckPos() { return neckPos; }
    public Point2D.Double getLeftShoulderPos() { return leftShoulderPos; }
    public Point2D.Double getRightShoulderPos() { return rightShoulderPos; }
    public Point2D.Double getTorsoTop() { return torsoTop; }
    public Point2D.Double getTorsoBottom() { return torsoBottom; }
    public Point2D.Double getLeftHip() { return leftHip; }
    public Point2D.Double getRightHip() { return rightHip; }
    public Point2D.Double getLeftKnee() { return leftKnee; }
    public Point2D.Double getRightKnee() { return rightKnee; }
    public Point2D.Double getLeftAnkle() { return leftAnkle; }
    public Point2D.Double getRightAnkle() { return rightAnkle; }
    public Point2D.Double getLeftFoot() { return leftFoot; }
    public Point2D.Double getRightFoot() { return rightFoot; }
    public Point2D.Double getLeftElbow() { return leftElbow; }
    public Point2D.Double getRightElbow() { return rightElbow; }
    public Point2D.Double getLeftWrist() { return leftWrist; }
    public Point2D.Double getRightWrist() { return rightWrist; }
    public Point2D.Double getLeftHand() { return leftHand; }
    public Point2D.Double getRightHand() { return rightHand; }
    public boolean isCrouching() { return isCrouching; }
    public double getCrouchProgress() { return crouchProgress; }
}

