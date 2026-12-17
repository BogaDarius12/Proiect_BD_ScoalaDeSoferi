package scoala.ui;

import scoala.model.CerereInregistrarePlata;
import scoala.model.DosarPlataRand;
import scoala.service.PlataService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.math.RoundingMode;
import java.sql.SQLException;

public class InregistreazaPlataDialog extends JDialog {

    private final DosarPlataRand dosar;
    private final Integer idCursant;
    private final JComboBox<String> comboMetoda;
    private final JTextField campSuma = new JTextField(15);

    private final PlataService service = new PlataService();
    private final Runnable laSucces;

    public InregistreazaPlataDialog(Window parinte, DosarPlataRand dosar, Runnable laSucces) {
        this(parinte, dosar, null, laSucces);
    }

    public InregistreazaPlataDialog(Window parinte, DosarPlataRand dosar, Integer idCursant, Runnable laSucces) {
        super(parinte, idCursant == null ? "Înregistrează plată" : "Efectuează plată", ModalityType.APPLICATION_MODAL);
        this.dosar = dosar;
        this.idCursant = idCursant;
        this.laSucces = laSucces;
        this.comboMetoda = new JComboBox<>(
                (idCursant == null ? PlataService.METODE : PlataService.METODE_ONLINE).toArray(new String[0]));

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

        JButton btnSalveaza = new JButton(idCursant == null ? "Înregistrează" : "Plătește");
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
            if (idCursant == null) {
                service.inregistreaza(cerere);
                JOptionPane.showMessageDialog(this, "Plata a fost înregistrată.");
            } else {
                service.inregistreazaPentruCursant(cerere, idCursant);
                JOptionPane.showMessageDialog(this, "Plata a fost efectuată.");
            }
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
