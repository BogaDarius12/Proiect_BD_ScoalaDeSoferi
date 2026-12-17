package scoala.ui;

import scoala.service.IndisponibilitateService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/** Formularul de adaugare a unui interval de indisponibilitate. */
public class AdaugaIndisponibilitateDialog extends JDialog {

    private final JTextField campData = new JTextField(LocalDate.now().plusDays(1).toString(), 20);
    private final JTextField campDeLa = new JTextField("08:00", 20);
    private final JTextField campPanaLa = new JTextField("12:00", 20);
    private final JTextField campMotiv = new JTextField(20);

    private final IndisponibilitateService service = new IndisponibilitateService();
    private final boolean pentruInstructor;
    private final int idProprietar;
    private final Runnable laSucces;

    public AdaugaIndisponibilitateDialog(Window parinte, boolean pentruInstructor, int idProprietar,
                                         Runnable laSucces) {
        super(parinte, "Adaugă indisponibilitate", ModalityType.APPLICATION_MODAL);
        this.pentruInstructor = pentruInstructor;
        this.idProprietar = idProprietar;
        this.laSucces = laSucces;

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Data * (AAAA-LL-ZZ)", campData);
        rand = adaugaRand(panou, g, rand, "De la ora * (HH:MM)", campDeLa);
        rand = adaugaRand(panou, g, rand, "Până la ora * (HH:MM)", campPanaLa);
        adaugaRand(panou, g, rand, "Motiv", campMotiv);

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
            service.adauga(pentruInstructor, idProprietar, campData.getText(), campDeLa.getText(),
                    campPanaLa.getText(), campMotiv.getText());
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
