package scoala.ui;

import scoala.model.CerereInregistrarePlata;
import scoala.model.DosarPlataRand;
import scoala.service.PlataService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.math.RoundingMode;
import java.sql.SQLException;

/** Formularul de inregistrare a unei plati pentru dosarul selectat. */
public class InregistreazaPlataDialog extends JDialog {

    private final DosarPlataRand dosar;
    private final JComboBox<String> comboMetoda = new JComboBox<>(PlataService.METODE.toArray(new String[0]));
    private final JTextField campSuma = new JTextField(15);

    private final PlataService service = new PlataService();
    private final Runnable laSucces; // apelat dupa salvare (reincarca tabelele)

    public InregistreazaPlataDialog(Window parinte, DosarPlataRand dosar, Runnable laSucces) {
        super(parinte, "Înregistrează plată", ModalityType.APPLICATION_MODAL);
        this.dosar = dosar;
        this.laSucces = laSucces;

        // valoare implicita: tot restul de plata (administratorul o poate modifica)
        if (dosar.rest().signum() > 0) {
            campSuma.setText(dosar.rest().setScale(2, RoundingMode.HALF_UP).toPlainString());
        }

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Cursant", new JLabel(dosar.cursant()));
        rand = adaugaRand(panou, g, rand, "Categorie", new JLabel(dosar.codCategorie()));
        rand = adaugaRand(panou, g, rand, "Preț / plătit", new JLabel(
                PlataService.lei(dosar.pret()) + " / " + PlataService.lei(dosar.platit())));
        rand = adaugaRand(panou, g, rand, "Rest de plată", new JLabel(PlataService.lei(dosar.rest())));
        rand = adaugaRand(panou, g, rand, "Metodă *", comboMetoda);
        adaugaRand(panou, g, rand, "Sumă (RON) *", campSuma);

        JButton btnSalveaza = new JButton("Înregistrează");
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
        CerereInregistrarePlata cerere = new CerereInregistrarePlata(
                dosar, (String) comboMetoda.getSelectedItem(), campSuma.getText());
        try {
            service.inregistreaza(cerere);
            JOptionPane.showMessageDialog(this, "Plata a fost înregistrată.");
            laSucces.run();
            dispose();
        } catch (ValidareException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Plată imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + ex.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
