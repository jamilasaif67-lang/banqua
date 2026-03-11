package ui; // Note: votre package est "ui" pas "banque.ui"

import services.BanqueService;
import services.GestionCompte;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    private BanqueService banqueService;
    private GestionCompte gestionCompte;
    private JTabbedPane tabbedPane;
    private PanelClients panelClients;
    private PanelComptes panelComptes;
    private PanelOperations panelOperations;

    public Main() {
        banqueService = new BanqueService();
        gestionCompte = new GestionCompte();

        initComponents();
        setupFrame();
    }

    private void initComponents() {
        // Création des panels
        panelClients = new PanelClients(banqueService);
        panelComptes = new PanelComptes(banqueService, gestionCompte);
        panelOperations = new PanelOperations(gestionCompte);

        // Configuration des onglets - SANS LES ICÔNES
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Gestion des Clients", panelClients); // Enlevé createIcon
        tabbedPane.addTab("Gestion des Comptes", panelComptes); // Enlevé createIcon
        tabbedPane.addTab("Opérations Bancaires", panelOperations); // Enlevé createIcon

        // Personnalisation des onglets
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(240, 240, 240));
    }

    private void setupFrame() {
        setTitle("Système Bancaire - Gestion de Comptes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Ajout de l'en-tête
        add(createHeader(), BorderLayout.NORTH);

        // Ajout des onglets
        add(tabbedPane, BorderLayout.CENTER);

        // Ajout de la barre de statut
        add(createStatusBar(), BorderLayout.SOUTH);

        // Configuration de la taille
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // SUPPRIMER OU COMMENTER CETTE LIGNE QUI CAUSE L'ERREUR
        // setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/bank.png")));
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(70, 130, 180));
        header.setPreferredSize(new Dimension(1200, 80));

        JLabel titleLabel = new JLabel("🏦 SYSTÈME BANCAIRE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Gestion complète de vos comptes bancaires", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        header.add(textPanel, BorderLayout.CENTER);

        return header;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(220, 220, 220));

        JLabel statusLabel = new JLabel("Prêt - Système bancaire en ligne");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel dateLabel = new JLabel(new java.util.Date().toString(), SwingConstants.RIGHT);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        statusBar.add(statusLabel);
        statusBar.add(Box.createHorizontalGlue());
        statusBar.add(dateLabel);

        return statusBar;
    }

    // SUPPRIMER COMPLÈTEMENT CETTE MÉTHODE
    // private ImageIcon createIcon(String path) {
    // try {
    // return new ImageIcon(getClass().getResource(path));
    // } catch (Exception e) {
    // return null;
    // }
    // }
}