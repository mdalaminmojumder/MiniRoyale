package miniroyale;

import java.io.*;
import java.util.*;

/**
 * Handles file I/O for user data persistence
 */
public class FileHandler {
    private static final String USERS_FILE = "users.dat";
    
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        
        if (!file.exists()) {
            return users;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                User user = User.fromFileString(line);
                if (user != null) {
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        
        return users;
    }
    
    public static void saveUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                writer.println(user.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }
    
    public static User findUser(String username) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
    
    public static boolean authenticate(String username, String password) {
        User user = findUser(username);
        return user != null && user.getPassword().equals(password);
    }
    
    public static boolean registerUser(String username, String password) {
        if (findUser(username) != null) {
            return false; // Username already exists
        }
        
        List<User> users = loadUsers();
        users.add(new User(username, password));
        saveUsers(users);
        return true;
    }
    
    public static void updateUser(User user) {
        List<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(user.getUsername())) {
                users.set(i, user);
                break;
            }
        }
        saveUsers(users);
    }
}
