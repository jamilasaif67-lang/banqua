package ui;

import entities.Client;
import entities.Compte;
import entities.CompteCourant;
import services.BanqueService;
import services.GestionCompte;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class PanelComptes extends JPanel {
    private BanqueService banqueService;
    private GestionCompte gestionCompte;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<Client> comboClient;
    private JTextField txtNumero, txtSolde, txtDecouvert;
    private JButton btnOuvrir, btnFermer, btnConsulter, btnActualiser;
    private PanelOperations panelOperations;

    public PanelComptes(BanqueService banqueService, GestionCompte gestionCompte) {
        this.banqueService = banqueService;
        this.gestionCompte = gestionCompte;
        initComponents();
        loadComptes();
        loadClients();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de formulaire vertical centré
        JPanel formPanel = createVerticalFormPanel();

        // Panel des boutons
        JPanel buttonPanel = createVerticalButtonPanel();

        // Panel nord qui contient formulaire + boutons (centré)
        JPanel northPanel = new JPanel(new GridBagLayout());
        northPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 10, 5, 10);

        northPanel.add(formPanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 10, 15, 10);
        northPanel.add(buttonPanel, gbc);

        add(northPanel, BorderLayout.NORTH);

        // Tableau
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createVerticalFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                " OUVRIR UN COMPTE ",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(70, 130, 180)));
        panel.setPreferredSize(new Dimension(550, 320));
        panel.setMaximumSize(new Dimension(550, 320));
        panel.setMinimumSize(new Dimension(550, 320));

        panel.add(Box.createVerticalStrut(15));

        // Champ Client
        JPanel clientPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        clientPanel.setBackground(Color.WHITE);
        JLabel lblClient = new JLabel("Client:");
        lblClient.setFont(new Font("Arial", Font.BOLD, 14));
        lblClient.setPreferredSize(new Dimension(100, 25));

        comboClient = new JComboBox<>();
        comboClient.setFont(new Font("Arial", Font.PLAIN, 14));
        comboClient.setPreferredSize(new Dimension(300, 35));
        comboClient.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                if (value instanceof Client) {
                    Client client = (Client) value;
                    value = client.getPrenom() + " " + client.getNom() + " (ID: " + client.getId() + ")";
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });

        clientPanel.add(lblClient);
        clientPanel.add(comboClient);
        panel.add(clientPanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Numéro de compte
        JPanel numeroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        numeroPanel.setBackground(Color.WHITE);
        JLabel lblNumero = new JLabel("N° Compte:");
        lblNumero.setFont(new Font("Arial", Font.BOLD, 14));
        lblNumero.setPreferredSize(new Dimension(100, 25));
        txtNumero = new JTextField(20);
        txtNumero.setFont(new Font("Arial", Font.PLAIN, 14));
        txtNumero.setPreferredSize(new Dimension(300, 35));
        numeroPanel.add(lblNumero);
        numeroPanel.add(txtNumero);
        panel.add(numeroPanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Solde initial
        JPanel soldePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        soldePanel.setBackground(Color.WHITE);
        JLabel lblSolde = new JLabel("Solde initial:");
        lblSolde.setFont(new Font("Arial", Font.BOLD, 14));
        lblSolde.setPreferredSize(new Dimension(100, 25));
        txtSolde = new JTextField(20);
        txtSolde.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSolde.setPreferredSize(new Dimension(300, 35));
        txtSolde.setText("0.00");
        soldePanel.add(lblSolde);
        soldePanel.add(txtSolde);
        panel.add(soldePanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Découvert autorisé
        JPanel decouvertPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        decouvertPanel.setBackground(Color.WHITE);
        JLabel lblDecouvert = new JLabel("Découvert:");
        lblDecouvert.setFont(new Font("Arial", Font.BOLD, 14));
        lblDecouvert.setPreferredSize(new Dimension(100, 25));
        txtDecouvert = new JTextField(20);
        txtDecouvert.setFont(new Font("Arial", Font.PLAIN, 14));
        txtDecouvert.setPreferredSize(new Dimension(300, 35));
        txtDecouvert.setText("1000.00");
        decouvertPanel.add(lblDecouvert);
        decouvertPanel.add(txtDecouvert);
        panel.add(decouvertPanel);

        panel.add(Box.createVerticalStrut(15));

        return panel;
    }

    private JPanel createVerticalButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

        btnOuvrir = createStyledButton("OUVRIR", new Color(46, 204, 113));
        btnFermer = createStyledButton("FERMER", new Color(231, 76, 60));
        btnConsulter = createStyledButton("CONSULTER", new Color(52, 152, 219));
        btnActualiser = createStyledButton("ACTUALISER", new Color(149, 165, 166));

        btnOuvrir.addActionListener(this::ouvrirCompte);
        btnFermer.addActionListener(this::fermerCompte);
        btnConsulter.addActionListener(this::consulterCompte);
        btnActualiser.addActionListener(e -> {
            loadComptes();
            loadClients();
            JOptionPane.showMessageDialog(this,
                    "✅ Liste des comptes actualisée!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(btnOuvrir);
        panel.add(btnFermer);
        panel.add(btnConsulter);
        panel.add(btnActualiser);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 40));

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

        return button;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 1),
                " LISTE DES COMPTES ",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(70, 130, 180)));

        // Création du modèle de table avec PLUS DE COLONNES
        String[] columns = { "ID", "N° Compte", "Type", "Solde", "Propriétaire", "Date", "Découvert" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(70, 130, 180));
        table.getTableHeader().setForeground(Color.BLACK);
        table.setSelectionBackground(new Color(184, 207, 229));

        // Définir la largeur des colonnes
        table.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(100); // N° Compte
        table.getColumnModel().getColumn(2).setPreferredWidth(80); // Type
        table.getColumnModel().getColumn(3).setPreferredWidth(80); // Solde
        table.getColumnModel().getColumn(4).setPreferredWidth(150); // Propriétaire
        table.getColumnModel().getColumn(5).setPreferredWidth(100); // Date
        table.getColumnModel().getColumn(6).setPreferredWidth(80); // Découvert

        // Centrer le texte dans les cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Renderer spécial pour la colonne Solde (couleur verte)
        DefaultTableCellRenderer soldeRenderer = new DefaultTableCellRenderer();
        soldeRenderer.setHorizontalAlignment(JLabel.CENTER);
        soldeRenderer.setForeground(new Color(46, 204, 113));
        soldeRenderer.setFont(new Font("Arial", Font.BOLD, 12));
        table.getColumnModel().getColumn(3).setCellRenderer(soldeRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(1050, 300));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel d'information
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        infoPanel.setBackground(Color.WHITE);
        JLabel infoLabel = new JLabel(
                "Total des comptes: " + tableModel.getRowCount() + " | Comptes Courants: " + compterComptesCourants());
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        infoLabel.setForeground(new Color(70, 130, 180));
        panel.add(infoPanel, BorderLayout.SOUTH);
        infoPanel.add(infoLabel);

        return panel;
    }

    private int compterComptesCourants() {
        int count = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if ("Compte Courant".equals(tableModel.getValueAt(i, 2))) {
                count++;
            }
        }
        return count;
    }

    private void ouvrirCompte(ActionEvent e) {
        Client client = (Client) comboClient.getSelectedItem();
        if (client == null) {
            JOptionPane.showMessageDialog(this,
                    "❌ Veuillez sélectionner un client!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String numero = txtNumero.getText().trim();
            double solde = Double.parseDouble(txtSolde.getText().trim());
            double decouvert = Double.parseDouble(txtDecouvert.getText().trim());

            if (numero.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "❌ Veuillez saisir un numéro de compte!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Vérifier si le numéro de compte existe déjà
            if (gestionCompte.consulterCompte(numero) != null) {
                JOptionPane.showMessageDialog(this,
                        "❌ Ce numéro de compte existe déjà!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            CompteCourant compte = new CompteCourant(numero, solde, client, decouvert, 50);
            gestionCompte.ouvrirCompte(compte);

            // Rafraîchir l'onglet Opérations
            if (panelOperations != null) {
                panelOperations.rafraichirComptes();
            }

            loadComptes();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "✅ Compte ouvert avec succès!\n" +
                            "Numéro: " + numero + "\n" +
                            "Client: " + client.getPrenom() + " " + client.getNom(),
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "❌ Veuillez saisir des nombres valides!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fermerCompte(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            String id = tableModel.getValueAt(selectedRow, 0).toString();
            String numero = tableModel.getValueAt(selectedRow, 1).toString();
            String proprietaire = tableModel.getValueAt(selectedRow, 4).toString();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vraiment fermer ce compte?\n\n" +
                            "Compte: " + numero + "\n" +
                            "Propriétaire: " + proprietaire,
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                gestionCompte.fermerCompte(numero);

                // Rafraîchir l'onglet Opérations
                if (panelOperations != null) {
                    panelOperations.rafraichirComptes();
                }

                loadComptes();
                JOptionPane.showMessageDialog(this,
                        "✅ Compte fermé avec succès!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ Veuillez sélectionner un compte à fermer!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void consulterCompte(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            String id = tableModel.getValueAt(selectedRow, 0).toString();
            String numero = tableModel.getValueAt(selectedRow, 1).toString();
            String type = tableModel.getValueAt(selectedRow, 2).toString();
            String solde = tableModel.getValueAt(selectedRow, 3).toString();
            String proprietaire = tableModel.getValueAt(selectedRow, 4).toString();
            String date = tableModel.getValueAt(selectedRow, 5).toString();
            String decouvert = tableModel.getValueAt(selectedRow, 6).toString();

            String message = String.format(
                    "╔════════════════════════════════╗\n" +
                            "║     DÉTAILS DU COMPTE          ║\n" +
                            "╠════════════════════════════════╣\n" +
                            "║ ID: %s\n" +
                            "║ N° Compte: %s\n" +
                            "║ Type: %s\n" +
                            "║ Solde: %s\n" +
                            "║ Propriétaire: %s\n" +
                            "║ Date d'ouverture: %s\n" +
                            "║ Découvert: %s\n" +
                            "╚════════════════════════════════╝",
                    id, numero, type, solde, proprietaire, date, decouvert);

            JOptionPane.showMessageDialog(this,
                    message,
                    "Détails du Compte",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ Veuillez sélectionner un compte à consulter!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadComptes() {
        tableModel.setRowCount(0);
        List<Compte> comptes = gestionCompte.listerComptes();

        int id = 1;
        for (Compte compte : comptes) {
            if (compte instanceof CompteCourant) {
                CompteCourant cc = (CompteCourant) compte;
                tableModel.addRow(new Object[] {
                        id++,
                        compte.getNumeroCompte(),
                        compte.getTypeCompte(),
                        String.format("%.2f DH", compte.getSolde()),
                        compte.getProprietaire().getPrenom() + " " + compte.getProprietaire().getNom(),
                        compte.getDateCreation(),
                        String.format("%.2f DH", cc.getDecouvertAutorise())
                });
            }
        }

        // Mettre à jour le compteur
        updateInfoLabel();
    }

    private void loadClients() {
        comboClient.removeAllItems();
        List<Client> clients = banqueService.listerClients();

        if (clients.isEmpty()) {
            comboClient.addItem(null);
        } else {
            for (Client client : clients) {
                comboClient.addItem(client);
            }
        }
    }

    private void clearFields() {
        txtNumero.setText("");
        txtSolde.setText("0.00");
        txtDecouvert.setText("1000.00");
        comboClient.setSelectedIndex(-1);
        table.clearSelection();
    }

    private void updateInfoLabel() {
        // Mettre à jour le label d'information en bas du tableau
        Component[] components = ((JPanel) table.getParent().getParent().getParent()).getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                for (Component c : panel.getComponents()) {
                    if (c instanceof JLabel) {
                        JLabel label = (JLabel) c;
                        if (label.getText().startsWith("Total des comptes")) {
                            label.setText("Total des comptes: " + tableModel.getRowCount() +
                                    " | Comptes Courants: " + compterComptesCourants());
                        }
                    }
                }
            }
        }
    }

    public void setPanelOperations(PanelOperations panelOperations) {
        this.panelOperations = panelOperations;
    }
}