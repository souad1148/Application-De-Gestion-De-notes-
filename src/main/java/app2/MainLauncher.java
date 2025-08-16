package app2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;

public class MainLauncher extends JFrame {
    private ContainerController container;
    private JTextArea logArea;

    // Palette de couleurs mauve bébé
    private static final Color PRIMARY_LAVENDER = new Color(220, 208, 255);  // Lavande principale
    private static final Color DARK_LAVENDER = new Color(180, 160, 220);    // Lavande foncé
    private static final Color SOFT_LAVENDER = new Color(245, 240, 255);    // Lavande très doux
    private static final Color DEEP_LAVENDER = new Color(150, 130, 190);    // Lavande profond
    private static final Color WHITE = Color.WHITE;                         // Blanc
    private static final Color TEXT_COLOR = new Color(80, 60, 120); // Texte violet foncé
    private static final Color SECONDARY_COLOR = new Color(155, 89, 182);

    // Couleur de survol pour les boutons
    private static final Color BUTTON_HOVER = new Color(230, 220, 250);     // Lavande très clair pour le survol

    public MainLauncher() {
        initializeGUI();
        initializeJADE();
    }

    private void initializeGUI() {
        setTitle("Système Multi-Agent - Gestion des Notes Académiques");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Utiliser Nimbus L&F pour un meilleur contrôle des couleurs
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header avec titre stylé
        JPanel headerPanel = createHeaderPanel();

        // Panel des boutons avec design moderne (tous blancs)
        JPanel buttonPanel = createButtonPanel();

        // Zone de log stylée (fond blanc)
        JPanel logPanel = createLogPanel();

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(logPanel, BorderLayout.SOUTH);

        add(mainPanel);
        log("🚀 Système initialisé. Cliquez sur les boutons pour lancer les agents.", DEEP_LAVENDER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SECONDARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Système Multi-Agent de Gestion des Notes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(WHITE);

        JLabel subtitleLabel = new JLabel("Application Éducative Intelligente basée sur JADE", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(WHITE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(SECONDARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        headerPanel.add(titlePanel, BorderLayout.CENTER);
        return headerPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(true); // Important pour que le fond soit visible
        buttonPanel.setBackground(SOFT_LAVENDER);
        buttonPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_LAVENDER, 2),
            "🎯 Lancer les Agents",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 16),
            DEEP_LAVENDER
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Boutons blancs avec bordure lavande
        JButton profBtn = createStyledButton("👨‍🏫 Agent Professeur");
        profBtn.addActionListener(e -> launchAgent("professeur", "app2.AgentProfesseur", "👨‍🏫"));
        gbc.gridx = 0; gbc.gridy = 0;
        buttonPanel.add(profBtn, gbc);

        JButton studBtn = createStyledButton("🎓 Agent Étudiant");
        studBtn.addActionListener(e -> launchAgent("etudiant", "app2.AgentEtudiant", "🎓"));
        gbc.gridx = 1; gbc.gridy = 0;
        buttonPanel.add(studBtn, gbc);

        JButton coordBtn = createStyledButton("📊 Agent Coordonnateur");
        coordBtn.addActionListener(e -> launchAgent("coordonnateur", "app2.AgentCoordonnateur", "📊"));
        gbc.gridx = 0; gbc.gridy = 1;
        buttonPanel.add(coordBtn, gbc);

        JButton notifBtn = createStyledButton("🔔 Agent Notification");
        notifBtn.addActionListener(e -> launchAgent("notification", "app2.AgentNotification", "🔔"));
        gbc.gridx = 1; gbc.gridy = 1;
        buttonPanel.add(notifBtn, gbc);

        return buttonPanel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(TEXT_COLOR);
        button.setBackground(WHITE); // Fond blanc
        button.setFocusPainted(false);
        
        // Bordure plus épaisse et couleur plus prononcée
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DARK_LAVENDER, 3),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        button.setOpaque(true); // Nécessaire pour que la couleur de fond soit visible
        button.setPreferredSize(new Dimension(200, 80));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Effet hover - légère teinte lavande
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_HOVER);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(DEEP_LAVENDER, 3),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(WHITE);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(DARK_LAVENDER, 3),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });

        return button;
    }

    private JPanel createLogPanel() {
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setOpaque(true);
        logPanel.setBackground(SOFT_LAVENDER);
        logPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(DARK_LAVENDER, 2),
            "📝 Journal des Événements",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            DEEP_LAVENDER
        ));

        logArea = new JTextArea(8, 0);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(WHITE); // Fond blanc
        logArea.setForeground(TEXT_COLOR);
        logArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DARK_LAVENDER, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(true);
        scrollPane.setBackground(SOFT_LAVENDER);

        logPanel.add(scrollPane, BorderLayout.CENTER);
        return logPanel;
    }

    private void initializeJADE() {
        try {
            jade.core.Runtime rt = jade.core.Runtime.instance();
            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.GUI, "true");
            container = rt.createMainContainer(profile);
            log("✅ Conteneur JADE initialisé avec succès.", DEEP_LAVENDER);
        } catch (Exception e) {
            log("❌ Erreur lors de l'initialisation JADE: " + e.getMessage(), DEEP_LAVENDER);
        }
    }

    private void launchAgent(String name, String className, String emoji) {
        try {
            AgentController agent = container.createNewAgent(name, className, null);
            agent.start();
            log(emoji + " Agent " + name + " démarré avec succès.", DEEP_LAVENDER);
        } catch (Exception e) {
            log("❌ Erreur lors du démarrage de l'agent " + name + ": " + e.getMessage(), DEEP_LAVENDER);
        }
    }

    private void log(String message, Color color) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new MainLauncher().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Erreur lors du démarrage: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}