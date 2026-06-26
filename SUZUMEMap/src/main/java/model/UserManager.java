package model;

import java.io.*;
import java.util.*;

public class UserManager {
    private static final String USER_FILE = "users.dat";
    private Map<String, User> users = new HashMap<>();
    
    public UserManager() {
        loadUsers();
    }
    
    public boolean register(String username, String password) {
        if (users.containsKey(username)) return false;
        users.put(username, new User(username, password));
        saveUsers();
        return true;
    }
    
    public User login(String username, String password) {
        User u = users.get(username);
        if (u != null && u.password.equals(password)) {
            return u;
        }
        return null;
    }
    
    public void updateStats(String username, boolean win) {
        User u = users.get(username);
        if (u != null) {
            if (win) u.wins++;
            else u.losses++;
            saveUsers();
        }
    }
    
    public Collection<User> getAllUsers() {
        return users.values();
    }
    
    @SuppressWarnings("unchecked")
    private void loadUsers() {
        File f = new File(USER_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            users = (Map<String, User>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static class User implements Serializable {
        public String username;
        public String password;
        public int wins;
        public int losses;
        
        public User(String username, String password) {
            this.username = username;
            this.password = password;
            this.wins = 0;
            this.losses = 0;
        }
        
        public double getWinRate() {
            if (wins + losses == 0) return 0;
            return (double) wins / (wins + losses);
        }
    }
}