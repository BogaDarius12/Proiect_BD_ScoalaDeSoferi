package scoala.ui;

import scoala.dao.SedintaPracticaDao;
import scoala.model.InstructorRand;
import scoala.model.SedintaInstructorRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tab-ul "Istoric lectii": lectiile efectuate, cu calificativ si observatii (manevre). */
public class InstructorIstoricPanel extends JPanel implements Reincarcabil {

    private final InstructorRand instructor;
    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Data și ora", "Cursant", "Categorie", "Vehicul", "Calificativ"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea campObservatii = new JTextArea(6, 40);
    /** Aceleasi randuri ca in tabel, pastrate intregi (cu observatii) ca sa le putem afisa jos. */
    private final List<SedintaInstructorRand> randuri = new ArrayList<>();

    public InstructorIstoricPanel(InstructorRand instructor) {
        super(new BorderLayout(8, 8));
        this.instructor = instructor;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {40, 130, 160, 80, 240, 110};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }
        // la selectarea unui rand, observatiile lui apar in caseta de jos
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                afiseazaObservatii();
            }
        });

        JButton btnEditeaza = new JButton("Editează calificativ/observații");
        btnEditeaza.addActionListener(e -> editeaza());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnEditeaza);
        butoane.add(btnReincarca);

        campObservatii.setEditable(false);
        campObservatii.setLineWrap(true);
        campObservatii.setWrapStyleWord(true);
        JScrollPane zonaObservatii = new JScrollPane(campObservatii);
        zonaObservatii.setBorder(BorderFactory.createTitledBorder("Observații (manevre exersate)"));

        add(butoane, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(zonaObservatii, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            randuri.clear();
            model.setRowCount(0);
            for (SedintaInstructorRand s : sedintaDao.listeazaPentruInstructor(
                    instructor.idInstructor(), "efectuata", false)) {
                randuri.add(s);
                model.addRow(new Object[]{s.idSedinta(), s.dataOra(), s.cursant(), s.codCategorie(),
                        s.vehicul(), s.calificativ() == null ? "" : s.calificativ()});
            }
            afiseazaObservatii();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea istoricului:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afiseazaObservatii() {
        int rand = tabel.getSelectedRow();
        if (rand < 0 || rand >= randuri.size()) {
            campObservatii.setText("");
            return;
        }
        String obs = randuri.get(rand).observatii();
        campObservatii.setText(obs == null ? "(fără observații)" : obs);
        campObservatii.setCaretPosition(0);
    }

    private void editeaza() {
        int rand = tabel.getSelectedRow();
        if (rand < 0) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi o lecție din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        SedintaInstructorRand s = randuri.get(rand);
        new FinalizeazaLectieDialog(SwingUtilities.getWindowAncestor(this), s.idSedinta(),
                instructor.idInstructor(), s.calificativ(), s.observatii(), this::incarca).setVisible(true);
    }
}
