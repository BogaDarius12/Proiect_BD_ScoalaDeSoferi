package scoala;

import scoala.db.Database;
import scoala.service.AuthService;
import scoala.ui.Navigator;

import javax.swing.*;

/**
 * Punctul de intrare al aplicatiei.
 * Pasi: (1) verifica ca fisierul bazei de date exista, (2) se asigura ca exista
 * un administrator, (3) afiseaza fereastra de logare.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorata) {
                // daca nu merge, ramane aspectul implicit Swing
            }

            try {
                Database.verificaFisier();
                new AuthService().asiguraAdminImplicit();
                Navigator.afiseazaLogin();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Aplicatia nu a putut porni:\n" + e.getMessage(),
                        "Eroare", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
