package scoala.ui;

import scoala.service.LectieService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Dialogul prin care instructorul incheie o lectie (calificativ + observatii/manevre)
 * sau editeaza datele unei lectii deja incheiate.
 */
public class FinalizeazaLectieDialog extends JDialog {

    private final JComboBox<String> comboCalificativ = new JComboBox<>(LectieService.CALIFICATIVE);
    private final JTextArea campObservatii = new JTextArea(7, 32);

    private final LectieService service = new LectieService();
    private final int idSedinta;
    private final int idInstructor;
    private final Runnable laSucces;

    public FinalizeazaLectieDialog(Window parinte, int idSedinta, int idInstructor,
                                   String calificativInitial, String observatiiInitiale, Runnable laSucces) {
        super(parinte, "Finalizează lecția", ModalityType.APPLICATION_MODAL);
        this.idSedinta = idSedinta;
        this.idInstructor = idInstructor;
        this.laSucces = laSucces;

        // fara calificativ implicit, ca instructorul sa aleaga constient
        comboCalificativ.setSelectedItem(calificativInitial);
        if (calificativInitial == null) {
            comboCalificativ.setSelectedIndex(-1);
        }
        campObservatii.setText(observatiiInitiale == null ? "" : observatiiInitiale);
        campObservatii.setLineWrap(true);
        campObservatii.setWrapStyleWord(true);

        JPanel panou = new JPanel(new BorderLayout(8, 8));
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel sus = new JPanel(new BorderLayout(8, 0));
        sus.add(new JLabel("Calificativ *"), BorderLayout.WEST);
        sus.add(comboCalificativ, BorderLayout.CENTER);

        JPanel centru = new JPanel(new BorderLayout(0, 4));
        centru.add(new JLabel("Observații (manevre exersate, greșeli, recomandări)"), BorderLayout.NORTH);
        centru.add(new JScrollPane(campObservatii), BorderLayout.CENTER);

        panou.add(sus, BorderLayout.NORTH);
        panou.add(centru, BorderLayout.CENTER);

        JButton btnSalveaza = new JButton("Salvează");
        btnSalveaza.addActionListener(e -> salveaza());
        JButton btnAnuleaza = new JButton("Anulează");
        btnAnuleaza.addActionListener(e -> dispose());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butoane.add(btnAnuleaza);
        butoane.add(btnSalveaza);

        add(panou, BorderLayout.CENTER);
        add(butoane, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parinte);
    }

    private void salveaza() {
        try {
            service.finalizeaza(idSedinta, idInstructor,
                    (String) comboCalificativ.getSelectedItem(), campObservatii.getText());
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
