package scoala.ui;

import scoala.model.Cont;

import javax.swing.*;
import java.awt.*;

/**
 * Baza comuna a celor 3 dashboard-uri: bara de sus (utilizator + deconectare)
 * si o zona centrala goala, pe care fiecare dashboard o completeaza.
 */
public abstract class DashboardFrame extends JFrame {

    protected final Cont cont;
    /** Zona in care fiecare dashboard isi pune continutul (tab-uri, tabele etc.). */
    protected final JPanel zonaContinut = new JPanel(new BorderLayout());

    protected DashboardFrame(Cont cont, String titlu) {
        super("Școala de șoferi - " + titlu);
        this.cont = cont;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);

        JLabel info = new JLabel("Conectat ca: " + cont.numeUtilizator()
                + " (" + cont.rol().eticheta() + ")");
        JButton btnDeconectare = new JButton("Deconectare");
        btnDeconectare.addActionListener(e -> Navigator.afiseazaLogin());

        JPanel bara = new JPanel(new BorderLayout());
        bara.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bara.add(info, BorderLayout.WEST);
        bara.add(btnDeconectare, BorderLayout.EAST);

        add(bara, BorderLayout.NORTH);
        add(zonaContinut, BorderLayout.CENTER);
    }

    /** Text temporar pentru dashboard-urile inca goale. */
    protected void afiseazaPlaceholder(String text) {
        zonaContinut.add(new JLabel(text, SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
