// package banque;  // Décommentez selon votre structure

import ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Lancement de l'interface graphique
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Look and feel moderne
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                new MainFrame().setVisible(true);
            }
        });
    }
}