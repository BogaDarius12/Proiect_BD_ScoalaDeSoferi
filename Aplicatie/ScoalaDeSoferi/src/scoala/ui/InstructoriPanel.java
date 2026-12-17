package scoala.ui;

import scoala.dao.InstructorDao;
import scoala.model.InstructorRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Tab-ul "Instructori": lista instructorilor + buton pentru adaugarea unuia nou. */
public class InstructoriPanel extends JPanel {

    private final InstructorDao instructorDao = new InstructorDao();

    // tabel needitabil (celulele nu se pot modifica de mana)
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nume", "Prenume", "Utilizator", "Atestat"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };

    public InstructoriPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAdauga = new JButton("Adaugă instructor");
        btnAdauga.addActionListener(e ->
                new AdaugaInstructorDialog(SwingUtilities.getWindowAncestor(this), this::incarca)
                        .setVisible(true));
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnAdauga);
        butoane.add(btnReincarca);

        add(butoane, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        incarca();
    }

    /** Reincarca tabelul din baza de date. */
    private void incarca() {
        try {
            model.setRowCount(0);
            for (InstructorRand i : instructorDao.listeaza()) {
                model.addRow(new Object[]{i.idInstructor(), i.nume(), i.prenume(),
                        i.numeUtilizator(), i.atestat() == null ? "" : i.atestat()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea instructorilor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
