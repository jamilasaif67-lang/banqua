package ui;

import entities.Client;
import services.BanqueService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class PanelClients extends JPanel {
    private BanqueService banqueService;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtNom, txtPrenom, txtEmail, txtTelephone, txtAdresse;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnEffacer;

    public PanelClients(BanqueService banqueService) {
        this.banqueService = banqueService;
        initComponents();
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
        gbc.anchor = GridBagConstraints.CENTER; // Centrage horizontal
        gbc.insets = new Insets(10, 10, 5, 10);

        // Ajouter le formulaire centré
        northPanel.add(formPanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 10, 15, 10);
        // Ajouter les boutons centrés sous le formulaire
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
                " INFORMATIONS DU CLIENT ",
                TitledBorder.CENTER, // Titre centré
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(70, 130, 180)));
        panel.setPreferredSize(new Dimension(500, 280));
        panel.setMaximumSize(new Dimension(500, 280));
        panel.setMinimumSize(new Dimension(500, 280));

        // Espacement
        panel.add(Box.createVerticalStrut(15));

        // Champ Nom
        JPanel nomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        nomPanel.setBackground(Color.WHITE);
        JLabel lblNom = new JLabel("Nom:");
        lblNom.setFont(new Font("Arial", Font.BOLD, 14));
        lblNom.setPreferredSize(new Dimension(80, 25));
        txtNom = new JTextField(20);
        txtNom.setFont(new Font("Arial", Font.PLAIN, 14));
        txtNom.setPreferredSize(new Dimension(300, 35));
        nomPanel.add(lblNom);
        nomPanel.add(txtNom);
        panel.add(nomPanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Prénom
        JPanel prenomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        prenomPanel.setBackground(Color.WHITE);
        JLabel lblPrenom = new JLabel("Prénom:");
        lblPrenom.setFont(new Font("Arial", Font.BOLD, 14));
        lblPrenom.setPreferredSize(new Dimension(80, 25));
        txtPrenom = new JTextField(20);
        txtPrenom.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPrenom.setPreferredSize(new Dimension(300, 35));
        prenomPanel.add(lblPrenom);
        prenomPanel.add(txtPrenom);
        panel.add(prenomPanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Email
        JPanel emailPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        emailPanel.setBackground(Color.WHITE);
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(new Font("Arial", Font.BOLD, 14));
        lblEmail.setPreferredSize(new Dimension(80, 25));
        txtEmail = new JTextField(20);
        txtEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        txtEmail.setPreferredSize(new Dimension(300, 35));
        emailPanel.add(lblEmail);
        emailPanel.add(txtEmail);
        panel.add(emailPanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Téléphone
        JPanel telephonePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        telephonePanel.setBackground(Color.WHITE);
        JLabel lblTelephone = new JLabel("Téléphone:");
        lblTelephone.setFont(new Font("Arial", Font.BOLD, 14));
        lblTelephone.setPreferredSize(new Dimension(80, 25));
        txtTelephone = new JTextField(20);
        txtTelephone.setFont(new Font("Arial", Font.PLAIN, 14));
        txtTelephone.setPreferredSize(new Dimension(300, 35));
        telephonePanel.add(lblTelephone);
        telephonePanel.add(txtTelephone);
        panel.add(telephonePanel);
        panel.add(Box.createVerticalStrut(8));

        // Champ Adresse
        JPanel adressePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        adressePanel.setBackground(Color.WHITE);
        JLabel lblAdresse = new JLabel("Adresse:");
        lblAdresse.setFont(new Font("Arial", Font.BOLD, 14));
        lblAdresse.setPreferredSize(new Dimension(80, 25));
        txtAdresse = new JTextField(20);
        txtAdresse.setFont(new Font("Arial", Font.PLAIN, 14));
        txtAdresse.setPreferredSize(new Dimension(300, 35));
        adressePanel.add(lblAdresse);
        adressePanel.add(txtAdresse);
        panel.add(adressePanel);

        panel.add(Box.createVerticalStrut(15));

        return panel;
    }

    private JPanel createVerticalButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

        btnAjouter = createStyledButton("AJOUTER", new Color(46, 204, 113));
        btnModifier = createStyledButton("MODIFIER", new Color(52, 152, 219));
        btnSupprimer = createStyledButton("SUPPRIMER", new Color(231, 76, 60));
        btnEffacer = createStyledButton("EFFACER", new Color(149, 165, 166));

        btnAjouter.addActionListener(this::ajouterClient);
        btnModifier.addActionListener(this::modifierClient);
        btnSupprimer.addActionListener(this::supprimerClient);
        btnEffacer.addActionListener(e -> clearFields());

        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnEffacer);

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
                " LISTE DES CLIENTS ",
                TitledBorder.CENTER, // Titre centré
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                new Color(70, 130, 180)));

        // Création du modèle de table
        String[] columns = { "ID", "Nom", "Prénom", "Email", "Téléphone", "Adresse" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(70, 130, 180));
        table.getTableHeader().setForeground(Color.BLACK);
        table.setSelectionBackground(new Color(184, 207, 229));

        // Centrer le texte dans les cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Sélection d'une ligne pour modification
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFieldsFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(950, 300));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel d'information
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        infoPanel.setBackground(Color.WHITE);
        JLabel infoLabel = new JLabel("Total des clients: " + tableModel.getRowCount());
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        infoLabel.setForeground(new Color(70, 130, 180));
        infoPanel.add(infoLabel);
        panel.add(infoPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void ajouterClient(ActionEvent e) {
        if (validateFields()) {
            Client client = new Client(
                    0,
                    txtNom.getText().trim(),
                    txtPrenom.getText().trim(),
                    txtEmail.getText().trim(),
                    txtTelephone.getText().trim(),
                    txtAdresse.getText().trim());
            banqueService.ajouterClient(client);
            loadClients();
            clearFields();
            JOptionPane.showMessageDialog(this,
                    "✅ Client ajouté avec succès!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void modifierClient(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Client client = new Client(
                    id,
                    txtNom.getText().trim(),
                    txtPrenom.getText().trim(),
                    txtEmail.getText().trim(),
                    txtTelephone.getText().trim(),
                    txtAdresse.getText().trim());
            banqueService.modifierClient(id, client);
            loadClients();
            JOptionPane.showMessageDialog(this,
                    "✅ Client modifié avec succès!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ Veuillez sélectionner un client à modifier!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerClient(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vraiment supprimer ce client?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                banqueService.supprimerClient(id);
                loadClients();
                clearFields();
                JOptionPane.showMessageDialog(this,
                        "✅ Client supprimé avec succès!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ Veuillez sélectionner un client à supprimer!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadClients() {
        tableModel.setRowCount(0);
        List<Client> clients = banqueService.listerClients();
        for (Client client : clients) {
            tableModel.addRow(new Object[] {
                    client.getId(),
                    client.getNom(),
                    client.getPrenom(),
                    client.getEmail(),
                    client.getTelephone(),
                    client.getAdresse()
            });
        }

        // Mettre à jour le compteur
        updateInfoLabel();
    }

    private void fillFieldsFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            txtNom.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPrenom.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtTelephone.setText(
                    tableModel.getValueAt(selectedRow, 4) != null ? tableModel.getValueAt(selectedRow, 4).toString()
                            : "");
            txtAdresse.setText(
                    tableModel.getValueAt(selectedRow, 5) != null ? tableModel.getValueAt(selectedRow, 5).toString()
                            : "");
        }
    }

    private void clearFields() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtEmail.setText("");
        txtTelephone.setText("");
        txtAdresse.setText("");
        table.clearSelection();
    }

    private boolean validateFields() {
        if (txtNom.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "❌ Le champ 'Nom' est obligatoire!",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
            txtNom.requestFocus();
            return false;
        }
        if (txtPrenom.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "❌ Le champ 'Prénom' est obligatoire!",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
            txtPrenom.requestFocus();
            return false;
        }
        if (txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "❌ Le champ 'Email' est obligatoire!",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
            txtEmail.requestFocus();
            return false;
        }
        if (!txtEmail.getText().contains("@") || !txtEmail.getText().contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "❌ Format d'email invalide!",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
            txtEmail.requestFocus();
            return false;
        }
        return true;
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
                        if (label.getText().startsWith("Total des clients")) {
                            label.setText("Total des clients: " + tableModel.getRowCount());
                        }
                    }
                }
            }
        }
    }
}