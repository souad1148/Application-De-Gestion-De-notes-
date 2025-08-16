package app2;

import app2.AuthentificationManager.User;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;


public class AgentCoordonnateur extends Agent {
    private GestionnaireNotes gestionnaire;
    private JFrame frame;
    private JTextArea  etudiantsRisqueArea;
    private JLabel nombreEtudiantsLabel, moyenneGlobaleLabel, tauxReussiteLabel;
    private JPanel statsPanel;
    private DefaultTableModel logTableModel;
    private JTable logTable;
    private JTextField filterField;
    private JPanel rapportGlobalPanel;
    private JTabbedPane risqueTabbedPane;
    private JTable risqueTable;
    private DefaultTableModel risqueTableModel;
    private JSpinner seuilSpinner;
    private DefaultPieDataset risquePieDataset;
    private JFreeChart risquePieChart;
    private DefaultCategoryDataset risqueBarDataset;
    private JFreeChart risqueBarChart;


    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(142, 68, 173);
    private static final Color SECONDARY_COLOR = new Color(155, 89, 182);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color DARK_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_COLOR = new Color(236, 240, 241);
    private static final Color TEXT_COLOR = new Color(47, 54, 64);

    @Override
    protected void setup() {
        gestionnaire = GestionnaireNotes.getInstance();

        SwingUtilities.invokeLater(() -> {
            initializeGUI();
            rafraichirStatistiques();
        });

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

        System.out.println("📊 Agent Coordonnateur " + getLocalName() + " est prêt.");
    }

    private void initializeGUI() {
        frame = new JFrame("📊 Agent Coordonnateur - Supervision Académique");
        frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        frame.setSize(1200, 900);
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
        
        // Vérification du rôle
        User user = AuthentificationManager.getInstance().getCurrentUser();
        String requiredRole = "coordonnateur";
        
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

        // Panel des statistiques rapides
        JPanel statsQuickPanel = createQuickStatsPanel();

        // Panel principal avec onglets
        JTabbedPane tabbedPane = createTabbedPane();

        // Panel des boutons d'action
        JPanel actionPanel = createActionPanel();

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(LIGHT_COLOR);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(statsQuickPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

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
    
    private JPanel createLogPanel() {
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(LIGHT_COLOR);

        JLabel titleLabel = new JLabel("📝 Journal d'Activité Avancé");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        logTableModel = new DefaultTableModel(new Object[]{"Heure", "Message"}, 0);
        logTable = new JTable(logTableModel);
        logTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logTable.setRowHeight(25);
        logTable.setAutoCreateRowSorter(true);

        logTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String message = table.getValueAt(row, 1).toString();
                
                if (message.contains("❌") || message.contains("ERROR")) {
                    c.setBackground(new Color(255, 230, 230));
                    c.setForeground(DANGER_COLOR.darker());
                } else if (message.contains("⚠️") || message.contains("WARN")) {
                    c.setBackground(new Color(255, 250, 230));
                    c.setForeground(WARNING_COLOR.darker());
                } else if (message.contains("✅") || message.contains("SUCCESS")) {
                    c.setBackground(new Color(230, 255, 230));
                    c.setForeground(SUCCESS_COLOR.darker());
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(TEXT_COLOR);
                }
                
                if (isSelected) {
                    c.setBackground(PRIMARY_COLOR.brighter());
                    c.setForeground(Color.WHITE);
                }
                
                return c;
            }
        });

