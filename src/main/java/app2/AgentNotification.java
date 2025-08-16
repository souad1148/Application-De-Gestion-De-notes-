package app2;



import app2.AuthentificationManager.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class AgentNotification extends Agent {
    private JFrame frame;
    private DefaultListModel<String> notificationsModel;
    private JList<String> notificationsList;
    private JTextArea detailArea;
    private JLabel compteurLabel, statistiquesLabel;
    private Queue<String> fileNotifications;
    private Map<String, Integer> compteurParType;
    private int total = 0;

    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(230, 126, 34);
    private static final Color SECONDARY_COLOR = new Color(155, 89, 182);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color INFO_COLOR = new Color(52, 152, 219);
    private static final Color DARK_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_COLOR = new Color(236, 240, 241);
    private static final Color TEXT_COLOR = new Color(47, 54, 64);

    @Override
    protected void setup() {
        fileNotifications = new LinkedList<>();
        compteurParType = new HashMap<>();

        SwingUtilities.invokeLater(() -> {
            initializeGUI();
        });

        // Comportement pour traiter toutes les notifications
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    traiterNotification(msg);
                }
                block();
            }
        });

        System.out.println("🔔 Agent Notification " + getLocalName() + " est prêt.");
        ajouterNotification("SYSTEM", "🚀 Centre de notifications initialisé et opérationnel.");
    }

    private void initializeGUI() {
        frame = new JFrame("🔔 Agent Notification - Centre de Messages");
        frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        frame.setSize(1100, 800);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(LIGHT_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        
     // Authentification
        LoginDialog loginDialog = new LoginDialog(null);
        loginDialog.setVisible(true);
        
        if (!loginDialog.isAuthenticated()) {
            doDelete();
            return;
        }
        
        
        loginDialog.setVisible(true);
        
        if (!loginDialog.isAuthenticated()) {
            doDelete();
            return;
        }
        
        // Vérification du rôle
        User user = AuthentificationManager.getInstance().getCurrentUser();
        String requiredRole = "admin"; // Changer selon l'agent
        
        if (!user.getRole().equals(requiredRole)) {
            JOptionPane.showMessageDialog(frame, 
                "Accès refusé: Vous n'avez pas les droits nécessaires", 
                "Erreur d'autorisation", 
                JOptionPane.ERROR_MESSAGE);
            doDelete();
            return;
        }

        // Header avec statistiques
        JPanel headerPanel = createHeaderPanel();

        // Panel principal avec split
        JSplitPane splitPane = createSplitPane();

        // Panel des contrôles
        JPanel controlPanel = createControlPanel();

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }


    private String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SECONDARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Titre principal
        JLabel titleLabel = new JLabel("🔔 Centre de Notifications", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Gestion centralisée des messages du système", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(LIGHT_COLOR);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(SECONDARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Panel des statistiques
        JPanel statsPanel = createStatsPanel();

        headerPanel.add(titlePanel, BorderLayout.CENTER);
        headerPanel.add(statsPanel, BorderLayout.SOUTH);
        
        // Ajouter le nom d'utilisateur
        User user = AuthentificationManager.getInstance().getCurrentUser();
        JLabel userLabel = new JLabel("👤 " + user.getUsername(), SwingConstants.RIGHT);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);
        
        headerPanel.add(userLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBackground(SECONDARY_COLOR);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        // Compteur total
        compteurLabel = new JLabel("📊 Total: 0", SwingConstants.CENTER);
        compteurLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        compteurLabel.setForeground(Color.WHITE);
        compteurLabel.setOpaque(true);
        compteurLabel.setBackground(new Color(0, 0, 0, 50));
        compteurLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Statistiques par type
        statistiquesLabel = new JLabel("📈 En attente...", SwingConstants.CENTER);
        statistiquesLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statistiquesLabel.setForeground(Color.WHITE);
        statistiquesLabel.setOpaque(true);
        statistiquesLabel.setBackground(new Color(0, 0, 0, 50));
        statistiquesLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Statut système
        JLabel statutLabel = new JLabel("✅ Système Actif", SwingConstants.CENTER);
        statutLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statutLabel.setForeground(Color.WHITE);
        statutLabel.setOpaque(true);
        statutLabel.setBackground(new Color(0, 0, 0, 50));
        statutLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        statsPanel.add(compteurLabel);
        statsPanel.add(statistiquesLabel);
        statsPanel.add(statutLabel);

        return statsPanel;
    }

    private JSplitPane createSplitPane() {
        // Panel de gauche - Liste des notifications
        JPanel listePanel = createListePanel();

        // Panel de droite - Détails
        JPanel detailPanel = createDetailPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listePanel, detailPanel);
        splitPane.setDividerLocation(600);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(null);

        return splitPane;
    }

    private JPanel createListePanel() {
        JPanel listePanel = new JPanel(new BorderLayout());
        listePanel.setBackground(LIGHT_COLOR);
        listePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(SECONDARY_COLOR, 2),
            "📋 File des Notifications",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            SECONDARY_COLOR
        ));

        notificationsModel = new DefaultListModel<>();
        notificationsList = new JList<>(notificationsModel);
        notificationsList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        notificationsList.setBackground(Color.WHITE);
        notificationsList.setForeground(TEXT_COLOR);
        notificationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Renderer personnalisé pour colorer les notifications
        notificationsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                String text = value.toString();
                Color bgColor = Color.WHITE;
                Color fgColor = TEXT_COLOR;

                if (text.contains("🔴") || text.contains("ERROR") || text.contains("ERREUR")) {
                    bgColor = isSelected ? DANGER_COLOR : new Color(255, 235, 235);
                } else if (text.contains("🟠") || text.contains("WARN") || text.contains("ALERTE")) {
                    bgColor = isSelected ? WARNING_COLOR : new Color(255, 248, 235);
                } else if (text.contains("🟢") || text.contains("SUCCESS") || text.contains("SUCCES")) {
                    bgColor = isSelected ? SUCCESS_COLOR : new Color(235, 255, 235);
                } else if (text.contains("🔵") || text.contains("INFO")) {
                    bgColor = isSelected ? INFO_COLOR : new Color(235, 245, 255);
                } else if (text.contains("SYSTEM")) {
                    bgColor = isSelected ? DARK_COLOR : new Color(245, 245, 245);
                }

                setBackground(bgColor);
                setForeground(isSelected ? Color.WHITE : fgColor);
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

                return this;
            }
        });

        // Listener pour afficher les détails
        notificationsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                afficherDetail();
            }
        });

        JScrollPane scrollPane = new JScrollPane(notificationsList);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());

        listePanel.add(scrollPane, BorderLayout.CENTER);

        return listePanel;
    }

    private JPanel createDetailPanel() {
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBackground(LIGHT_COLOR);
        detailPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(SECONDARY_COLOR, 2),
            "🔍 Détails de la Notification",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            SECONDARY_COLOR
        ));

        detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        detailArea.setBackground(Color.WHITE);
        detailArea.setForeground(TEXT_COLOR);
        detailArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setText("📝 Sélectionnez une notification pour voir les détails...");

        JScrollPane detailScrollPane = new JScrollPane(detailArea);
        detailScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        detailScrollPane.setBorder(BorderFactory.createLoweredBevelBorder());

        detailPanel.add(detailScrollPane, BorderLayout.CENTER);

        return detailPanel;
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(LIGHT_COLOR);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton viderBtn = createStyledButton("🗑️ Vider la File", DANGER_COLOR);
        viderBtn.addActionListener(e -> viderNotifications());

        JButton exportBtn = createStyledButton("💾 Exporter Journal", INFO_COLOR);
        exportBtn.addActionListener(e -> exporterJournal());

        JButton filtrerBtn = createStyledButton("🔍 Filtrer", WARNING_COLOR);
        filtrerBtn.addActionListener(e -> filtrerNotifications());

        JButton rafraichirBtn = createStyledButton("🔄 Rafraîchir", SUCCESS_COLOR);
        rafraichirBtn.addActionListener(e -> rafraichirAffichage());

        JButton testBtn = createStyledButton("🧪 Notification Test", SECONDARY_COLOR);
        testBtn.addActionListener(e -> genererNotificationTest());

        controlPanel.add(viderBtn);
        controlPanel.add(exportBtn);
        controlPanel.add(filtrerBtn);
        controlPanel.add(rafraichirBtn);
        controlPanel.add(testBtn);

        return controlPanel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(150, 35));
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

    private void traiterNotification(ACLMessage msg) {
        String expediteur = msg.getSender().getLocalName();
        String contenu = msg.getContent();
        String type = determinerTypeNotification(contenu);

        ajouterNotification(type, "📨 [" + expediteur.toUpperCase() + "] " + contenu);

        // Logs console pour debug
        System.out.println("🔔 Notification reçue de " + expediteur + ": " + contenu);
    }

    private String determinerTypeNotification(String contenu) {
        if (contenu.contains("ERREUR") || contenu.contains("ERROR")) {
            return "ERROR";
        } else if (contenu.contains("ALERTE") || contenu.contains("RISQUE")) {
            return "ALERT";
        } else if (contenu.contains("NOUVELLE_NOTE") || contenu.contains("SUCCESS")) {
            return "SUCCESS";
        } else if (contenu.contains("MODIFICATION") || contenu.contains("SUPPRESSION")) {
            return "CHANGE";
        } else {
            return "INFO";
        }
    }

    private void ajouterNotification(String type, String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss"));
            String icone = getIconeParType(type);

            String notificationFormatee = "[" + timestamp + "] " + icone + " " + message;

            // Ajouter au début de la liste
            notificationsModel.insertElementAt(notificationFormatee, 0);
            fileNotifications.offer(notificationFormatee);

            // Mettre à jour les compteurs
            compteurParType.put(type, compteurParType.getOrDefault(type, 0) + 1);
            total++;

            // Limiter à 1000 notifications
            while (notificationsModel.getSize() > 1000) {
                notificationsModel.removeElementAt(notificationsModel.getSize() - 1);
            }

            mettreAJourStatistiques();

            // Auto-sélection de la première notification
            if (notificationsList.getSelectedIndex() == -1) {
                notificationsList.setSelectedIndex(0);
            }
        });
    }

    private String getIconeParType(String type) {
        switch (type) {
            case "ERROR": return "🔴";
            case "ALERT": return "🟠";
            case "SUCCESS": return "🟢";
            case "CHANGE": return "🔵";
            case "SYSTEM": return "⚙️";
            default: return "ℹ️";
        }
    }

    private void mettreAJourStatistiques() {
        compteurLabel.setText("📊 Total: " + total);

        if (total > 0) {
            StringBuilder stats = new StringBuilder("📈 Types: ");
            for (Map.Entry<String, Integer> entry : compteurParType.entrySet()) {
                stats.append(entry.getKey()).append("(").append(entry.getValue()).append(") ");
            }
            statistiquesLabel.setText(stats.toString());
        } else {
            statistiquesLabel.setText("📈 Aucune notification");
        }
    }

    private void afficherDetail() {
        String selection = notificationsList.getSelectedValue();
        if (selection != null) {
            StringBuilder detail = new StringBuilder();
            detail.append("🔍 DÉTAILS DE LA NOTIFICATION\n");
            detail.append(repeatString("═", 50)).append("\n\n");

            // Extraire les informations
            String timestamp = selection.substring(1, 9);
            String contenu = selection.substring(selection.indexOf("] ") + 2);

            detail.append("🕒 Horodatage: ").append(timestamp).append("\n");
            detail.append("📝 Message complet:\n");
            detail.append("   ").append(contenu).append("\n\n");

            // Analyse du contenu
            detail.append("🔍 ANALYSE DU MESSAGE\n");
            detail.append(repeatString("-", 30)).append("\n");

            if (contenu.contains("NOUVELLE_NOTE")) {
                detail.append("📌 Type: Nouvelle note ajoutée\n");
                detail.append("🎯 Action: Ajout d'évaluation\n");
                detail.append("⚠️ Impact: Mise à jour des statistiques\n");
            } else if (contenu.contains("MODIFICATION_NOTE")) {
                detail.append("📌 Type: Modification de note\n");
                detail.append("🎯 Action: Correction d'évaluation\n");
                detail.append("⚠️ Impact: Recalcul des moyennes\n");
            } else if (contenu.contains("SUPPRESSION_NOTE")) {
                detail.append("📌 Type: Suppression de note\n");
                detail.append("🎯 Action: Retrait d'évaluation\n");
                detail.append("⚠️ Impact: Mise à jour des dossiers\n");
            } else if (contenu.contains("ALERTE")) {
                detail.append("📌 Type: Alerte académique\n");
                detail.append("🎯 Action: Notification d'urgence\n");
                detail.append("⚠️ Impact: Intervention requise\n");
            } else {
                detail.append("📌 Type: Information générale\n");
                detail.append("🎯 Action: Communication système\n");
                detail.append("⚠️ Impact: Information uniquement\n");
            }

            // Recommandations
            detail.append("\n💡 RECOMMANDATIONS\n");
            detail.append(repeatString("-", 30)).append("\n");

            if (contenu.contains("🔴") || contenu.contains("RISQUE")) {
                detail.append("🚨 Action immédiate recommandée\n");
                detail.append("📞 Contacter les parties prenantes\n");
                detail.append("📋 Documenter la situation\n");
            } else if (contenu.contains("🟠")) {
                detail.append("⚠️ Surveillance accrue recommandée\n");
                detail.append("📊 Vérifier les données associées\n");
            } else {
                detail.append("✅ Information prise en compte\n");
                detail.append("📝 Archivage automatique\n");
            }

            detail.append("\n").append(repeatString("=", 50)).append("\n");
            detail.append("🔔 Centre de Notifications - Agent Système");

            detailArea.setText(detail.toString());
            detailArea.setCaretPosition(0);
        }
    }

    private void viderNotifications() {
        int confirm = JOptionPane.showConfirmDialog(frame,
            "Êtes-vous sûr de vouloir vider toutes les notifications?\n" +
            "Cette action est irréversible.",
            "Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            notificationsModel.clear();
            fileNotifications.clear();
            compteurParType.clear();
            total = 0;
            detailArea.setText("📝 File de notifications vidée. En attente de nouveaux messages...");
            mettreAJourStatistiques();

            ajouterNotification("SYSTEM", "🗑️ File de notifications vidée par l'utilisateur.");
            showInfo("✅ Toutes les notifications ont été supprimées.");
        }
    }

    private void exporterJournal() {
        if (notificationsModel.isEmpty()) {
            showInfo("ℹ️ Aucune notification à exporter.");
            return;
        }

        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Exporter le journal des notifications");
            fileChooser.setSelectedFile(new java.io.File("journal_notifications_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt"));

            int result = fileChooser.showSaveDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File fichier = fileChooser.getSelectedFile();

                try (java.io.PrintWriter writer = new java.io.PrintWriter(fichier, "UTF-8")) {
                    writer.println("JOURNAL DES NOTIFICATIONS - SYSTÈME MULTI-AGENT");
                    writer.println("=" + repeatString("=", 60));
                    writer.println("Date d'export: " + LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm:ss")));
                    writer.println("Agent générateur: Agent Notification");
                    writer.println("Nombre total de notifications: " + notificationsModel.getSize());
                    writer.println();

                    // Statistiques par type
                    writer.println("STATISTIQUES PAR TYPE");
                    writer.println(repeatString("-", 30));
                    for (Map.Entry<String, Integer> entry : compteurParType.entrySet()) {
                        writer.printf("%-10s: %d notifications%n", entry.getKey(), entry.getValue());
                    }
                    writer.println();

                    // Liste complète des notifications
                    writer.println("HISTORIQUE COMPLET");
                    writer.println(repeatString("-", 30));

                    for (int i = notificationsModel.getSize() - 1; i >= 0; i--) {
                        writer.println(notificationsModel.getElementAt(i));
                    }

                    writer.println();
                    writer.println("=" + repeatString("=", 60));
                    writer.println("Fin du journal - Agent Notification");
                }

                showInfo("✅ Journal exporté avec succès vers:\n" + fichier.getAbsolutePath());
                ajouterNotification("SYSTEM", "💾 Journal exporté vers " + fichier.getName());
            }
        } catch (Exception e) {
            showError("❌ Erreur lors de l'export: " + e.getMessage());
            ajouterNotification("ERROR", "❌ Erreur export journal: " + e.getMessage());
        }
    }

    private void filtrerNotifications() {
        String[] options = {"Toutes", "Erreurs", "Alertes", "Succès", "Modifications", "Système"};
        String selection = (String) JOptionPane.showInputDialog(frame,
            "Sélectionnez le type de notifications à afficher:",
            "Filtrer les notifications",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            "Toutes");

        if (selection != null) {
            DefaultListModel<String> modelFiltre = new DefaultListModel<>();

            for (int i = 0; i < notificationsModel.getSize(); i++) {
                String notification = notificationsModel.getElementAt(i);
                boolean inclure = false;

                switch (selection) {
                    case "Toutes":
                        inclure = true;
                        break;
                    case "Erreurs":
                        inclure = notification.contains("🔴") || notification.contains("ERROR");
                        break;
                    case "Alertes":
                        inclure = notification.contains("🟠") || notification.contains("ALERTE");
                        break;
                    case "Succès":
                        inclure = notification.contains("🟢") || notification.contains("SUCCESS");
                        break;
                    case "Modifications":
                        inclure = notification.contains("🔵") || notification.contains("MODIFICATION") ||
                                notification.contains("SUPPRESSION");
                        break;
                    case "Système":
                        inclure = notification.contains("⚙️") || notification.contains("SYSTEM");
                        break;
                }

                if (inclure) {
                    modelFiltre.addElement(notification);
                }
            }

            // Créer une nouvelle fenêtre pour afficher les résultats filtrés
            afficherResultatsFiltres(selection, modelFiltre);
        }
    }

    private void afficherResultatsFiltres(String typeFiltre, DefaultListModel<String> modelFiltre) {
        JFrame frameFiltre = new JFrame("🔍 Notifications Filtrées - " + typeFiltre);
        frameFiltre.setSize(800, 600);
        frameFiltre.setLocationRelativeTo(frame);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header
        JLabel headerLabel = new JLabel("🔍 Filtre: " + typeFiltre +
            " (" + modelFiltre.getSize() + " notifications)", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLabel.setForeground(PRIMARY_COLOR);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Liste filtrée
        JList<String> listeFiltree = new JList<>(modelFiltre);
        listeFiltree.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        listeFiltree.setCellRenderer(notificationsList.getCellRenderer());

        JScrollPane scrollPane = new JScrollPane(listeFiltree);
        scrollPane.setPreferredSize(new Dimension(750, 450));

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton fermerBtn = createStyledButton("✖️ Fermer", DANGER_COLOR);
        fermerBtn.addActionListener(e -> frameFiltre.dispose());

        JButton exporterBtn = createStyledButton("💾 Exporter", INFO_COLOR);
        exporterBtn.addActionListener(e -> {
            try {
                java.io.File fichier = new java.io.File("notifications_" + typeFiltre.toLowerCase() + "_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt");

                try (java.io.PrintWriter writer = new java.io.PrintWriter(fichier, "UTF-8")) {
                    writer.println("NOTIFICATIONS FILTRÉES - " + typeFiltre.toUpperCase());
                    writer.println(repeatString("=", 50));
                    writer.println("Nombre de résultats: " + modelFiltre.getSize());
                    writer.println();

                    for (int i = 0; i < modelFiltre.getSize(); i++) {
                        writer.println(modelFiltre.getElementAt(i));
                    }
                }

                showInfo("✅ Export filtré sauvegardé: " + fichier.getName());
            } catch (Exception ex) {
                showError("❌ Erreur export: " + ex.getMessage());
            }
        });

        buttonPanel.add(exporterBtn);
        buttonPanel.add(fermerBtn);

        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        frameFiltre.add(panel);
        frameFiltre.setVisible(true);
    }

    private void rafraichirAffichage() {
        mettreAJourStatistiques();
        if (notificationsList.getSelectedIndex() != -1) {
            afficherDetail();
        }
        ajouterNotification("SYSTEM", "🔄 Affichage rafraîchi.");
    }

    private void genererNotificationTest() {
        String[] typesTest = {
            "SUCCESS:🟢 Test de notification de succès",
            "ALERT:🟠 Test d'alerte - Étudiant en difficulté simulée",
            "ERROR:🔴 Test d'erreur - Problème simulé de connexion",
            "INFO:ℹ️ Test d'information - Message informatif",
            "CHANGE:🔵 Test de modification - Changement simulé"
        };

        String typeChoisi = typesTest[new Random().nextInt(typesTest.length)];
        String[] parties = typeChoisi.split(":", 2);

        ajouterNotification(parties[0], parties[1] + " (Généré à " +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ")");

        showInfo("🧪 Notification de test générée!");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(frame, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void takeDown() {
        ajouterNotification("SYSTEM", "🔴 Arrêt du centre de notifications.");

        if (frame != null) {
            frame.dispose();
        }
        System.out.println("🔔 Agent Notification " + getLocalName() + " terminé.");
    }
}