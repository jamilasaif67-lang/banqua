package ui;

import services.BanqueService;
import services.GestionCompte;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private BanqueService banqueService;
    private GestionCompte gestionCompte;
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private PanelClients panelClients;
    private PanelComptes panelComptes;
    private PanelOperations panelOperations;

    public MainFrame() {
        // Initialisation des services
        banqueService = new BanqueService();
        gestionCompte = new GestionCompte();

        // Configuration de la fenêtre
        setTitle("Système Bancaire - Tableau de Bord");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Création des panels
        dashboardPanel = new DashboardPanel(banqueService, gestionCompte);
        panelClients = new PanelClients(banqueService);
        panelComptes = new PanelComptes(banqueService, gestionCompte);
        panelOperations = new PanelOperations(gestionCompte);

        // Passer la référence de panelOperations à panelComptes
        panelComptes.setPanelOperations(panelOperations);

        // Création des onglets avec le Dashboard en premier
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab(" Tableau de Bord", dashboardPanel);
        tabbedPane.addTab(" Gestion des Clients", panelClients);
        tabbedPane.addTab(" Gestion des Comptes", panelComptes);
        tabbedPane.addTab("Opérations Bancaires", panelOperations);

        // Personnalisation des onglets
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(240, 240, 240));

        // Ajout au frame
        add(tabbedPane);

        // Barre de titre
        JLabel titleLabel = new JLabel("SYSTÈME BANCAIRE", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        add(titleLabel, BorderLayout.NORTH);

        // Arrêter le timer du dashboard quand la fenêtre se ferme
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (dashboardPanel != null) {
                    dashboardPanel.stopAutoUpdate();
                }
            }
        });
    }
}