package scoala.ui;

import scoala.dao.InstructorDao;
import scoala.model.InstructorRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructoriPanel extends JPanel {

    private static final String[] COLOANE = {"ID", "Nume", "Prenume", "Utilizator", "Atestat"};

    private final InstructorDao instructorDao = new InstructorDao();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<InstructorRand> toateRandurile = new ArrayList<>();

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

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        incarca();
    }

    private void incarca() {
        try {
            toateRandurile = instructorDao.listeaza();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea instructorilor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        model.setRowCount(0);
        for (InstructorRand i : toateRandurile) {
            String atestat = i.atestat() == null ? "" : i.atestat();
            if (baraCautare.sePotriveste(i.idInstructor(), i.nume(), i.prenume(), i.numeUtilizator(), atestat)) {
                model.addRow(new Object[]{i.idInstructor(), i.nume(), i.prenume(), i.numeUtilizator(), atestat});
            }
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
    }
}
