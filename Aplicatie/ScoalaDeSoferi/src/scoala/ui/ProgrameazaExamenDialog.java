package scoala.ui;

import scoala.dao.ExamenDao;
import scoala.model.DosarOptiune;
import scoala.service.ExamenService;
import scoala.service.ValidareException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class ProgrameazaExamenDialog extends JDialog {

    private final ExamenDao examenDao = new ExamenDao();
    private final ExamenService service = new ExamenService();
    private final Runnable laSucces;

    private final JComboBox<DosarOptiune> comboDosar = new JComboBox<>();
    private final JComboBox<String> comboTip = new JComboBox<>(
            ExamenService.TIPURI_EXAMEN.toArray(new String[0]));
    private final JTextField campData = new JTextField(LocalDate.now().plusDays(1).toString(), 20);

    public ProgrameazaExamenDialog(Window parinte, Runnable laSucces) {
        super(parinte, "Programează examen", ModalityType.APPLICATION_MODAL);
        this.laSucces = laSucces;

        comboTip.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof String tip) {
                    setText(ExamenService.etichetaTip(tip));
                }
                return this;
            }
        });

        try {
            for (DosarOptiune d : examenDao.listeazaDosareActive()) {
                comboDosar.addItem(d);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea dosarelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int rand = 0;
        rand = adaugaRand(panou, g, rand, "Dosar activ *", comboDosar);
        rand = adaugaRand(panou, g, rand, "Tip examen *", comboTip);
        adaugaRand(panou, g, rand, "Data * (AAAA-LL-ZZ)", campData);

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

    private void salveaza() {
        try {
            service.programeaza(
                    (DosarOptiune) comboDosar.getSelectedItem(),
                    (String) comboTip.getSelectedItem(),
                    campData.getText()
            );
            JOptionPane.showMessageDialog(this, "Examenul a fost programat.");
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