        JScrollPane logScrollPane = new JScrollPane(logTable);
        logScrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));

        filterField = new JTextField();
        filterField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        filterField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterLogs(); }
            @Override public void removeUpdate(DocumentEvent e) { filterLogs(); }
            @Override public void changedUpdate(DocumentEvent e) { filterLogs(); }
        });

        JButton viderLogBtn = createStyledButton("🗑️ Vider le journal", DANGER_COLOR);
        viderLogBtn.addActionListener(e -> {
            logTableModel.setRowCount(0);
            logMessage("📝 Journal vidé par l'utilisateur.");
        });

        JPanel controlPanel = new JPanel(new BorderLayout(10, 10));
        controlPanel.setBackground(LIGHT_COLOR);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        controlPanel.add(new JLabel("🔍 Filtre:"), BorderLayout.WEST);
        controlPanel.add(filterField, BorderLayout.CENTER);
        controlPanel.add(viderLogBtn, BorderLayout.EAST);

        logPanel.add(titleLabel, BorderLayout.NORTH);
        logPanel.add(controlPanel, BorderLayout.SOUTH);
        logPanel.add(logScrollPane, BorderLayout.CENTER);

        logMessage("📊 Agent Coordonnateur initialisé.");

        return logPanel;
    }

    private void filterLogs() {
        String text = filterField.getText().toLowerCase();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(logTableModel);
        logTable.setRowSorter(sorter);
        
        if (text.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1));
        }
    }

    private void logMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            logTableModel.addRow(new Object[]{timestamp, message});
            int lastRow = logTableModel.getRowCount() - 1;
            if (lastRow >= 0) {
                logTable.scrollRectToVisible(logTable.getCellRect(lastRow, 0, true));
            }
        });
    }

    // CORRECTION : Suppression des boutons inutilisés et simplification du panneau d'actions
    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        actionPanel.setBackground(LIGHT_COLOR);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton statsBtn = createStyledButton("📈 Statistiques Avancées", SUCCESS_COLOR);
        statsBtn.addActionListener(e -> genererStatistiquesAvancees());

        JButton exportBtn = createStyledButton("💾 Exporter Données", WARNING_COLOR);
        exportBtn.addActionListener(e -> exporterDonnees());

        JButton logoutBtn = createStyledButton("🚪 Déconnexion", DANGER_COLOR);
        logoutBtn.addActionListener(e -> {
            AuthentificationManager.getInstance().logout();
            frame.dispose();
            doDelete();
        });

        actionPanel.add(statsBtn);
        actionPanel.add(exportBtn);
        actionPanel.add(logoutBtn);

        return actionPanel;
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("📊 Interface Coordonnateur", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Supervision et analyse des performances académiques", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(LIGHT_COLOR);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        headerPanel.add(titlePanel, BorderLayout.CENTER);
        
        User user = AuthentificationManager.getInstance().getCurrentUser();
        JLabel userLabel = new JLabel("👤 " + user.getUsername(), SwingConstants.RIGHT);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);
        
        headerPanel.add(userLabel, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createQuickStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBackground(LIGHT_COLOR);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel etudiantsPanel = createStatCard("👥 Étudiants", "0", SUCCESS_COLOR);
        nombreEtudiantsLabel = (JLabel) ((JPanel) etudiantsPanel.getComponent(1)).getComponent(0);

        JPanel moyennePanel = createStatCard("📊 Moyenne Globale", "0.00/20", PRIMARY_COLOR);
        moyenneGlobaleLabel = (JLabel) ((JPanel) moyennePanel.getComponent(1)).getComponent(0);

        JPanel reussitePanel = createStatCard("✅ Taux de Réussite", "0%", WARNING_COLOR);
        tauxReussiteLabel = (JLabel) ((JPanel) reussitePanel.getComponent(1)).getComponent(0);

        statsPanel.add(etudiantsPanel);
        statsPanel.add(moyennePanel);
        statsPanel.add(reussitePanel);

        return statsPanel;
    }
    
    private JPanel createStatCard(String titre, String valeur, Color couleur) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(couleur, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titreLabel = new JLabel(titre, SwingConstants.CENTER);
        titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titreLabel.setForeground(couleur);

        JLabel valeurLabel = new JLabel(valeur, SwingConstants.CENTER);
        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valeurLabel.setForeground(TEXT_COLOR);

        JPanel valeurPanel = new JPanel(new BorderLayout());
        valeurPanel.setBackground(Color.WHITE);
        valeurPanel.add(valeurLabel, BorderLayout.CENTER);

        card.add(titreLabel, BorderLayout.NORTH);
        card.add(valeurPanel, BorderLayout.CENTER);

        return card;
    }
    
    
 // Nouvelle méthode pour générer le rapport visuel
    private void genererRapportGlobal() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Onglet Vue d'ensemble
        tabbedPane.addTab("📊 Vue d'Ensemble", createOverviewPanel());
        
        // Onglet Détail Étudiants
        tabbedPane.addTab("👨‍🎓 Détail par Étudiant", createStudentsPanel());
        
        // Onglet Analyse par Matière
        tabbedPane.addTab("📚 Analyse par Matière", createSubjectsPanel());
        
        // Onglet Graphiques
        tabbedPane.addTab("📈 Visualisations", createChartsPanel());

        rapportGlobalPanel.removeAll();
        rapportGlobalPanel.add(tabbedPane, BorderLayout.CENTER);
        rapportGlobalPanel.revalidate();
        rapportGlobalPanel.repaint();

        logMessage("📋 Rapport global généré avec visualisation");
    }
    
 
    // Crée le panel de vue d'ensemble
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        Map<String, Double> stats = gestionnaire.obtenirStatistiquesGlobales();
        
        panel.add(createStatCard("👥 Étudiants", String.valueOf(stats.get("nombreEtudiants").intValue()), PRIMARY_COLOR));
        panel.add(createStatCard("📊 Moyenne", String.format("%.2f/20", stats.get("moyenneGlobale")), SUCCESS_COLOR));
        panel.add(createStatCard("✅ Réussite", String.format("%.1f%%", stats.get("tauxReussite")), WARNING_COLOR));
        panel.add(createStatCard("📝 Notes", String.valueOf(stats.get("nombreNotes").intValue()), SECONDARY_COLOR));

        return panel;
    }

    // Crée le panel des étudiants
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        String[] columns = {"Étudiant", "Moyenne", "Statut"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (String etudiant : gestionnaire.obtenirTousEtudiants()) {
            double moyenne = gestionnaire.calculerMoyenne(etudiant);
            String statut = moyenne >= 16 ? "🟢 Excellent" :
                          moyenne >= 14 ? "🟡 Bien" :
                          moyenne >= 10 ? "🟠 Passable" : "🔴 Insuffisant";
            
            model.addRow(new Object[]{etudiant, String.format("%.2f/20", moyenne), statut});
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Centrer les valeurs numériques
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    // Crée le panel des matières
    private JPanel createSubjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        String[] columns = {"Matière", "Moyenne", "Min", "Max", "Réussite", "Notes"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (String matiere : gestionnaire.obtenirToutesMatieres()) {
            List<Double> notes = new ArrayList<>();
            for (String etudiant : gestionnaire.obtenirTousEtudiants()) {
                for (GestionnaireNotes.Note note : gestionnaire.obtenirNotes(etudiant)) {
                    if (note.getMatiere().equals(matiere)) {
                        notes.add(note.getValeur());
                    }
                }
            }
            
            if (!notes.isEmpty()) {
                double moyenne = notes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                double min = notes.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                double max = notes.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                long reussites = notes.stream().filter(n -> n >= 10).count();
                double taux = (reussites * 100.0) / notes.size();
                
                model.addRow(new Object[]{
                    matiere, 
                    String.format("%.2f", moyenne),
                    String.format("%.2f", min),
                    String.format("%.2f", max),
                    String.format("%.1f%%", taux),
                    notes.size()
                });
            }
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Centrer les valeurs numériques
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 1; i < columns.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    // Crée le panel des graphiques
    private JPanel createChartsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Graphique 1: Distribution des moyennes
        JFreeChart histoChart = createHistogram(gestionnaire.obtenirTousEtudiants());
        ChartPanel histoPanel = new ChartPanel(histoChart);
        histoPanel.setPreferredSize(new Dimension(600, 300));
        
        // Graphique 2: Performance par matière
        JFreeChart barChart = createBarChart(gestionnaire.obtenirToutesMatieres());
        ChartPanel barPanel = new ChartPanel(barChart);
        barPanel.setPreferredSize(new Dimension(600, 300));
        
        panel.add(histoPanel);
        panel.add(barPanel);
        
        return panel;
    }
    
    
    
    
    private JPanel createRapportGlobalPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_COLOR);

        // Panel pour contenir les différentes vues du rapport
        rapportGlobalPanel = new JPanel(new CardLayout());
        rapportGlobalPanel.setBackground(Color.WHITE);
        rapportGlobalPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel vide initial
        JPanel emptyPanel = new JPanel(new BorderLayout());
        JLabel placeholder = new JLabel("📊 Cliquez sur 'Générer Rapport Global' pour afficher le rapport.", SwingConstants.CENTER);
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        placeholder.setForeground(TEXT_COLOR);
        emptyPanel.add(placeholder, BorderLayout.CENTER);
        rapportGlobalPanel.add(emptyPanel, "EMPTY");

        JScrollPane scrollPane = new JScrollPane(rapportGlobalPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));

        JButton genererBtn = createStyledButton("🔄 Générer Rapport Global", PRIMARY_COLOR);
        genererBtn.addActionListener(e -> genererRapportGlobal());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(LIGHT_COLOR);
        buttonPanel.add(genererBtn);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    
    private JPanel createRisquePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_COLOR);

        // Panel de contrôle avec seuil ajustable
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlPanel.setBackground(LIGHT_COLOR);
        
        JLabel seuilLabel = new JLabel("Seuil de risque:");
        seuilLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        seuilSpinner = new JSpinner(new SpinnerNumberModel(10.0, 0.0, 20.0, 0.5));
        seuilSpinner.setPreferredSize(new Dimension(80, 30));
        
        JButton analyserBtn = createStyledButton("🔍 Analyser Étudiants à Risque", DANGER_COLOR);
        analyserBtn.addActionListener(e -> analyserEtudiantsARisque());
        
        controlPanel.add(seuilLabel);
        controlPanel.add(seuilSpinner);
        controlPanel.add(analyserBtn);
        
        // Créer le tabbedPane pour les résultats
        risqueTabbedPane = new JTabbedPane();
        
        // Onglet 1: Tableau des étudiants
        risqueTableModel = new DefaultTableModel(new Object[]{"Étudiant", "Moyenne", "Notes < 10"}, 0);
        risqueTable = new JTable(risqueTableModel);
        risqueTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        risqueTable.setRowHeight(30);
        risqueTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Centrer les valeurs numériques
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        risqueTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        
        JScrollPane tableScroll = new JScrollPane(risqueTable);
        risqueTabbedPane.addTab("📋 Liste des Étudiants", tableScroll);
        
        // Onglet 2: Graphique camembert
        risquePieDataset = new DefaultPieDataset();
        risquePieChart = ChartFactory.createPieChart(
            "Répartition des étudiants à risque", 
            risquePieDataset, 
            true, true, false
        );
        ChartPanel pieChartPanel = new ChartPanel(risquePieChart);
        risqueTabbedPane.addTab("📊 Répartition", pieChartPanel);
        
        // Onglet 3: Graphique à barres
        risqueBarDataset = new DefaultCategoryDataset();
        risqueBarChart = ChartFactory.createBarChart(
            "Matières problématiques", 
            "Matières", 
            "Nombre de notes < 10", 
            risqueBarDataset,
            PlotOrientation.VERTICAL, 
            true, true, false
        );
        ChartPanel barChartPanel = new ChartPanel(risqueBarChart);
        risqueTabbedPane.addTab("📈 Analyse par Matière", barChartPanel);

        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(risqueTabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JTabbedPane createTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setPreferredSize(new Dimension(0, 500));

        JTabbedPane rapportsTabbedPane = new JTabbedPane();
        rapportsTabbedPane.addTab("📋 Rapport Global", createRapportGlobalPanel());
        rapportsTabbedPane.addTab("🚨 Étudiants à Risque", createRisquePanel());
        tabbedPane.addTab("📊 Rapports Académiques", rapportsTabbedPane);

        JPanel statsPanel = createStatistiquesPanel();
        tabbedPane.addTab("📈 Statistiques Détaillées", statsPanel);

        JPanel logPanel = createLogPanel();
        tabbedPane.addTab("📝 Journal d'Activité", logPanel);

        return tabbedPane;
    }

    private JPanel createStatistiquesPanel() { 
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(LIGHT_COLOR);

        JLabel titleLabel = new JLabel("📈 Analyses Statistiques Avancées", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statsPanel = new JPanel(new BorderLayout());
        statsPanel.setBackground(Color.WHITE);
        
        JTextArea placeholder = new JTextArea("📈 Cliquez sur 'Statistiques Avancées' pour afficher les analyses détaillées.");
        placeholder.setEditable(false);
        placeholder.setFont(new Font("Consolas", Font.PLAIN, 12));
        placeholder.setBackground(Color.WHITE);
        placeholder.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        statsPanel.add(placeholder, BorderLayout.CENTER);

        container.add(titleLabel, BorderLayout.NORTH);
        container.add(statsPanel, BorderLayout.CENTER);

        return container;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(200, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

    

    private void analyserEtudiantsARisque() {
    	double seuil = (Double) seuilSpinner.getValue();
        List<String> etudiantsARisque = gestionnaire.obtenirEtudiantsARisque(seuil);
        
        // Réinitialiser les données
        risqueTableModel.setRowCount(0);
        risquePieDataset.clear();
        risqueBarDataset.clear();
        
        // Compter les notes problématiques par matière
        Map<String, Integer> matieresProblematiques = new HashMap<>();
        
        StringBuilder rapport = new StringBuilder();
        rapport.append("🚨 ANALYSE DES ÉTUDIANTS À RISQUE\n");
        rapport.append(repeatString("═",50)).append("\n");
        rapport.append("📅 Date: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm:ss"))).append("\n");
        rapport.append("⚠️ Seuil de risque: < ").append(String.format("%.2f", seuil)).append("/20\n\n");

        if (etudiantsARisque.isEmpty()) {
            rapport.append("✅ Aucun étudiant en situation de risque académique.\n");
            rapport.append("🎉 Tous les étudiants ont une moyenne ≥ ").append(seuil).append("/20.\n");
            
            // Mettre à jour le graphique
            risquePieDataset.setValue("Sans risque", 100);
        } else {
            rapport.append("👥 Nombre d'étudiants à risque: ").append(etudiantsARisque.size()).append("\n");
            rapport.append("📊 Pourcentage: ").append(String.format("%.1f%%",
                (etudiantsARisque.size() * 100.0) / gestionnaire.obtenirTousEtudiants().size())).append("\n\n");

            rapport.append("📋 LISTE DÉTAILLÉE\n");
            rapport.append(repeatString("-",30)).append("\n\n");

            for (String etudiant : etudiantsARisque) {
                double moyenne = gestionnaire.calculerMoyenne(etudiant);
                
                // Ajouter au tableau
                List<GestionnaireNotes.Note> notes = gestionnaire.obtenirNotes(etudiant);
                StringBuilder notesFaibles = new StringBuilder();
                
                for (GestionnaireNotes.Note note : notes) {
                    if (note.getValeur() < 10) {
                        if (notesFaibles.length() > 0) notesFaibles.append(", ");
                        notesFaibles.append(note.getMatiere())
                                    .append(": ")
                                    .append(String.format("%.2f", note.getValeur()));
                        
                        // Compter les matières problématiques
                        matieresProblematiques.put(
                            note.getMatiere(),
                            matieresProblematiques.getOrDefault(note.getMatiere(), 0) + 1
                        );
                    }
                }
                
                risqueTableModel.addRow(new Object[]{
                    etudiant, 
                    String.format("%.2f", moyenne),
                    notesFaibles.toString()
                });

                envoyerNotificationEtudiant(etudiant,
                    "🚨 Alerte académique: Votre moyenne (" + String.format("%.2f/20", moyenne) +
                    ") est en dessous du seuil de réussite. Contactez votre coordonnateur.");
            }

            // Mettre à jour les graphiques
            int totalEtudiants = gestionnaire.obtenirTousEtudiants().size();
            int nbARisque = etudiantsARisque.size();
            int nbNonRisque = totalEtudiants - nbARisque;
            
            risquePieDataset.setValue("À risque (" + nbARisque + ")", nbARisque);
            risquePieDataset.setValue("Hors risque (" + nbNonRisque + ")", nbNonRisque);
            
            // Ajouter les données pour le graphique à barres
            for (Map.Entry<String, Integer> entry : matieresProblematiques.entrySet()) {
                risqueBarDataset.addValue(entry.getValue(), "Notes < 10", entry.getKey());
            }
        }

        rapport.append("\n").append(repeatString("═",50)).append("\n");
        rapport.append("🚨 Fin de l'analyse - Agent Coordonnateur\n");

        logMessage(rapport.toString());
        }

        
    

    private void genererStatistiquesAvancees() {
        JTabbedPane statsTabbedPane = new JTabbedPane();
        statsTabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
 
        JPanel graphsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        graphsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        graphsPanel.setBackground(LIGHT_COLOR);

        Map<String, Double> stats = gestionnaire.obtenirStatistiquesGlobales();
        Set<String> etudiants = gestionnaire.obtenirTousEtudiants();
        Set<String> matieres = gestionnaire.obtenirToutesMatieres();

        JFreeChart histoChart = createHistogram(etudiants);
        ChartPanel histoPanel = new ChartPanel(histoChart);
        histoPanel.setPreferredSize(new Dimension(600, 300));
        graphsPanel.add(histoPanel);

        JFreeChart pieChart = createPieChart(etudiants);
        ChartPanel piePanel = new ChartPanel(pieChart);
        piePanel.setPreferredSize(new Dimension(600, 300));
        graphsPanel.add(piePanel);

        JFreeChart barChart = createBarChart(matieres);
        ChartPanel barPanel = new ChartPanel(barChart);
        barPanel.setPreferredSize(new Dimension(600, 300));
        graphsPanel.add(barPanel);

        statsTabbedPane.addTab("📊 Graphiques", new JScrollPane(graphsPanel));
        statsTabbedPane.setPreferredSize(new Dimension(800, 500));

        JPanel tablesPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        tablesPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        tablesPanel.setBackground(LIGHT_COLOR);

        JTable etudiantsTable = createEtudiantsTable(etudiants);
        JScrollPane etudiantsScroll = new JScrollPane(etudiantsTable);
        etudiantsScroll.setPreferredSize(new Dimension(700, 200));
        tablesPanel.add(new JLabel("📋 Liste des étudiants et leurs moyennes:"));
        tablesPanel.add(etudiantsScroll);

        JTable matieresTable = createMatieresTable(matieres);
        JScrollPane matieresScroll = new JScrollPane(matieresTable);
        matieresScroll.setPreferredSize(new Dimension(700, 200));
        tablesPanel.add(new JLabel("📚 Statistiques par matière:"));
        tablesPanel.add(matieresScroll);

        statsTabbedPane.addTab("📝 Tableaux", new JScrollPane(tablesPanel));

        statsPanel.removeAll();
        statsPanel.setLayout(new BorderLayout());
        statsPanel.add(statsTabbedPane, BorderLayout.CENTER);
        statsPanel.revalidate();
        statsPanel.repaint();

        logMessage("📈 Statistiques avancées générées avec visualisation");
    }
    

    private JFreeChart createHistogram(Set<String> etudiants) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String[] categories = {"<10", "10-12", "12-14", "14-16", ">16"};
        int[] counts = new int[5];
        
        for (String etudiant : etudiants) {
            double moyenne = gestionnaire.calculerMoyenne(etudiant);
            if (moyenne < 10) counts[0]++;
            else if (moyenne < 12) counts[1]++;
            else if (moyenne < 14) counts[2]++;
            else if (moyenne < 16) counts[3]++;
            else counts[4]++;
        }
        
        for (int i = 0; i < categories.length; i++) {
            dataset.addValue(counts[i], "Étudiants", categories[i]);
        }
        
        return ChartFactory.createBarChart(
            "Distribution des moyennes étudiantes",
            "Intervalle de moyennes",
            "Nombre d'étudiants",
            dataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );
    }
    
    private JFreeChart createPieChart(Set<String> etudiants) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        int excellent = 0, bien = 0, passable = 0, insuffisant = 0;
        for (String etudiant : etudiants) {
            double moyenne = gestionnaire.calculerMoyenne(etudiant);
            if (moyenne >= 16) excellent++;
            else if (moyenne >= 14) bien++;
            else if (moyenne >= 10) passable++;
            else insuffisant++;
        }
        
        dataset.setValue("Excellent (≥16)", excellent);
        dataset.setValue("Bien (14-16)", bien);
        dataset.setValue("Passable (10-14)", passable);
        dataset.setValue("Insuffisant (<10)", insuffisant);
        
        return ChartFactory.createPieChart(
            "Répartition des performances académiques",
            dataset,
            true, true, false
        );
    }
    
    private JFreeChart createBarChart(Set<String> matieres) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (String matiere : matieres) {
            List<Double> notes = new ArrayList<>();
            for (String etudiant : gestionnaire.obtenirTousEtudiants()) {
                for (GestionnaireNotes.Note note : gestionnaire.obtenirNotes(etudiant)) {
                    if (note.getMatiere().equals(matiere)) {
                        notes.add(note.getValeur());
                    }
                }
            }
            
            if (!notes.isEmpty()) {
                double moyenne = notes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                dataset.addValue(moyenne, "Moyenne", matiere);
            }
        }
        
        return ChartFactory.createBarChart(
            "Moyennes par matière",
            "Matières",
            "Moyenne",
            dataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );
    }

    private JTable createEtudiantsTable(Set<String> etudiants) {
        String[] columns = {"Étudiant", "Moyenne", "Statut"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (String etudiant : etudiants) {
            double moyenne = gestionnaire.calculerMoyenne(etudiant);
            String statut = moyenne >= 16 ? "Excellent" :
                          moyenne >= 14 ? "Bien" :
                          moyenne >= 10 ? "Passable" : "Insuffisant";
            model.addRow(new Object[]{etudiant, String.format("%.2f", moyenne), statut});
        }
        
        return new JTable(model);
    }

    private JTable createMatieresTable(Set<String> matieres) {
        String[] columns = {"Matière", "Moyenne", "Min", "Max", "Taux Réussite"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (String matiere : matieres) {
            List<Double> notes = new ArrayList<>();
            for (String etudiant : gestionnaire.obtenirTousEtudiants()) {
                for (GestionnaireNotes.Note note : gestionnaire.obtenirNotes(etudiant)) {
                    if (note.getMatiere().equals(matiere)) {
                        notes.add(note.getValeur());
                    }
                }
            }
            
            if (!notes.isEmpty()) {
                double moyenne = notes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                double min = notes.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                double max = notes.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                long reussites = notes.stream().filter(n -> n >= 10).count();
                double taux = notes.isEmpty() ? 0 : (reussites * 100.0) / notes.size();
                
                model.addRow(new Object[]{
                    matiere,
                    String.format("%.2f", moyenne),
                    String.format("%.2f", min),
                    String.format("%.2f", max),
                    String.format("%.1f%%", taux)
                });
            }
        }
        
        return new JTable(model);
    }

    private void exporterDonnees() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Exporter les données");
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

            javax.swing.filechooser.FileNameExtensionFilter txtFilter =
                new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte (*.txt)", "txt");
            javax.swing.filechooser.FileNameExtensionFilter csvFilter =
                new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV (*.csv)", "csv");

            fileChooser.addChoosableFileFilter(txtFilter);
            fileChooser.addChoosableFileFilter(csvFilter);
            fileChooser.setFileFilter(txtFilter);

            int result = fileChooser.showSaveDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File fichier = fileChooser.getSelectedFile();
                String extension = ((javax.swing.filechooser.FileNameExtensionFilter)
                    fileChooser.getFileFilter()).getExtensions()[0];

                if (!fichier.getName().toLowerCase().endsWith("." + extension)) {
                    fichier = new java.io.File(fichier.getAbsolutePath() + "." + extension);
                }

                if (extension.equals("csv")) {
                    exporterCSV(fichier);
                } else {
                    exporterTXT(fichier);
                }

                showInfo("✅ Données exportées avec succès vers:\n" + fichier.getAbsolutePath());
                logMessage("💾 Données exportées vers: " + fichier.getName());
            }
        } catch (Exception e) {
            showError("❌ Erreur lors de l'export: " + e.getMessage());
            logMessage("❌ Erreur export: " + e.getMessage());
        }
    }

    private void exporterCSV(java.io.File fichier) throws java.io.IOException {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(fichier, "UTF-8")) {
            writer.println("Etudiant,Matiere,Note,Professeur,Date,Moyenne_Etudiant");

            Set<String> etudiants = gestionnaire.obtenirTousEtudiants();
            for (String etudiant : etudiants) {
                List<GestionnaireNotes.Note> notes = gestionnaire.obtenirNotes(etudiant);
                double moyenne = gestionnaire.calculerMoyenne(etudiant);

                for (GestionnaireNotes.Note note : notes) {
                    writer.printf("%s,%s,%.2f,%s,%s,%.2f%n",
                        etudiant,
                        note.getMatiere(),
                        note.getValeur(),
                        note.getProfesseur(),
                        note.getDate(),
                        moyenne);
                }
            }
        }
    }

    private void exporterTXT(java.io.File fichier) throws java.io.IOException {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(fichier, "UTF-8")) {
            writer.println("EXPORT COMPLET DES DONNÉES ACADÉMIQUES");
            writer.println("=" + repeatString("=",50));
            writer.println("Date d'export: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm:ss")));
            writer.println("Généré par: Agent Coordonnateur");
            writer.println();

            Map<String, Double> stats = gestionnaire.obtenirStatistiquesGlobales();
            writer.println("STATISTIQUES GÉNÉRALES");
            writer.println(repeatString("-",30));
            writer.printf("Nombre d'étudiants: %d%n", stats.get("nombreEtudiants").intValue());
            writer.printf("Nombre de notes: %d%n", stats.get("nombreNotes").intValue());
            writer.printf("Moyenne globale: %.2f/20%n", stats.get("moyenneGlobale"));
            writer.printf("Taux de réussite: %.1f%%%n", stats.get("tauxReussite"));
            writer.println();

            writer.println("DÉTAIL PAR ÉTUDIANT");
            writer.println(repeatString("-",30));

            Set<String> etudiants = gestionnaire.obtenirTousEtudiants();
            for (String etudiant : etudiants) {
                writer.println();
                writer.println(etudiant.toUpperCase());
                writer.println(repeatString("-",etudiant.length()));

                List<GestionnaireNotes.Note> notes = gestionnaire.obtenirNotes(etudiant);
                for (GestionnaireNotes.Note note : notes) {
                    writer.printf("  %s: %.2f/20 (%s) - %s%n",
                        note.getMatiere(),
                        note.getValeur(),
                        note.getProfesseur(),
                        note.getDate().substring(0, 10));
                }

                double moyenne = gestionnaire.calculerMoyenne(etudiant);
                writer.printf("  MOYENNE: %.2f/20%n", moyenne);
            }

            writer.println();
            writer.println("=" + repeatString("=",50));
            writer.println("Fin de l'export");
        }
    }

    private void rafraichirStatistiques() {
        Map<String, Double> stats = gestionnaire.obtenirStatistiquesGlobales();

        SwingUtilities.invokeLater(() -> {
            nombreEtudiantsLabel.setText(String.valueOf(stats.get("nombreEtudiants").intValue()));
            moyenneGlobaleLabel.setText(String.format("%.2f/20", stats.get("moyenneGlobale")));
            tauxReussiteLabel.setText(String.format("%.1f%%", stats.get("tauxReussite")));
        });
    }

    private void traiterNotification(ACLMessage msg) {
        String contenu = msg.getContent();
        String expediteur = msg.getSender().getLocalName();

        logMessage("📨 Notification reçue de " + expediteur + ": " + contenu);

        if (contenu.startsWith("NOUVELLE_NOTE:") ||
            contenu.startsWith("MODIFICATION_NOTE:") ||
            contenu.startsWith("SUPPRESSION_NOTE:")) {

            SwingUtilities.invokeLater(() -> {
                rafraichirStatistiques();
            });
        }
    }

    private void envoyerNotificationEtudiant(String etudiant, String message) {
        try {
            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("etudiant", AID.ISLOCALNAME));
            msg.setContent("ALERTE:" + etudiant + ":" + message);
            msg.setLanguage("francais");
            msg.setOntology("gestion-notes");
            send(msg);
        } catch (Exception e) {
            logMessage("❌ Erreur envoi notification étudiant: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(frame, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void takeDown() {
        if (frame != null) {
            frame.dispose();
        }
        System.out.println("📊 Agent Coordonnateur " + getLocalName() + " terminé.");
    }
}