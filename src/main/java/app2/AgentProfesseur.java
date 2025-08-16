package app2;


import app2.AuthentificationManager.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.util.ArrayList;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.SwingConstants;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class AgentProfesseur extends Agent {
    private GestionnaireNotes gestionnaire;
    private JFrame frame;
    private JTextField etudiantField, matiereField, noteField;
    private JTextArea logArea;
    private JButton ajouterBtn, modifierBtn, supprimerBtn, consulterBtn;
    private JFrame tableauFrame;

    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color DARK_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_COLOR = new Color(236, 240, 241);
    private static final Color TEXT_COLOR = new Color(47, 54, 64);
    private static final Color SECONDARY_COLOR = new Color(155, 89, 182);

    @Override
    protected void setup() {
        gestionnaire = GestionnaireNotes.getInstance();

        SwingUtilities.invokeLater(() -> {
            initializeGUI();
        });

        // Comportement pour recevoir les messages
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    logMessage("📨 Message reçu: " + msg.getContent());
                }
                block();
            }
        });

        System.out.println("👨‍🏫 Agent Professeur " + getLocalName() + " est prêt.");
    }

    private void initializeGUI() {
        frame = new JFrame("👨‍🏫 Agent Professeur - Gestion des Notes");
        frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(LIGHT_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
     // Authentification
        LoginDialog loginDialog = new LoginDialog(null);
        loginDialog.setVisible(true);
        
        if (!loginDialog.isAuthenticated()) {
            doDelete(); // Terminer l'agent si non authentifié
            return;
        }
        
        
        // Vérification du rôle
        User user = AuthentificationManager.getInstance().getCurrentUser();
        String requiredRole = "professeur"; // Changer selon l'agent
        
        if (!user.getRole().equals(requiredRole)) {
            JOptionPane.showMessageDialog(frame, 
                "Accès refusé: Vous n'avez pas les droits nécessaires", 
                "Erreur d'autorisation", 
                JOptionPane.ERROR_MESSAGE);
            doDelete();
            return;
        }

        // Header
        JPanel headerPanel = createHeaderPanel();

        // Formulaire principal
        JPanel formPanel = createFormPanel();

        // Panel des boutons
        JPanel buttonPanel = createButtonPanel();

        // Zone de log
        JPanel logPanel = createLogPanel();

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(LIGHT_COLOR);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(logPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SECONDARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("👨‍🏫 Interface Professeur", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Gestion complète des notes étudiantes", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(LIGHT_COLOR);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(SECONDARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        headerPanel.add(titlePanel, BorderLayout.CENTER);
        
        // Ajouter le nom d'utilisateur
        User user = AuthentificationManager.getInstance().getCurrentUser();
        JLabel userLabel = new JLabel("👤 " + user.getUsername(), SwingConstants.RIGHT);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);
        
        headerPanel.add(userLabel, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Nom de l'étudiant
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel etudiantLabel = new JLabel("👤 Nom de l'étudiant:");
        etudiantLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        etudiantLabel.setForeground(TEXT_COLOR);
        formPanel.add(etudiantLabel, gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        etudiantField = createStyledTextField();
        formPanel.add(etudiantField, gbc);

        // Matière
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JLabel matiereLabel = new JLabel("📚 Matière:");
        matiereLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        matiereLabel.setForeground(TEXT_COLOR);
        formPanel.add(matiereLabel, gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        matiereField = createStyledTextField();
        formPanel.add(matiereField, gbc);

        // Note
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JLabel noteLabel = new JLabel("📊 Note (/20):");
        noteLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        noteLabel.setForeground(TEXT_COLOR);
        formPanel.add(noteLabel, gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        noteField = createStyledTextField();
        formPanel.add(noteField, gbc);

        return formPanel;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JPanel createButtonPanel() {
    	 JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 15, 15));
    	 buttonPanel.setBackground(LIGHT_COLOR);
    	 buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
    	 
    	 
        ajouterBtn = createStyledButton("➕ Ajouter Note", SUCCESS_COLOR);
        ajouterBtn.addActionListener(e -> ajouterNote());

        modifierBtn = createStyledButton("✏️ Modifier Note", WARNING_COLOR);
        modifierBtn.addActionListener(e -> modifierNote());

        supprimerBtn = createStyledButton("🗑️ Supprimer Note", DANGER_COLOR);
        supprimerBtn.addActionListener(e -> supprimerNote());

        consulterBtn = createStyledButton("👁️ Consulter Notes", PRIMARY_COLOR);
        consulterBtn.addActionListener(e -> consulterNotes());
        
        
        // Ajouter ce nouveau bouton
        JButton mesNotesBtn = createStyledButton("📋 Mes Notes", SECONDARY_COLOR);
        mesNotesBtn.addActionListener(e -> afficherMesNotes());

        // Bouton pour fermer la fenêtre
        JButton fermerBtn = createStyledButton("❌ Fermer", DANGER_COLOR);
        fermerBtn.addActionListener(e -> {
            if (frame != null) frame.dispose();
            if (tableauFrame != null) tableauFrame.dispose();
        });

        buttonPanel.add(ajouterBtn);
        buttonPanel.add(modifierBtn);
        buttonPanel.add(supprimerBtn);
        buttonPanel.add(consulterBtn);
        buttonPanel.add(mesNotesBtn);
        buttonPanel.add(fermerBtn);

        return buttonPanel;
    }
    
    
 // Corriger la méthode afficherMesNotes()
    private void afficherMesNotes() {
        String professeur = getLocalName();
        List<GestionnaireNotes.Note> toutesNotes = new ArrayList<>();
        
        gestionnaire.obtenirTousEtudiants().forEach(etudiant -> {
            List<GestionnaireNotes.Note> notesEtudiant = gestionnaire.obtenirNotes(etudiant)
                .stream()
                .filter(note -> note.getProfesseur().equals(professeur))
                .collect(Collectors.toList());
            toutesNotes.addAll(notesEtudiant);
        });

        if (toutesNotes.isEmpty()) {
            showInfo("ℹ️ Vous n'avez attribué aucune note.");
            return; // Retirer le return avec valeur
        }

        String[] entetes = {"Étudiant", "Matière", "Note", "Date"};
        DefaultTableModel model = new DefaultTableModel(entetes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Remplir le modèle
        for (GestionnaireNotes.Note note : toutesNotes) {
            model.addRow(new Object[]{
                note.getEtudiant(),
                note.getMatiere(),
                note.getValeur(),
                note.getDate()
            });
        }

        // Créer et afficher le tableau
        JTable tableau = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(tableau);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        if (tableauFrame != null) {
            tableauFrame.dispose();
        }
        tableauFrame = new JFrame("📋 Mes Notes Attribuées");
        tableauFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        tableauFrame.add(scrollPane);
        tableauFrame.pack();
        tableauFrame.setLocationRelativeTo(frame);
        tableauFrame.setVisible(true);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(180, 50));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
			public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            @Override
			public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private JPanel createLogPanel() {
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(DARK_COLOR, 2),
            "📝 Journal des Actions",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            DARK_COLOR
        ));

        logArea = new JTextArea(8, 0);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(248, 249, 250));
        logArea.setForeground(TEXT_COLOR);
        logArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        logPanel.add(scrollPane, BorderLayout.CENTER);
        return logPanel;
    }
    
    
    public void envoyerNotificationCoordonnateur(String type, String contenu) {
        try {
            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("coordonnateur", AID.ISLOCALNAME));
            msg.setContent(type + ":" + contenu);
            msg.setLanguage("francais");
            msg.setOntology("gestion-notes");
            send(msg);
        } catch (Exception e) {
            logMessage("❌ Erreur envoi notification coordonnateur: " + e.getMessage());
        }
    }

    private void ajouterNote() {
        try {
            String etudiant = etudiantField.getText().trim();
            String matiere = matiereField.getText().trim();
            String noteText = noteField.getText().trim();

            if (etudiant.isEmpty() || matiere.isEmpty() || noteText.isEmpty()) {
                showError("⚠️ Veuillez remplir tous les champs.");
                return;
            }

            double note = Double.parseDouble(noteText);
            if (note < 0 || note > 20) {
                showError("⚠️ La note doit être entre 0 et 20.");
                return;
            }

            gestionnaire.ajouterNote(etudiant, matiere, note, getLocalName());
            showSuccess("✅ Note ajoutée avec succès!");
            logMessage("➕ Note ajoutée: " + etudiant + " - " + matiere + " - " + note + "/20");

            // Notification au coordonnateur
            envoyerNotificationCoordonnateur("NOUVELLE_NOTE",
                etudiant + ";" + matiere + ";" + note);

            // Alerte si note faible
            if (note < 10) {
                envoyerAlerteEtudiant(etudiant,
                    "🔴 Note faible en " + matiere + ": " + note + "/20");
                logMessage("🚨 Alerte envoyée pour note faible");
            }

            clearFields();

        } catch (NumberFormatException ex) {
            showError("⚠️ Format de note invalide. Utilisez un nombre décimal.");
        } catch (IllegalArgumentException ex) {
            showError("⚠️ " + ex.getMessage());
        } catch (Exception ex) {
            showError("❌ Erreur: " + ex.getMessage());
        }
    }

    private void modifierNote() {
        try {
            String etudiant = etudiantField.getText().trim();
            String matiere = matiereField.getText().trim();
            String noteText = noteField.getText().trim();

            if (etudiant.isEmpty() || matiere.isEmpty() || noteText.isEmpty()) {
                showError("⚠️ Veuillez remplir tous les champs.");
                return;
            }

            double nouvelleNote = Double.parseDouble(noteText);
            if (nouvelleNote < 0 || nouvelleNote > 20) {
                showError("⚠️ La note doit être entre 0 et 20.");
                return;
            }

            if (gestionnaire.modifierNote(etudiant, matiere, nouvelleNote)) {
                showSuccess("✅ Note modifiée avec succès!");
                logMessage("✏️ Note modifiée: " + etudiant + " - " + matiere + " - " + nouvelleNote + "/20");

                envoyerNotificationCoordonnateur("MODIFICATION_NOTE",
                    etudiant + ";" + matiere + ";" + nouvelleNote);

                clearFields();
            } else {
                showError("❌ Note non trouvée pour cet étudiant dans cette matière.");
            }

        } catch (NumberFormatException ex) {
            showError("⚠️ Format de note invalide.");
        } catch (Exception ex) {
            showError("❌ Erreur: " + ex.getMessage());
        }
    }

    private void supprimerNote() {
        try {
            String etudiant = etudiantField.getText().trim();
            String matiere = matiereField.getText().trim();

            if (etudiant.isEmpty() || matiere.isEmpty()) {
                showError("⚠️ Veuillez saisir le nom de l'étudiant et la matière.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(frame,
                "Êtes-vous sûr de vouloir supprimer la note de " + etudiant + " en " + matiere + "?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                if (gestionnaire.supprimerNote(etudiant, matiere)) {
                    showSuccess("✅ Note supprimée avec succès!");
                    logMessage("🗑️ Note supprimée: " + etudiant + " - " + matiere);

                    envoyerNotificationCoordonnateur("SUPPRESSION_NOTE",
                        etudiant + ";" + matiere);

                    clearFields();
                } else {
                    showError("❌ Note non trouvée pour cet étudiant dans cette matière.");
                }
            }

        } catch (Exception ex) {
            showError("❌ Erreur: " + ex.getMessage());
        }
    }

    private void consulterNotes() {
        String etudiant = etudiantField.getText().trim();
        if (etudiant.isEmpty()) {
            showError("⚠️ Veuillez saisir le nom de l'étudiant.");
            return;
        }

        List<GestionnaireNotes.Note> notes = gestionnaire.obtenirNotes(etudiant);
        if (notes.isEmpty()) {
            showInfo("ℹ️ Aucune note trouvée pour " + etudiant);
            return;
        }

        String[] colonnes = {"Matière", "Note"};
        Object[][] donnees = new Object[notes.size()][2];
        for (int i = 0; i < notes.size(); i++) {
            GestionnaireNotes.Note note = notes.get(i);
            donnees[i][0] = note.getMatiere();    // Assure-toi que cette méthode existe
            donnees[i][1] = note.getValeur();     // Assure-toi que cette méthode existe
        }

        JTable table = new JTable(donnees, colonnes);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);

        // Import à ajouter en haut :
        // import javax.swing.table.DefaultTableCellRenderer;
        // import javax.swing.SwingConstants;
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(450, 250));

        double moyenne = gestionnaire.calculerMoyenne(etudiant);
        String couleurMoyenne = moyenne >= 16 ? "🟢" : moyenne >= 14 ? "🟡" : moyenne >= 10 ? "🟠" : "🔴";
        String messageMoyenne = String.format("\n%s Moyenne générale: %.2f/20", couleurMoyenne, moyenne);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(scrollPane, BorderLayout.CENTER);

        JLabel moyenneLabel = new JLabel(messageMoyenne);
        moyenneLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        moyenneLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(moyenneLabel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(frame, panel,
            "📊 Notes de " + etudiant, JOptionPane.INFORMATION_MESSAGE);

        logMessage("👁️ Consultation des notes de " + etudiant);
    }


    private void envoyerAlerteEtudiant(String etudiant, String message) {
        try {
            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("etudiant", AID.ISLOCALNAME));
            msg.setContent("ALERTE:" + etudiant + ":" + message);
            msg.setLanguage("francais");
            msg.setOntology("gestion-notes");
            send(msg);
        } catch (Exception e) {
            logMessage("❌ Erreur envoi alerte étudiant: " + e.getMessage());
        }
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(frame, message, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(frame, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearFields() {
        etudiantField.setText("");
        matiereField.setText("");
        noteField.setText("");
    }

    private void logMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    @Override
    protected void takeDown() {
        if (frame != null) {
            frame.dispose();
        }
        System.out.println("👨‍🏫 Agent Professeur " + getLocalName() + " terminé.");
    }
}