package app2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private boolean registered = false;

    public RegisterDialog(JDialog parent) {
        super(parent, "Création de compte", true);
        setSize(400, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        formPanel.add(new JLabel("Nom d'utilisateur:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Mot de passe:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Confirmer mot de passe:"));
        confirmPasswordField = new JPasswordField();
        formPanel.add(confirmPasswordField);

        formPanel.add(new JLabel("Rôle:"));
        String[] roles = {"etudiant", "professeur", "coordonnateur", "admin"};
        roleComboBox = new JComboBox<>(roles);
        formPanel.add(roleComboBox);

        JButton registerButton = new JButton("Créer le compte");
        registerButton.addActionListener(e -> register());
        formPanel.add(registerButton);

        JButton cancelButton = new JButton("Annuler");
        cancelButton.addActionListener(e -> dispose());
        formPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Tous les champs sont obligatoires", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Les mots de passe ne correspondent pas", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (AuthentificationManager.getInstance().register(username, password, role)) {
            JOptionPane.showMessageDialog(this, 
                "Compte créé avec succès!", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
            registered = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Ce nom d'utilisateur est déjà pris", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isRegistered() {
        return registered;
    }
}