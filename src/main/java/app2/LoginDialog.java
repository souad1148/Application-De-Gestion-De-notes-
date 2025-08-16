package app2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;

public class LoginDialog extends JDialog {
	
	private JTextField usernameField;
    private JPasswordField passwordField;
    private boolean authenticated = false;
    private JButton registerButton;

    public LoginDialog(JFrame parent) {
        super(parent, "Authentification", true);
        setSize(350, 200);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        
        registerButton = new JButton("S'enregistrer");
        registerButton.addActionListener(e -> openRegisterDialog());

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        
        // Création d'un panel pour les boutons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        
        
        formPanel.add(buttonPanel);
        
        formPanel.add(new JLabel("Nom d'utilisateur:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);
        
        formPanel.add(new JLabel("Mot de passe:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);
        
        JButton loginButton = new JButton("Connexion");
        loginButton.addActionListener(e -> authenticate());
        
        
        JButton cancelButton = new JButton("Annuler");
        cancelButton.addActionListener(e -> dispose());
        

        
        
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(registerButton);
        
        // Ajout des panels dans le JDialog
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    
    

    private void openRegisterDialog() {
        RegisterDialog registerDialog = new RegisterDialog(this);
        registerDialog.setVisible(true);
    }

    private void authenticate() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (AuthentificationManager.getInstance().login(username, password)) {
            authenticated = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Identifiants incorrects", 
                "Erreur d'authentification", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

}
