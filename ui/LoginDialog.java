package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginDialog extends JDialog {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCancel;
    private boolean succeeded = false;

    public LoginDialog(Frame parent) {
        super(parent, "Connexion", true);
        setLayout(new BorderLayout());
        setSize(350, 200);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Panel principal
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Labels et champs
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Utilisateur:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtUsername = new JTextField(15);
        panel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Mot de passe:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtPassword = new JPasswordField(15);
        panel.add(txtPassword, gbc);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        btnLogin = new JButton("Connexion");
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());

                // Vérification simple
                if (username.equals("admin") && password.equals("admin")) {
                    succeeded = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(LoginDialog.this,
                            "Nom d'utilisateur ou mot de passe incorrect!",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    txtUsername.setText("");
                    txtPassword.setText("");
                }
            }
        });

        btnCancel = new JButton("Annuler");
        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                succeeded = false;
                dispose();
            }
        });

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Pour que le bouton Connexion réponde à Enter
        getRootPane().setDefaultButton(btnLogin);
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}