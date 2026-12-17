package scoala.ui;

import scoala.model.CerereInstructor;
import scoala.service.InstructorService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Formularul de adaugare a unui instructor nou (cont + instructor). */
public class AdaugaInstructorDialog extends JDialog {

    private final JTextField campNume = new JTextField(20);
    private final JTextField campPrenume = new JTextField(20);
    private final JTextField campAtestat = new JTextField(20);
    private final JTextField campUtilizator = new JTextField(20);
    private final JPasswordField campParola = new JPasswordField(20);

    private final InstructorService instructorService = new InstructorService();
    private final Runnable laSucces; // apelat dupa salvare (reincarca tabelul)

    public AdaugaInstructorDialog(Window parinte, Runnable laSucces) {
        super(parinte, "Adaugă instructor", ModalityType.APPLICATION_MODAL);
        this.laSucces = laSucces;

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Nume *", campNume);
        rand = adaugaRand(panou, g, rand, "Prenume *", campPrenume);
        rand = adaugaRand(panou, g, rand, "Atestat", campAtestat);
        rand = adaugaRand(panou, g, rand, "Nume utilizator *", campUtilizator);
        adaugaRand(panou, g, rand, "Parolă inițială *", campParola);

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
        CerereInstructor cerere = new CerereInstructor(
                campUtilizator.getText(), new String(campParola.getPassword()),
                campNume.getText(), campPrenume.getText(), campAtestat.getText());
        try {
            instructorService.adaugaInstructor(cerere);
            JOptionPane.showMessageDialog(this, "Instructor adăugat cu succes.");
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
