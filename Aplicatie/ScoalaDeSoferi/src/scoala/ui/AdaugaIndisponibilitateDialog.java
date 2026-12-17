package scoala.ui;

import scoala.model.PersoanaOptiune;
import scoala.service.IndisponibilitateService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Formularul de adaugare a unui interval de indisponibilitate.
 * Pentru cursant/instructor persoana este fixa (contul logat); pentru administrator
 * formularul are in plus o lista din care se alege persoana.
 */
public class AdaugaIndisponibilitateDialog extends JDialog {

    private final JTextField campData = new JTextField(LocalDate.now().plusDays(1).toString(), 20);
    private final JTextField campDeLa = new JTextField("08:00", 20);
    private final JTextField campPanaLa = new JTextField("12:00", 20);
    private final JTextField campMotiv = new JTextField(20);

    private final IndisponibilitateService service = new IndisponibilitateService();
    private final PersoanaOptiune persoanaFixa;               // null daca se alege din lista
    private final JComboBox<PersoanaOptiune> comboPersoana;   // null daca persoana este fixa
    private final Runnable laSucces;

    /** Varianta pentru cursant/instructor: persoana este cea logata. */
    public AdaugaIndisponibilitateDialog(Window parinte, boolean pentruInstructor, int idProprietar,
                                         Runnable laSucces) {
        this(parinte, new PersoanaOptiune(pentruInstructor, idProprietar, ""), null, laSucces);
    }

    /** Varianta pentru administrator: persoana se alege dintr-o lista. */
    public AdaugaIndisponibilitateDialog(Window parinte, List<PersoanaOptiune> persoane, Runnable laSucces) {
        this(parinte, null, persoane, laSucces);
    }

    private AdaugaIndisponibilitateDialog(Window parinte, PersoanaOptiune persoanaFixa,
                                          List<PersoanaOptiune> persoane, Runnable laSucces) {
        super(parinte, "Adaugă indisponibilitate", ModalityType.APPLICATION_MODAL);
        this.persoanaFixa = persoanaFixa;
        this.comboPersoana = persoane == null ? null
                : new JComboBox<>(persoane.toArray(new PersoanaOptiune[0]));
        this.laSucces = laSucces;

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        if (comboPersoana != null) {
            rand = adaugaRand(panou, g, rand, "Persoană *", comboPersoana);
        }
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
        PersoanaOptiune persoana = comboPersoana != null
                ? (PersoanaOptiune) comboPersoana.getSelectedItem() : persoanaFixa;
        if (persoana == null) {
            JOptionPane.showMessageDialog(this, "Alege o persoană.", "Date invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            service.adauga(persoana.instructor(), persoana.id(), campData.getText(), campDeLa.getText(),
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
