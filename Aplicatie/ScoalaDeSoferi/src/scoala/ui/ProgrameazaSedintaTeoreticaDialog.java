package scoala.ui;

import scoala.dao.SalaDao;
import scoala.dao.SerieDao;
import scoala.model.CerereSedintaTeoretica;
import scoala.model.Sala;
import scoala.model.Serie;
import scoala.service.SedintaTeoreticaService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class ProgrameazaSedintaTeoreticaDialog extends JDialog {

    private final JComboBox<Serie> comboSerie = new JComboBox<>();
    private final JComboBox<Sala> comboSala = new JComboBox<>();
    private final JTextField campTema = new JTextField(20);
    private final JTextField campData = new JTextField(LocalDate.now().plusDays(1).toString(), 20);
    private final JTextField campOra = new JTextField("18:00", 20);
    private final JTextField campDurata = new JTextField("90", 20);

    private final SedintaTeoreticaService service = new SedintaTeoreticaService();
    private final Runnable laSucces;

    public ProgrameazaSedintaTeoreticaDialog(Window parinte, Runnable laSucces) {
        super(parinte, "Programează ședință teoretică", ModalityType.APPLICATION_MODAL);
        this.laSucces = laSucces;

        incarcaListe();

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Serie *", comboSerie);
        rand = adaugaRand(panou, g, rand, "Sala *", comboSala);
        rand = adaugaRand(panou, g, rand, "Tema *", campTema);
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

    private void incarcaListe() {
        try {
            for (Serie s : new SerieDao().listeaza()) {
                comboSerie.addItem(s);
            }
            for (Sala s : new SalaDao().listeaza()) {
                comboSala.addItem(s);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea seriilor/sălilor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salveaza() {
        CerereSedintaTeoretica cerere = new CerereSedintaTeoretica(
                (Serie) comboSerie.getSelectedItem(),
                (Sala) comboSala.getSelectedItem(),
                campTema.getText(),
                campData.getText(),
                campOra.getText(),
                campDurata.getText());
        try {
            service.programeaza(cerere);
            JOptionPane.showMessageDialog(this, "Ședința teoretică a fost programată.");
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
