package miniroyale;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginFrame() {
        setTitle("MiniRoyale - Login");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Military gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(26, 26, 26), 
                                                     0, getHeight(), new Color(45, 45, 45));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);
        
        // Title
        JLabel titleLabel = new JLabel("MINIROYALE");
        titleLabel.setFont(new Font("Arial Black", Font.BOLD, 36));
        titleLabel.setForeground(new Color(0, 255, 65));
        titleLabel.setBounds(120, 30, 300, 50);
        mainPanel.add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Tactical Combat Arena");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setBounds(170, 75, 200, 20);
        mainPanel.add(subtitleLabel);
        
        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setBounds(80, 130, 100, 25);
        mainPanel.add(userLabel);
        
        usernameField = new JTextField();
        usernameField.setBounds(80, 160, 340, 35);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(usernameField);
        
        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setBounds(80, 210, 100, 25);
        mainPanel.add(passLabel);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(80, 240, 340, 35);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(passwordField);
        
        // Login button
        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBounds(80, 300, 160, 40);
        loginBtn.setBackground(new Color(0, 255, 65));
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 16));
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(e -> handleLogin());
        mainPanel.add(loginBtn);
        
        // Register button
        JButton registerBtn = new JButton("REGISTER");
        registerBtn.setBounds(260, 300, 160, 40);
        registerBtn.setBackground(new Color(255, 107, 0));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Arial", Font.BOLD, 16));
        registerBtn.setFocusPainted(false);
        registerBtn.addActionListener(e -> handleRegister());
        mainPanel.add(registerBtn);
        
        add(mainPanel);
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (FileHandler.authenticate(username, password)) {
            User user = FileHandler.findUser(username);
            dispose();
            new GameFrame(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (FileHandler.registerUser(username, password)) {
            JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            passwordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
