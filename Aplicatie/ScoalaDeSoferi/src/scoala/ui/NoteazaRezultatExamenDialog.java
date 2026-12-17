package scoala.ui;

import scoala.model.ExamenRand;
import scoala.service.ExamenService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class NoteazaRezultatExamenDialog extends JDialog {

    private final ExamenService service = new ExamenService();
    private final ExamenRand examen;
    private final Runnable laSucces;
    private final JComboBox<String> comboRezultat = new JComboBox<>(
            ExamenService.REZULTATE.toArray(new String[0]));

    public NoteazaRezultatExamenDialog(Window parinte, ExamenRand examen, Runnable laSucces) {
        super(parinte, "Notează rezultat examen", ModalityType.APPLICATION_MODAL);
        this.examen = examen;
        this.laSucces = laSucces;

        comboRezultat.setSelectedIndex(-1);

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Cursant:", new JLabel(examen.cursant() + " (" + examen.codCategorie() + ")"));
        rand = adaugaRand(panou, g, rand, "Tip examen:", new JLabel(ExamenService.etichetaTip(examen.tipExamen())));
        rand = adaugaRand(panou, g, rand, "Data:", new JLabel(examen.dataExamen()));
        adaugaRand(panou, g, rand, "Rezultat *", comboRezultat);

        JButton btnSalveaza = new JButton("Salvează");
        btnSalveaza.addActionListener(e -> salveaza());
        JButton btnAnuleaza = new JButton("Anulează");
        btnAnuleaza.addActionListener(e -> dispose());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butoane.add(btnAnuleaza);
        butoane.add(btnSalveaza);

        add(panou, BorderLayout.CENTER);
        add(butoane, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnSalveaza);
        pack();
        setLocationRelativeTo(parinte);
    }

    private int adaugaRand(JPanel panou, GridBagConstraints g, int rand, String eticheta, JComponent camp) {
        g.gridy = rand;
        g.gridx = 0;
        panou.add(new JLabel(eticheta), g);
        g.gridx = 1;
        panou.add(camp, g);
        return rand + 1;
    }

    private void salveaza() {
        try {
            service.noteazaRezultat(examen.idExamen(), (String) comboRezultat.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Rezultatul a fost salvat.");
            laSucces.run();
            dispose();
        } catch (ValidareException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Date invalide", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + ex.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
