package app2;


import app2.AuthentificationManager.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;



import java.awt.*;
import java.awt.event.*;
import java.util.List;
import jade.core.AID;


public class AgentEtudiant extends Agent {

    private GestionnaireNotes gestionnaire;
    private JFrame frame;

    private JTextField etudiantField;
    private JTable notesTable;
    private DefaultTableModel notesTableModel;

    private DefaultListModel<String> alertesListModel;
    private JList<String> alertesList;
    private String etudiant;

    private JButton consulterBtn, rafraichirBtn, viderAlertesBtn;

    private static final Color PRIMARY_COLOR = new Color(39, 174, 96);
    private static final Color SECONDARY_COLOR = new Color(155, 89, 182);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color LIGHT_COLOR = new Color(236, 240, 241);
    private static final Color TEXT_COLOR = new Color(47, 54, 64);

    @Override
    protected void setup() {
        gestionnaire = GestionnaireNotes.getInstance();

        SwingUtilities.invokeLater(() -> {
            initializeGUI();
        });

        addBehaviour(new jade.core.behaviours.CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    traiterMessage(msg);
                }
                block();
            }
        });

        System.out.println("🎓 Agent Étudiant " + getLocalName() + " prêt.");
    }

    private void initializeGUI() {
        frame = new JFrame("🎓 Agent Étudiant - Consultation des Notes");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(LIGHT_COLOR);
        frame.setLayout(new BorderLayout(15, 15));
        frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        // Initialisation CRITIQUE du modèle de liste pour les alertes
        alertesListModel = new DefaultListModel<>();
        alertesListModel.addElement("ℹ️ Aucune alerte pour le moment.");

        // Authentification - Déplacé avant les composants GUI
        LoginDialog loginDialog = new LoginDialog(null);
        loginDialog.setVisible(true);
        
        if (!loginDialog.isAuthenticated()) {
            doDelete();
            return;
        }
        
        // Vérification du rôle
        User user = AuthentificationManager.getInstance().getCurrentUser();

        String requiredRole = "etudiant";
        
        if (!user.getRole().equals(requiredRole)) {
            JOptionPane.showMessageDialog(frame, 
                "Accès refusé: Vous n'avez pas les droits nécessaires", 
                "Erreur d'autorisation", 
                JOptionPane.ERROR_MESSAGE);
            doDelete();
            return;
        }
        etudiant = user.getUsername();

        // Header
        JLabel header = new JLabel("🎓 Interface Étudiant", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.setForeground(SECONDARY_COLOR);
        frame.add(header, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(10,10));
        centerPanel.setBackground(LIGHT_COLOR);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(LIGHT_COLOR);
        JLabel etuLabel = new JLabel("👤 Votre nom:");
        etuLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        etuLabel.setForeground(TEXT_COLOR);

        etudiantField = new JTextField(20);
        etudiantField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        etudiantField.setText(user.getUsername());  // Pré-remplir avec l'utilisateur
        etudiantField.setEditable(false);  // Empêcher l'édition

        consulterBtn = new JButton("📊 Consulter mes notes");
        consulterBtn.setBackground(SECONDARY_COLOR);
        consulterBtn.setForeground(Color.WHITE);
        consulterBtn.setFocusPainted(false);
        consulterBtn.addActionListener(e -> consulterNotes());

        rafraichirBtn = new JButton("🔄 Rafraîchir");
        rafraichirBtn.setBackground(SECONDARY_COLOR.darker());
        rafraichirBtn.setForeground(Color.WHITE);
        rafraichirBtn.setFocusPainted(false);
        rafraichirBtn.addActionListener(e -> rafraichirAffichage());

        searchPanel.add(etuLabel);
        searchPanel.add(etudiantField);
        searchPanel.add(consulterBtn);
        searchPanel.add(rafraichirBtn);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // Notes table
        String[] colonnes = {"Matière", "Note", "Professeur", "Date"};
        notesTableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        notesTable = new JTable(notesTableModel);
        // ... (configuration du tableau inchangée)
     // Configuration COMPLÈTE de la table
        notesTable = new JTable(notesTableModel);
        notesTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        notesTable.setRowHeight(28);
        notesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        notesTable.getTableHeader().setBackground(SECONDARY_COLOR);
        notesTable.getTableHeader().setForeground(Color.WHITE);
        notesTable.setSelectionBackground(PRIMARY_COLOR);
        notesTable.setGridColor(LIGHT_COLOR);
        notesTable.setFillsViewportHeight(true);
        notesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane notesScroll = new JScrollPane(notesTable);
        notesScroll.setPreferredSize(new Dimension(0, 300));
        centerPanel.add(notesScroll, BorderLayout.CENTER);

        // Alertes panel
        JPanel alertesPanel = new JPanel(new BorderLayout(5,5));
        alertesPanel.setBackground(LIGHT_COLOR);
        alertesPanel.setBorder(BorderFactory.createTitledBorder("🔔 Alertes & Notifications"));

        alertesList = new JList<String>(alertesListModel) {
            @Override
            public boolean isCellEditable(int index) {
                return false;
            }
        };
        
        // APPLICATION du renderer personnalisé
        alertesList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, 
                    boolean isSelected, boolean cellHasFocus) {
                
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                
                if (isSelected) {
                    label.setBackground(new Color(230, 240, 255));
                    label.setForeground(Color.DARK_GRAY);
                } else {
                    if (value.toString().contains("#E74C3C")) {
                        label.setBackground(new Color(255, 235, 238));
                    } else if (value.toString().contains("#F39C12")) {
                        label.setBackground(new Color(255, 250, 230));
                    } else {
                        label.setBackground(new Color(235, 245, 255));
                    }
                }
                
                return label;
            }
        });
        
        // ... (renderer personnalisé inchangé)
        alertesPanel.add(new JScrollPane(alertesList), BorderLayout.CENTER);

        
        // Configuration COMPLÈTE du bouton
        viderAlertesBtn = new JButton("🗑️ Vider les alertes");
        viderAlertesBtn.setBackground(DANGER_COLOR);
        viderAlertesBtn.setForeground(Color.WHITE);
        viderAlertesBtn.setFocusPainted(false);
        viderAlertesBtn.addActionListener(e -> {
            alertesListModel.clear();
            alertesListModel.addElement("ℹ️ Aucune alerte pour le moment.");
            showInfo("✅ Alertes vidées.");
        });

        alertesPanel.add(viderAlertesBtn, BorderLayout.SOUTH);

        centerPanel.add(alertesPanel, BorderLayout.SOUTH);
        frame.add(centerPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SECONDARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("🎓 Interface Étudiant", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Consultation de vos notes et alertes académiques", SwingConstants.CENTER);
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
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
       
        
        headerPanel.add(userLabel, BorderLayout.EAST);
        return headerPanel;
    }

    private void consulterNotes() {
        String etudiant = etudiantField.getText().trim();
        if (etudiant.isEmpty()) {
            showError("⚠️ Veuillez saisir votre nom.");
            return;
        }

        List<GestionnaireNotes.Note> notes = gestionnaire.obtenirNotes(etudiant);

        notesTableModel.setRowCount(0);  // reset tableau

        if (notes.isEmpty()) {
            showInfo("ℹ️ Aucune note trouvée pour " + etudiant + ".");
            return;
        }

        for (GestionnaireNotes.Note note : notes) {
            String matiere = note.getMatiere();
            String prof = note.getProfesseur();
            String date = note.getDate().substring(0, 10);
            double valeur = note.getValeur();

            notesTableModel.addRow(new Object[]{matiere, String.format("%.2f/20", valeur), prof, date});
        }

        // Affiche moyenne dans popup par exemple
        double moyenneGenerale = gestionnaire.calculerMoyenne(etudiant);
        String messageMoyenne = String.format("Votre moyenne générale est : %.2f / 20", moyenneGenerale);
        JOptionPane.showMessageDialog(frame, messageMoyenne, "Moyenne Générale", JOptionPane.INFORMATION_MESSAGE);

        // Log
        System.out.println("[AgentEtudiant] Consultation notes de " + etudiant);
    }

    private void rafraichirAffichage() {
        if (!etudiantField.getText().trim().isEmpty()) {
            consulterNotes();
        } else {
            notesTableModel.setRowCount(0);
            showInfo("👋 Entrez votre nom et cliquez sur 'Consulter mes notes' pour voir vos résultats.");
        }
    }

    private void traiterMessage(ACLMessage msg) {
        String contenu = msg.getContent();
        if (contenu.startsWith("ALERTE:")) {
            String[] parts = contenu.split(":", 3);
            if (parts.length == 3) {
                String etudiantAlerte = parts[1];
                String message = parts[2];
                
                // Vérification par rapport à la variable etudiant
                if (etudiantAlerte.equals(etudiant)) {
                    SwingUtilities.invokeLater(() -> {
                        if (alertesListModel.isEmpty() || 
                            (alertesListModel.size() == 1 && 
                             alertesListModel.get(0).contains("ℹ️"))) {
                            alertesListModel.clear();
                        }
                        
                        String timestamp = java.time.LocalTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
                        
                        String formattedMsg = String.format(
                            "<html><b>[%s]</b> %s</html>", 
                            timestamp, 
                            message.replace("🔴", "<font color='#E74C3C'>⬤</font>")
                                   .replace("🟠", "<font color='#F39C12'>⬤</font>")
                                   .replace("🟢", "<font color='#2ECC71'>⬤</font>")
                        );
                        
                        alertesListModel.add(0, formattedMsg);
                        
                        // Notification système (sans image)
                        if (SystemTray.isSupported()) {
                            try {
                                SystemTray tray = SystemTray.getSystemTray();
                                // Créer une image vide
                                Image image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
                                TrayIcon trayIcon = new TrayIcon(image, "Alerte Académique");
                                trayIcon.setImageAutoSize(true);
                                trayIcon.displayMessage("Nouvelle Alerte", message, TrayIcon.MessageType.WARNING);
                            } catch (Exception e) {
                                System.err.println("Erreur notification système: " + e.getMessage());
                            }
                        }
                    });
                }
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void takeDown() {
        if (frame != null) frame.dispose();
        System.out.println("🎓 Agent Étudiant " + getLocalName() + " terminé.");
    }
}
