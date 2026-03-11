package ui;

import entities.Compte;
import services.GestionCompte;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.ArrayList;

public class PanelOperations extends JPanel {
    private GestionCompte gestionCompte;

    // Composants pour Dépôt/Retrait
    private JComboBox<String> comboDepotRetrait;
    private JTextField txtMontantDepotRetrait;
    private JLabel lblSoldeDepotRetrait;
    private JButton btnDepot, btnRetrait;

    // Composants pour Transfert
    private JComboBox<String> comboTransfertSource, comboTransfertDest;
    private JTextField txtMontantTransfert;
    private JLabel lblSoldeTransfertSource, lblSoldeTransfertDest;
    private JButton btnTransfert;

    // Composants pour Paiement
    private JComboBox<String> comboPaiement;
    private JTextField txtMontantPaiement, txtBeneficiaire;
    private JLabel lblSoldePaiement;
    private JButton btnPaiement;
    private JTable tableHistoriquePaiements;
    private DefaultTableModel modelHistorique;

    // Composants pour Consultation
    private JComboBox<String> comboConsultation;
    private JButton btnSolde;

    private JTextArea txtResultat;
    private JTabbedPane tabbedOperations;
    private JProgressBar progressBar;
    private JLabel lblLastUpdate;
    private JButton btnRafraichir;

    public PanelOperations(GestionCompte gestionCompte) {
        this.gestionCompte = gestionCompte;
        initComponents();

        // Charger les comptes au démarrage
        SwingUtilities.invokeLater(() -> {
            loadAllComptes();
        });

        // Timer pour actualisation automatique toutes les 3 secondes
        Timer timer = new Timer(3000, e -> {
            loadAllComptes();
            txtResultat.append("✓ Liste des comptes actualisée automatiquement\n");
        });
        timer.start();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Barre d'actualisation en haut
        JPanel topPanel = createRefreshBar();
        add(topPanel, BorderLayout.NORTH);

        // Création des onglets pour les différentes opérations
        tabbedOperations = new JTabbedPane();
        tabbedOperations.addTab("Dépôt/Retrait", createDepotRetraitPanel());
        tabbedOperations.addTab("Transfert", createTransfertPanel());
        tabbedOperations.addTab("Paiement", createPaiementPanel());
        tabbedOperations.addTab("Consultation", createConsultationPanel());

        // Actualisation quand on change d'onglet
        tabbedOperations.addChangeListener(e -> {
            loadAllComptes();
        });

        add(tabbedOperations, BorderLayout.CENTER);
    }

