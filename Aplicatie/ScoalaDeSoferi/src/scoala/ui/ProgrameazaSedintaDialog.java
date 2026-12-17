package scoala.ui;

import scoala.dao.DosarDao;
import scoala.dao.InstructorDao;
import scoala.dao.VehiculDao;
import scoala.model.CerereSedintaPractica;
import scoala.model.DosarOptiune;
import scoala.model.InstructorRand;
import scoala.model.Vehicul;
import scoala.service.SedintaPracticaService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Formularul de programare a unei sedinte practice.
 * Folosit de administrator (poate alege orice instructor) si de instructor
 * (instructorul este fixat pe contul lui si nu poate fi schimbat).
 */
public class ProgrameazaSedintaDialog extends JDialog {

    private final JComboBox<DosarOptiune> comboDosar = new JComboBox<>();
    private final JComboBox<InstructorRand> comboInstructor = new JComboBox<>();
    private final JComboBox<Vehicul> comboVehicul = new JComboBox<>();
    // valori implicite: ziua urmatoare, ora 10:00, o ora
    private final JTextField campData = new JTextField(LocalDate.now().plusDays(1).toString(), 20);
    private final JTextField campOra = new JTextField("10:00", 20);
    private final JTextField campDurata = new JTextField("60", 20);

    private final SedintaPracticaService service = new SedintaPracticaService();
    private final InstructorRand instructorFix; // null = administrator (alege liber)
    private final Runnable laSucces;            // apelat dupa salvare (reincarca tabelul)

    /** Varianta pentru administrator. */
    public ProgrameazaSedintaDialog(Window parinte, Runnable laSucces) {
        this(parinte, null, laSucces);
    }

    /** Varianta pentru instructor: instructorul este cel dat si nu poate fi schimbat. */
    public ProgrameazaSedintaDialog(Window parinte, InstructorRand instructorFix, Runnable laSucces) {
        super(parinte, "Programează ședință practică", ModalityType.APPLICATION_MODAL);
        this.instructorFix = instructorFix;
        this.laSucces = laSucces;

        incarcaListe();

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Cursant (dosar activ) *", comboDosar);
        rand = adaugaRand(panou, g, rand, "Instructor *", comboInstructor);
        rand = adaugaRand(panou, g, rand, "Vehicul *", comboVehicul);
        rand = adaugaRand(panou, g, rand, "Data * (AAAA-LL-ZZ)", campData);
        rand = adaugaRand(panou, g, rand, "Ora * (HH:MM)", campOra);
        adaugaRand(panou, g, rand, "Durata * (minute)", campDurata);

        JButton btnSalveaza = new JButton("Programează");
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

    /** Umple listele derulante din baza de date. */
    private void incarcaListe() {
        try {
            for (DosarOptiune d : new DosarDao().listeazaActive()) {
                comboDosar.addItem(d);
            }
            if (instructorFix != null) {
                comboInstructor.addItem(instructorFix);
                comboInstructor.setEnabled(false);
            } else {
                for (InstructorRand i : new InstructorDao().listeaza()) {
                    comboInstructor.addItem(i);
                }
            }
            for (Vehicul v : new VehiculDao().listeaza()) {
                comboVehicul.addItem(v);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea listelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salveaza() {
        CerereSedintaPractica cerere = new CerereSedintaPractica(
                (DosarOptiune) comboDosar.getSelectedItem(),
                (InstructorRand) comboInstructor.getSelectedItem(),
                (Vehicul) comboVehicul.getSelectedItem(),
                campData.getText(), campOra.getText(), campDurata.getText());
        try {
            service.programeaza(cerere);
            JOptionPane.showMessageDialog(this, "Ședința a fost programată.");
            laSucces.run();
            dispose();
        } catch (ValidareException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Programare imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + ex.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
