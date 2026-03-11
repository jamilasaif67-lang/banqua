package ui;

import entities.Client;
import entities.Compte;
import services.BanqueService;
import services.GestionCompte;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DashboardPanel extends JPanel {
    private BanqueService banqueService;
    private GestionCompte gestionCompte;

    // Cartes de statistiques
    private JPanel cardRevenuTotal, cardNombreClients, cardNombreComptes, cardOperations;
    private JLabel lblRevenuTotal, lblNombreClients, lblNombreComptes, lblOperations;
    private JLabel lblDateMiseAJour;

    // Graphique simple (simulé avec des barres)
    private JPanel graphPanel;
    private JProgressBar barClients, barComptes, barRevenu;

    // Timer pour mise à jour automatique
    private Timer updateTimer;

    public DashboardPanel(BanqueService banqueService, GestionCompte gestionCompte) {
        this.banqueService = banqueService;
        this.gestionCompte = gestionCompte;
        initComponents();
        loadDashboardData();
        startAutoUpdate();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // En-tête du dashboard
        add(createHeader(), BorderLayout.NORTH);

        // Panneau central avec les cartes
        add(createMainPanel(), BorderLayout.CENTER);

        // Pied de page avec date de mise à jour
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(70, 130, 180));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        header.setPreferredSize(new Dimension(1000, 80));

        JLabel titleLabel = new JLabel("   TABLEAU DE BORD BANCAIRE");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Vue d'ensemble de votre système bancaire");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        // Bouton d'actualisation
        JButton btnRefresh = new JButton(" Actualiser");
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setBackground(Color.WHITE);
        btnRefresh.setForeground(new Color(70, 130, 180));
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadDashboardData());

        header.add(textPanel, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 245, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // Ligne 1: Cartes de statistiques
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.25;
        gbc.weighty = 0.3;
        mainPanel.add(createStatCard("💰 Revenu Total", "0 DH", new Color(46, 204, 113), "Augmentation de +12%"), gbc);

        gbc.gridx = 1;
        mainPanel.add(createStatCard("👥 Nombre de Clients", "0", new Color(52, 152, 219), "Nouveaux +5"), gbc);

        gbc.gridx = 2;
        mainPanel.add(createStatCard("💳 Nombre de Comptes", "0", new Color(155, 89, 182), "Actifs 100%"), gbc);

        gbc.gridx = 3;
        mainPanel.add(createStatCard("🔄 Opérations", "0", new Color(241, 196, 15), "Ce mois"), gbc);

        // Ligne 2: Graphiques et analyse
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 0.5;
        gbc.weighty = 0.4;
        mainPanel.add(createChartPanel(), gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        mainPanel.add(createActivityPanel(), gbc);

        // Ligne 3: Informations détaillées
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.weighty = 0.3;
        mainPanel.add(createDetailsPanel(), gbc);

        return mainPanel;
    }

    private JPanel createStatCard(String title, String value, Color color, String trend) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        // Titre
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);

        // Valeur
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);

        // Stocker la référence pour mise à jour
        if (title.contains("Revenu"))
            lblRevenuTotal = valueLabel;
        else if (title.contains("Clients"))
            lblNombreClients = valueLabel;
        else if (title.contains("Comptes"))
            lblNombreComptes = valueLabel;
        else if (title.contains("Opérations"))
            lblOperations = valueLabel;

        // Tendance
        JLabel trendLabel = new JLabel(trend);
        trendLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        trendLabel.setForeground(new Color(46, 204, 113));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(new JLabel("📈"));
        bottomPanel.add(trendLabel);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel titleLabel = new JLabel("📈 ANALYSE DES PERFORMANCES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(70, 130, 180));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Graphique à barres simulé
        JPanel barChartPanel = new JPanel(new GridLayout(3, 1, 5, 10));
        barChartPanel.setBackground(Color.WHITE);
        barChartPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        // Barre Clients
        JPanel clientBar = createProgressBar("Clients", new Color(52, 152, 219));
        barClients = (JProgressBar) clientBar.getComponent(1);
        barChartPanel.add(clientBar);

        // Barre Comptes
        JPanel compteBar = createProgressBar("Comptes", new Color(155, 89, 182));
        barComptes = (JProgressBar) compteBar.getComponent(1);
        barChartPanel.add(compteBar);

        // Barre Revenu
        JPanel revenuBar = createProgressBar("Revenu", new Color(46, 204, 113));
        barRevenu = (JProgressBar) revenuBar.getComponent(1);
        barChartPanel.add(revenuBar);

        panel.add(barChartPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createProgressBar(String label, Color color) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setBackground(Color.WHITE);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Arial", Font.BOLD, 12));
        lblLabel.setPreferredSize(new Dimension(80, 20));

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(color);
        progressBar.setBackground(new Color(240, 240, 240));
        progressBar.setFont(new Font("Arial", Font.BOLD, 11));
        progressBar.setValue(0);

        panel.add(lblLabel, BorderLayout.WEST);
        panel.add(progressBar, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel titleLabel = new JLabel("⏱️ ACTIVITÉ RÉCENTE");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(70, 130, 180));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Liste d'activités simulée
        JPanel activityList = new JPanel(new GridLayout(5, 1, 5, 5));
        activityList.setBackground(Color.WHITE);
        activityList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[][] activities = {
                { "💳", "Nouveau compte", "Il y a 2 minutes" },
                { "💰", "Dépôt effectué", "Il y a 15 minutes" },
                { "💸", "Transfert", "Il y a 1 heure" },
                { "👥", "Nouveau client", "Il y a 3 heures" },
                { "📊", "Consultation", "Il y a 5 heures" }
        };

        for (String[] act : activities) {
            JPanel actPanel = new JPanel(new BorderLayout());
            actPanel.setBackground(Color.WHITE);

            JLabel actLabel = new JLabel(act[0] + " " + act[1]);
            actLabel.setFont(new Font("Arial", Font.PLAIN, 12));

            JLabel timeLabel = new JLabel(act[2]);
            timeLabel.setFont(new Font("Arial", Font.ITALIC, 10));
            timeLabel.setForeground(Color.GRAY);

            actPanel.add(actLabel, BorderLayout.WEST);
            actPanel.add(timeLabel, BorderLayout.EAST);

            activityList.add(actPanel);
        }

        panel.add(activityList, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        panel.setBackground(new Color(240, 245, 250));

        // Carte des clients récents
        panel.add(createRecentClientsPanel());

        // Carte des comptes récents
        panel.add(createRecentComptesPanel());

        // Carte des statistiques
        panel.add(createStatsInfoPanel());

        return panel;
    }

    private JPanel createRecentClientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel titleLabel = new JLabel("👥 Derniers Clients");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(new Color(70, 130, 180));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel listPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        listPanel.setBackground(Color.WHITE);

        List<Client> clients = banqueService.listerClients();
        int start = Math.max(0, clients.size() - 3);
        for (int i = start; i < clients.size(); i++) {
            Client c = clients.get(i);
            JLabel clientLabel = new JLabel("• " + c.getPrenom() + " " + c.getNom());
            clientLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            listPanel.add(clientLabel);
        }

        if (clients.isEmpty()) {
            listPanel.add(new JLabel("Aucun client"));
        }

        panel.add(listPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRecentComptesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel titleLabel = new JLabel("💳 Derniers Comptes");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(new Color(70, 130, 180));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel listPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        listPanel.setBackground(Color.WHITE);

        List<Compte> comptes = gestionCompte.listerComptes();
        int start = Math.max(0, comptes.size() - 3);
        for (int i = start; i < comptes.size(); i++) {
            Compte c = comptes.get(i);
            JLabel compteLabel = new JLabel("• " + c.getNumeroCompte() + " (" + c.getTypeCompte() + ")");
            compteLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            listPanel.add(compteLabel);
        }

        if (comptes.isEmpty()) {
            listPanel.add(new JLabel("Aucun compte"));
        }

        panel.add(listPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatsInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel titleLabel = new JLabel("📊 Informations");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(new Color(70, 130, 180));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBackground(Color.WHITE);

        infoPanel.add(new JLabel("💰 Solde moyen: " + calculerSoldeMoyen()));
        infoPanel.add(new JLabel("📈 Croissance: +15%"));
        infoPanel.add(new JLabel("🏦 Banque: Crédit Agricole"));
        infoPanel.add(new JLabel("📅 " + new SimpleDateFormat("dd/MM/yyyy").format(new Date())));

        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(new Color(240, 245, 250));
        footer.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        lblDateMiseAJour = new JLabel();
        lblDateMiseAJour.setFont(new Font("Arial", Font.ITALIC, 11));
        lblDateMiseAJour.setForeground(Color.GRAY);
        updateDateLabel();

        footer.add(lblDateMiseAJour);

        return footer;
    }

    private void startAutoUpdate() {
        updateTimer = new Timer(30000, e -> loadDashboardData()); // Mise à jour toutes les 30 secondes
        updateTimer.start();
    }

    private void loadDashboardData() {
        try {
            // Récupérer les données
            List<Client> clients = banqueService.listerClients();
            List<Compte> comptes = gestionCompte.listerComptes();

            // Calculer les statistiques
            int nombreClients = clients.size();
            int nombreComptes = comptes.size();
            double revenuTotal = calculerRevenuTotal(comptes);
            int nombreOperations = calculerNombreOperations(); // À implémenter selon votre logique

            // Mettre à jour les labels
            updateLabels(nombreClients, nombreComptes, revenuTotal, nombreOperations);

            // Mettre à jour les barres de progression
            updateProgressBars(nombreClients, nombreComptes, revenuTotal);

            // Mettre à jour la date
            updateDateLabel();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private double calculerRevenuTotal(List<Compte> comptes) {
        double total = 0;
        for (Compte compte : comptes) {
            total += compte.getSolde();
        }
        return total;
    }

    private int calculerNombreOperations() {
        // Cette méthode dépend de comment vous stockez les opérations
        // Pour l'instant, retournons une valeur simulée
        return 42; // Valeur par défaut
    }

    private String calculerSoldeMoyen() {
        List<Compte> comptes = gestionCompte.listerComptes();
        if (comptes.isEmpty())
            return "0 DH";

        double total = 0;
        for (Compte compte : comptes) {
            total += compte.getSolde();
        }
        double moyenne = total / comptes.size();
        return String.format("%.2f DH", moyenne);
    }

    private void updateLabels(int nbClients, int nbComptes, double revenu, int nbOps) {
        if (lblNombreClients != null)
            lblNombreClients.setText(String.valueOf(nbClients));
        if (lblNombreComptes != null)
            lblNombreComptes.setText(String.valueOf(nbComptes));
        if (lblRevenuTotal != null)
            lblRevenuTotal.setText(String.format("%.2f DH", revenu));
        if (lblOperations != null)
            lblOperations.setText(String.valueOf(nbOps));
    }

    private void updateProgressBars(int nbClients, int nbComptes, double revenu) {
        // Normaliser les valeurs pour les barres de progression (max arbitraire)
        int maxAttendu = 100; // Valeur maximale attendue

        if (barClients != null) {
            int valeur = Math.min(nbClients * 10, 100); // Exemple: 10 clients = 100%
            barClients.setValue(valeur);
            barClients.setString(nbClients + " clients");
        }

        if (barComptes != null) {
            int valeur = Math.min(nbComptes * 5, 100); // Exemple: 20 comptes = 100%
            barComptes.setValue(valeur);
            barComptes.setString(nbComptes + " comptes");
        }

        if (barRevenu != null) {
            int valeur = Math.min((int) (revenu / 1000), 100); // Exemple: 100000 DH = 100%
            barRevenu.setValue(valeur);
            barRevenu.setString(String.format("%.2f DH", revenu));
        }
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        lblDateMiseAJour.setText("Dernière mise à jour: " + sdf.format(new Date()));
    }

    // Méthode pour arrêter le timer quand le panel est fermé
    public void stopAutoUpdate() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
    }
}