    private JPanel createRefreshBar() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(240, 240, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Panel gauche avec bouton rafraîchir
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setBackground(new Color(240, 240, 240));

        btnRafraichir = new JButton("🔄 ACTUALISER LES COMPTES");
        btnRafraichir.setFont(new Font("Arial", Font.BOLD, 12));
        btnRafraichir.setBackground(new Color(52, 152, 219));
        btnRafraichir.setForeground(Color.WHITE);
        btnRafraichir.setFocusPainted(false);
        btnRafraichir.setPreferredSize(new Dimension(220, 30));
        btnRafraichir.addActionListener(e -> {
            progressBar.setVisible(true);
            progressBar.setIndeterminate(true);
            btnRafraichir.setEnabled(false);

            Timer refreshTimer = new Timer(1000, ev -> {
                loadAllComptes();
                progressBar.setVisible(false);
                btnRafraichir.setEnabled(true);
                lblLastUpdate.setText("Dernière actualisation: " +
                        new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
                JOptionPane.showMessageDialog(PanelOperations.this,
                        "✅ Liste des comptes actualisée avec succès!",
                        "Actualisation",
                        JOptionPane.INFORMATION_MESSAGE);
            });
            refreshTimer.setRepeats(false);
            refreshTimer.start();
        });

        leftPanel.add(btnRafraichir);

        // Barre de progression
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(150, 20));

        // Label de dernière actualisation
        lblLastUpdate = new JLabel("Dernière actualisation: " +
                new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
        lblLastUpdate.setFont(new Font("Arial", Font.PLAIN, 11));
        lblLastUpdate.setForeground(Color.GRAY);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(progressBar, BorderLayout.CENTER);
        panel.add(lblLastUpdate, BorderLayout.EAST);

        return panel;
    }

    private JPanel createDepotRetraitPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel titleLabel = new JLabel("DÉPÔT ET RETRAIT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(70, 130, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        panel.add(titleLabel, gbc);

        // Compte
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Compte:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        comboDepotRetrait = new JComboBox<>();
        comboDepotRetrait.setPreferredSize(new Dimension(350, 35));
        comboDepotRetrait.setFont(new Font("Arial", Font.PLAIN, 14));
        comboDepotRetrait.addActionListener(e -> updateSoldeDepotRetrait());
        panel.add(comboDepotRetrait, gbc);

        // Solde actuel
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Solde actuel:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        lblSoldeDepotRetrait = new JLabel("---");
        lblSoldeDepotRetrait.setFont(new Font("Arial", Font.BOLD, 14));
        lblSoldeDepotRetrait.setForeground(new Color(46, 204, 113));
        panel.add(lblSoldeDepotRetrait, gbc);

        // Montant
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Montant (DH):"), gbc);

        gbc.gridx = 1;
        txtMontantDepotRetrait = new JTextField(15);
        txtMontantDepotRetrait.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(txtMontantDepotRetrait, gbc);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        btnDepot = new JButton("EFFECTUER DÉPÔT");
        btnRetrait = new JButton("EFFECTUER RETRAIT");

        styleButton(btnDepot, new Color(46, 204, 113));
        styleButton(btnRetrait, new Color(241, 196, 15));

        btnDepot.addActionListener(this::effectuerDepot);
        btnRetrait.addActionListener(this::effectuerRetrait);

        buttonPanel.add(btnDepot);
        buttonPanel.add(btnRetrait);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTransfertPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel titleLabel = new JLabel("TRANSFERT ENTRE COMPTES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(70, 130, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        panel.add(titleLabel, gbc);

        // Compte source
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Compte source:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        comboTransfertSource = new JComboBox<>();
        comboTransfertSource.setPreferredSize(new Dimension(350, 35));
        comboTransfertSource.setFont(new Font("Arial", Font.PLAIN, 14));
        comboTransfertSource.addActionListener(e -> updateSoldeTransfert());
        panel.add(comboTransfertSource, gbc);

        // Solde source
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Solde source:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        lblSoldeTransfertSource = new JLabel("---");
        lblSoldeTransfertSource.setFont(new Font("Arial", Font.BOLD, 14));
        lblSoldeTransfertSource.setForeground(new Color(46, 204, 113));
        panel.add(lblSoldeTransfertSource, gbc);

        // Compte destination
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Compte destination:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        comboTransfertDest = new JComboBox<>();
        comboTransfertDest.setPreferredSize(new Dimension(350, 35));
        comboTransfertDest.setFont(new Font("Arial", Font.PLAIN, 14));
        comboTransfertDest.addActionListener(e -> updateSoldeTransfert());
        panel.add(comboTransfertDest, gbc);

        // Solde destination
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Solde destination:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        lblSoldeTransfertDest = new JLabel("---");
        lblSoldeTransfertDest.setFont(new Font("Arial", Font.BOLD, 14));
        lblSoldeTransfertDest.setForeground(new Color(46, 204, 113));
        panel.add(lblSoldeTransfertDest, gbc);

        // Montant
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Montant (DH):"), gbc);

        gbc.gridx = 1;
        txtMontantTransfert = new JTextField(15);
        txtMontantTransfert.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(txtMontantTransfert, gbc);

        // Bouton transfert
        btnTransfert = new JButton("EFFECTUER TRANSFERT");
        styleButton(btnTransfert, new Color(52, 152, 219));
        btnTransfert.setPreferredSize(new Dimension(250, 45));
        btnTransfert.addActionListener(this::effectuerTransfert);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        panel.add(btnTransfert, gbc);

        return panel;
    }

    private JPanel createPaiementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel du haut pour les paiements
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel titleLabel = new JLabel("PAIEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(70, 130, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        topPanel.add(titleLabel, gbc);

        // Compte à débiter
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        topPanel.add(new JLabel("Compte à débiter:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        comboPaiement = new JComboBox<>();
        comboPaiement.setPreferredSize(new Dimension(350, 35));
        comboPaiement.setFont(new Font("Arial", Font.PLAIN, 14));
        comboPaiement.addActionListener(e -> updateSoldePaiement());
        topPanel.add(comboPaiement, gbc);

        // Solde actuel
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        topPanel.add(new JLabel("Solde disponible:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        lblSoldePaiement = new JLabel("---");
        lblSoldePaiement.setFont(new Font("Arial", Font.BOLD, 14));
        lblSoldePaiement.setForeground(new Color(46, 204, 113));
        topPanel.add(lblSoldePaiement, gbc);

        // Bénéficiaire
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        topPanel.add(new JLabel("Bénéficiaire:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtBeneficiaire = new JTextField(20);
        txtBeneficiaire.setFont(new Font("Arial", Font.PLAIN, 14));
        txtBeneficiaire.setToolTipText("Nom du bénéficiaire ou référence");
        topPanel.add(txtBeneficiaire, gbc);

        // Montant
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        topPanel.add(new JLabel("Montant (DH):"), gbc);

        gbc.gridx = 1;
        txtMontantPaiement = new JTextField(15);
        txtMontantPaiement.setFont(new Font("Arial", Font.PLAIN, 14));
        topPanel.add(txtMontantPaiement, gbc);

        // Bouton paiement
        btnPaiement = new JButton("EFFECTUER PAIEMENT");
        // styleButton(btnPaiement, new Color(155, 89, 182));
        styleButton(btnPaiement, new Color(155, 89, 182));
        btnPaiement.setPreferredSize(new Dimension(250, 45));
        btnPaiement.addActionListener(this::effectuerPaiement);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        topPanel.add(btnPaiement, gbc);

        // Panel des paiements rapides enrichi
        JPanel quickPayPanel = createQuickPayPanel();
        gbc.gridy = 6;
        topPanel.add(quickPayPanel, gbc);

        panel.add(topPanel, BorderLayout.NORTH);

        // Panel d'historique des paiements
        JPanel historiquePanel = createHistoriquePanel();
        panel.add(historiquePanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createQuickPayPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180)),
                " PAIEMENTS RAPIDES ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 12),
                new Color(70, 130, 180)));
        panel.setLayout(new GridLayout(3, 4, 10, 10));

        // Catégorie: Logement
        addQuickPayButton(panel, "🏠 Loyer", "Loyer");
        addQuickPayButton(panel, "⚡ Électricité", "Électricité");
        addQuickPayButton(panel, "💧 Eau", "Eau");
        addQuickPayButton(panel, "🔥 Gaz", "Gaz");

        // Catégorie: Communications
        addQuickPayButton(panel, "📱 Téléphone", "Téléphone");
        addQuickPayButton(panel, "🌐 Internet", "Internet");
        addQuickPayButton(panel, "📺 TV", "Télévision");
        addQuickPayButton(panel, "📦 Netflix", "Netflix");

        // Catégorie: Vie quotidienne
        addQuickPayButton(panel, "🛒 Courses", "Courses");
        addQuickPayButton(panel, "⛽ Essence", "Essence");
        addQuickPayButton(panel, "🏥 Santé", "Santé");
        addQuickPayButton(panel, "📚 École", "École");

        // Catégorie: Autres
        addQuickPayButton(panel, "💪 Sport", "Salle de sport");
        addQuickPayButton(panel, "✈️ Voyage", "Voyage");
        addQuickPayButton(panel, "🎁 Cadeau", "Cadeau");
        addQuickPayButton(panel, "💼 Facture", "Facture");

        return panel;
    }

    private void addQuickPayButton(JPanel panel, String text, String beneficiaire) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 11));
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(100, 30));
        btn.addActionListener(e -> {
            txtBeneficiaire.setText(beneficiaire);
        });
        panel.add(btn);
    }

    private JPanel createHistoriquePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180)),
                " HISTORIQUE DES PAIEMENTS ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 12),
                new Color(70, 130, 180)));

        // Création du modèle de table
        String[] columns = { "Date", "Compte", "Bénéficiaire", "Montant", "Statut" };
        modelHistorique = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableHistoriquePaiements = new JTable(modelHistorique);
        tableHistoriquePaiements.setFont(new Font("Arial", Font.PLAIN, 12));
        tableHistoriquePaiements.setRowHeight(25);
        tableHistoriquePaiements.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tableHistoriquePaiements.getTableHeader().setBackground(new Color(70, 130, 180));
        tableHistoriquePaiements.getTableHeader().setForeground(Color.WHITE);

        // Centrer le texte dans les colonnes
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tableHistoriquePaiements.getColumnCount(); i++) {
            tableHistoriquePaiements.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(tableHistoriquePaiements);
        scrollPane.setPreferredSize(new Dimension(800, 200));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel des boutons d'historique
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);

        JButton btnExporter = new JButton("📊 Exporter l'historique");
        btnExporter.setFont(new Font("Arial", Font.BOLD, 12));
        btnExporter.setBackground(new Color(46, 204, 113));
        btnExporter.setForeground(Color.WHITE);
        btnExporter.addActionListener(e -> exporterHistorique());

        JButton btnEffacer = new JButton("🗑️ Effacer l'historique");
        btnEffacer.setFont(new Font("Arial", Font.BOLD, 12));
        btnEffacer.setBackground(new Color(231, 76, 60));
        btnEffacer.setForeground(Color.WHITE);
        btnEffacer.addActionListener(e -> effacerHistorique());

        buttonPanel.add(btnExporter);
        buttonPanel.add(btnEffacer);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createConsultationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel de consultation
        JPanel consultPanel = new JPanel(new GridBagLayout());
        consultPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel titleLabel = new JLabel("CONSULTATION DE COMPTES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(70, 130, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        consultPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        consultPanel.add(new JLabel("Sélectionner un compte:"), gbc);

        gbc.gridx = 1;
        comboConsultation = new JComboBox<>();
        comboConsultation.setPreferredSize(new Dimension(350, 35));
        comboConsultation.setFont(new Font("Arial", Font.PLAIN, 14));
        consultPanel.add(comboConsultation, gbc);

        btnSolde = new JButton("VOIR LE SOLDE");
        styleButton(btnSolde, new Color(52, 73, 94));
        btnSolde.addActionListener(this::consulterSolde);

        gbc.gridx = 2;
        consultPanel.add(btnSolde, gbc);

        panel.add(consultPanel, BorderLayout.NORTH);

        // Zone de résultat
        txtResultat = new JTextArea(15, 50);
        txtResultat.setEditable(false);
        txtResultat.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtResultat.setBackground(new Color(245, 245, 245));

        JScrollPane scrollPane = new JScrollPane(txtResultat);
        scrollPane.setBorder(BorderFactory.createTitledBorder("JOURNAL DES OPÉRATIONS"));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(200, 45));
        button.setBorder(BorderFactory.createRaisedBevelBorder());

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
                button.setFont(new Font("Arial", Font.BOLD, 15));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setFont(new Font("Arial", Font.BOLD, 14));
            }
        });
    }

    private void ajouterPaiementHistorique(String compte, String beneficiaire, double montant, boolean succes) {
        String date = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date());
        String statut = succes ? "✅ Réussi" : "❌ Échoué";

        modelHistorique.insertRow(0, new Object[] {
                date,
                compte,
                beneficiaire,
                String.format("%.2f DH", montant),
                statut
        });

        // Limiter l'historique à 100 entrées
        if (modelHistorique.getRowCount() > 100) {
            modelHistorique.removeRow(modelHistorique.getRowCount() - 1);
        }
    }

    private void exporterHistorique() {
        StringBuilder sb = new StringBuilder();
        sb.append("HISTORIQUE DES PAIEMENTS\n");
        sb.append("Date\tCompte\tBénéficiaire\tMontant\tStatut\n");

        for (int i = 0; i < modelHistorique.getRowCount(); i++) {
            sb.append(modelHistorique.getValueAt(i, 0)).append("\t");
            sb.append(modelHistorique.getValueAt(i, 1)).append("\t");
            sb.append(modelHistorique.getValueAt(i, 2)).append("\t");
            sb.append(modelHistorique.getValueAt(i, 3)).append("\t");
            sb.append(modelHistorique.getValueAt(i, 4)).append("\n");
        }

        // Afficher dans une boîte de dialogue
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Export Historique", JOptionPane.INFORMATION_MESSAGE);
    }

    private void effacerHistorique() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment effacer tout l'historique des paiements ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            modelHistorique.setRowCount(0);
            afficherInformation("Historique des paiements effacé !");
        }
    }

    private void updateSoldeDepotRetrait() {
        if (comboDepotRetrait == null)
            return;
        String compte = (String) comboDepotRetrait.getSelectedItem();
        if (compte != null && !compte.startsWith("---")) {
            String numeroCompte = extraireNumeroCompte(compte);
            if (numeroCompte != null) {
                double solde = gestionCompte.consulterSolde(numeroCompte);
                if (solde >= 0) {
                    lblSoldeDepotRetrait.setText(String.format("%.2f DH", solde));
                    return;
                }
            }
        }
        lblSoldeDepotRetrait.setText("---");
    }

    private void updateSoldePaiement() {
        if (comboPaiement == null)
            return;
        String compte = (String) comboPaiement.getSelectedItem();
        if (compte != null && !compte.startsWith("---")) {
            String numeroCompte = extraireNumeroCompte(compte);
            if (numeroCompte != null) {
                double solde = gestionCompte.consulterSolde(numeroCompte);
                if (solde >= 0) {
                    lblSoldePaiement.setText(String.format("%.2f DH", solde));
                    return;
                }
            }
        }
        lblSoldePaiement.setText("---");
    }

    private void updateSoldeTransfert() {
        // Solde source
        if (comboTransfertSource != null) {
            String source = (String) comboTransfertSource.getSelectedItem();
            if (source != null && !source.startsWith("---")) {
                String numeroSource = extraireNumeroCompte(source);
                if (numeroSource != null) {
                    double soldeSource = gestionCompte.consulterSolde(numeroSource);
                    if (soldeSource >= 0) {
                        lblSoldeTransfertSource.setText(String.format("%.2f DH", soldeSource));
                    } else {
                        lblSoldeTransfertSource.setText("---");
                    }
                } else {
                    lblSoldeTransfertSource.setText("---");
                }
            } else {
                lblSoldeTransfertSource.setText("---");
            }
        }

        // Solde destination
        if (comboTransfertDest != null) {
            String dest = (String) comboTransfertDest.getSelectedItem();
            if (dest != null && !dest.startsWith("---")) {
                String numeroDest = extraireNumeroCompte(dest);
                if (numeroDest != null) {
                    double soldeDest = gestionCompte.consulterSolde(numeroDest);
                    if (soldeDest >= 0) {
                        lblSoldeTransfertDest.setText(String.format("%.2f DH", soldeDest));
                    } else {
                        lblSoldeTransfertDest.setText("---");
                    }
                } else {
                    lblSoldeTransfertDest.setText("---");
                }
            } else {
                lblSoldeTransfertDest.setText("---");
            }
        }
    }

    private void effectuerDepot(ActionEvent e) {
        String compte = (String) comboDepotRetrait.getSelectedItem();
        if (compte == null || compte.startsWith("---")) {
            afficherErreur("Veuillez sélectionner un compte valide !");
            return;
        }

        try {
            double montant = Double.parseDouble(txtMontantDepotRetrait.getText());
            if (montant <= 0) {
                afficherErreur("Le montant doit être positif !");
                return;
            }

            String numeroCompte = extraireNumeroCompte(compte);
            if (numeroCompte == null) {
                afficherErreur("Compte invalide !");
                return;
            }

            if (gestionCompte.deposer(numeroCompte, montant)) {
                afficherSucces(String.format("DÉPÔT de %.2f DH effectué avec succès !", montant));
                loadAllComptes();
                txtMontantDepotRetrait.setText("");
            }
        } catch (NumberFormatException ex) {
            afficherErreur("Veuillez saisir un montant valide !");
        }
    }

    private void effectuerRetrait(ActionEvent e) {
        String compte = (String) comboDepotRetrait.getSelectedItem();
        if (compte == null || compte.startsWith("---")) {
            afficherErreur("Veuillez sélectionner un compte valide !");
            return;
        }

        try {
            double montant = Double.parseDouble(txtMontantDepotRetrait.getText());
            if (montant <= 0) {
                afficherErreur("Le montant doit être positif !");
                return;
            }

            String numeroCompte = extraireNumeroCompte(compte);
            if (numeroCompte == null) {
                afficherErreur("Compte invalide !");
                return;
            }

            if (gestionCompte.retirer(numeroCompte, montant)) {
                afficherSucces(String.format("RETRAIT de %.2f DH effectué avec succès !", montant));
                loadAllComptes();
                txtMontantDepotRetrait.setText("");
            } else {
                afficherErreur("Solde insuffisant !");
            }
        } catch (NumberFormatException ex) {
            afficherErreur("Veuillez saisir un montant valide !");
        }
    }

    private void effectuerTransfert(ActionEvent e) {
        String source = (String) comboTransfertSource.getSelectedItem();
        String destination = (String) comboTransfertDest.getSelectedItem();

        if (source == null || source.startsWith("---") || destination == null || destination.startsWith("---")) {
            afficherErreur("Veuillez sélectionner des comptes valides !");
            return;
        }

        if (source.equals(destination)) {
            afficherErreur("Les comptes source et destination doivent être différents !");
            return;
        }

        try {
            double montant = Double.parseDouble(txtMontantTransfert.getText());
            if (montant <= 0) {
                afficherErreur("Le montant doit être positif !");
                return;
            }

            String numeroSource = extraireNumeroCompte(source);
            String numeroDest = extraireNumeroCompte(destination);

            if (numeroSource == null || numeroDest == null) {
                afficherErreur("Comptes invalides !");
                return;
            }

            if (gestionCompte.transferer(numeroSource, numeroDest, montant)) {
                afficherSucces(String.format("TRANSFERT de %.2f DH effectué avec succès !", montant));
                loadAllComptes();
                txtMontantTransfert.setText("");
            } else {
                afficherErreur("Transfert échoué - Solde insuffisant !");
            }
        } catch (NumberFormatException ex) {
            afficherErreur("Veuillez saisir un montant valide !");
        }
    }

    private void effectuerPaiement(ActionEvent e) {
        String compte = (String) comboPaiement.getSelectedItem();
        String beneficiaire = txtBeneficiaire.getText().trim();

        if (compte == null || compte.startsWith("---")) {
            afficherErreur("Veuillez sélectionner un compte valide !");
            return;
        }

        if (beneficiaire.isEmpty()) {
            afficherErreur("Veuillez saisir le nom du bénéficiaire !");
            return;
        }

        try {
            double montant = Double.parseDouble(txtMontantPaiement.getText());
            if (montant <= 0) {
                afficherErreur("Le montant doit être positif !");
                return;
            }

            String numeroCompte = extraireNumeroCompte(compte);
            if (numeroCompte == null) {
                afficherErreur("Compte invalide !");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("Confirmer le paiement de %.2f DH à %s ?", montant, beneficiaire),
                    "CONFIRMATION DE PAIEMENT",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean succes = gestionCompte.payer(numeroCompte, beneficiaire, montant);

                // Ajouter à l'historique
                ajouterPaiementHistorique(compte, beneficiaire, montant, succes);

                if (succes) {
                    afficherSucces(
                            String.format("PAIEMENT de %.2f DH à %s effectué avec succès !", montant, beneficiaire));
                    loadAllComptes();
                    txtMontantPaiement.setText("");
                    txtBeneficiaire.setText("");
                } else {
                    afficherErreur("Paiement échoué - Solde insuffisant !");
                }
            }
        } catch (NumberFormatException ex) {
            afficherErreur("Veuillez saisir un montant valide !");
        }
    }

    private void consulterSolde(ActionEvent e) {
        String compte = (String) comboConsultation.getSelectedItem();
        if (compte == null || compte.startsWith("---")) {
            afficherErreur("Veuillez sélectionner un compte valide !");
            return;
        }

        String numeroCompte = extraireNumeroCompte(compte);
        if (numeroCompte == null) {
            afficherErreur("Compte invalide !");
            return;
        }

        double solde = gestionCompte.consulterSolde(numeroCompte);
        if (solde >= 0) {
            afficherInformation(String.format("SOLDE du compte %s : %.2f DH", compte, solde));
        }
    }

    private void loadAllComptes() {
        List<Compte> comptes = gestionCompte.listerComptes();

        System.out.println("Chargement de " + comptes.size() + " comptes"); // Debug

        // Mettre à jour tous les combo boxes
        updateComboBox(comboDepotRetrait, comptes);
        updateComboBox(comboTransfertSource, comptes);
        updateComboBox(comboTransfertDest, comptes);
        updateComboBox(comboPaiement, comptes);
        updateComboBox(comboConsultation, comptes);

        // Mettre à jour les soldes
        updateSoldeDepotRetrait();
        updateSoldePaiement();
        updateSoldeTransfert();

        // Mettre à jour le label de dernière actualisation
        lblLastUpdate.setText("Dernière actualisation: " +
                new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
    }

    private void updateComboBox(JComboBox<String> comboBox, List<Compte> comptes) {
        if (comboBox == null) {
            System.out.println("ComboBox est null!"); // Debug
            return;
        }

        String selectedItem = (String) comboBox.getSelectedItem();
        comboBox.removeAllItems();

        if (comptes == null || comptes.isEmpty()) {
            System.out.println("Aucun compte disponible"); // Debug
            comboBox.addItem("--- Aucun compte disponible ---");
        } else {
            for (Compte compte : comptes) {
                String item = String.format("%s - %s %s",
                        compte.getNumeroCompte(),
                        compte.getProprietaire().getPrenom(),
                        compte.getProprietaire().getNom());
                comboBox.addItem(item);
                System.out.println("Ajout du compte: " + item); // Debug
            }
        }

        // Restaurer la sélection si possible
        if (selectedItem != null) {
            for (int i = 0; i < comboBox.getItemCount(); i++) {
                if (comboBox.getItemAt(i).equals(selectedItem)) {
                    comboBox.setSelectedIndex(i);
                    break;
                }
            }
        }

        // Si la liste n'est pas vide, sélectionner le premier élément
        if (comboBox.getItemCount() > 0 && comboBox.getSelectedIndex() == -1) {
            comboBox.setSelectedIndex(0);
        }
    }

    private String extraireNumeroCompte(String item) {
        if (item == null || item.startsWith("---")) {
            return null;
        }
        return item.split(" - ")[0];
    }

    private void afficherSucces(String message) {
        txtResultat.append("✅ " + message + "\n");
        txtResultat.append("────────────────────────────────────────\n");
        txtResultat.setCaretPosition(txtResultat.getDocument().getLength());
        JOptionPane.showMessageDialog(this, message, "SUCCÈS", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherErreur(String message) {
        txtResultat.append("❌ " + message + "\n");
        txtResultat.append("────────────────────────────────────────\n");
        txtResultat.setCaretPosition(txtResultat.getDocument().getLength());
        JOptionPane.showMessageDialog(this, message, "ERREUR", JOptionPane.ERROR_MESSAGE);
    }

    private void afficherInformation(String message) {
        txtResultat.append("ℹ️ " + message + "\n");
        txtResultat.append("────────────────────────────────────────\n");
        txtResultat.setCaretPosition(txtResultat.getDocument().getLength());
    }

    public void rafraichirComptes() {
        loadAllComptes();
    }
}