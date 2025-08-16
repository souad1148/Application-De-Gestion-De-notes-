package app2;

import java.util.HashMap;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;



public class AuthentificationManager {
	
	private static AuthentificationManager instance;
    private Map<String, User> users = new HashMap<>();
    private User currentUser;
    private static final String USERS_FILE = "users.json";
    private Gson gson = new Gson();
    
    
    private AuthentificationManager() {
        // Charger users depuis fichier JSON
        loadUsersFromFile();
        
        // Si fichier vide ou inexistant, on initialise les utilisateurs de base
        if (users.isEmpty()) {
            users.put("prof", new User("prof", "pass", "professeur"));
            users.put("etudiant", new User("etudiant", "pass", "etudiant"));
            users.put("coord", new User("coord", "pass", "coordonnateur"));
            users.put("admin", new User("admin", "admin", "admin"));
            saveUsersToFile(); // Sauvegarder initial users
        }
    }

    public static synchronized AuthentificationManager getInstance() {
        if (instance == null) {
            instance = new AuthentificationManager();
        }
        return instance;
    }
    public boolean login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            return true;
        }
        return false;
    }
    
    public boolean register(String username, String password, String role) {
        if (users.containsKey(username)) {
            return false; // L'utilisateur existe déjà
        }
        users.put(username, new User(username, password, role));
        saveUsersToFile();
        return true;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    private void saveUsersToFile() {
        try (Writer writer = new FileWriter(USERS_FILE)) {
            gson.toJson(users, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    
    private void loadUsersFromFile() {
        try (Reader reader = new FileReader(USERS_FILE)) {
            Type userMapType = new TypeToken<Map<String, User>>(){}.getType();
            users = gson.fromJson(reader, userMapType);
            if (users == null) {
                users = new HashMap<>();
            }
        } catch (FileNotFoundException e) {
            // fichier n'existe pas, ça arrive au premier lancement
            users = new HashMap<>();
        } catch (IOException e) {
            e.printStackTrace();
            users = new HashMap<>();
        }
    }

    public static class User {
        private String username;
        private String password;
        private String role;

        public User(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }

        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getRole() { return role; }
    }

}
