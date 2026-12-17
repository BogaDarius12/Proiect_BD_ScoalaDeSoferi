package scoala.ui;

import scoala.dao.SedintaPracticaDao;
import scoala.model.CursantProfil;
import scoala.model.SedintaCursantRand;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tab-ul cursantului "Sedinte practice": toate sedintele lui, cu calificativ si observatiile instructorului. */
public class CursantPracticaPanel extends JPanel implements Reincarcabil {

    private final CursantProfil cursant;
    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Data și ora", "Durată (min)", "Instructor", "Vehicul", "Status", "Calificativ"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea campObservatii = new JTextArea(6, 40);
    private final List<SedintaCursantRand> randuri = new ArrayList<>();

    public CursantPracticaPanel(CursantProfil cursant) {
        super(new BorderLayout(8, 8));
        this.cursant = cursant;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {130, 100, 160, 240, 90, 110};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                afiseazaObservatii();
            }
        });

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnReincarca);

        campObservatii.setEditable(false);
        campObservatii.setLineWrap(true);
        campObservatii.setWrapStyleWord(true);
        JScrollPane zonaObservatii = new JScrollPane(campObservatii);
        zonaObservatii.setBorder(BorderFactory.createTitledBorder("Observațiile instructorului (manevre exersate)"));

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
            for (SedintaCursantRand s : sedintaDao.listeazaPentruCursant(cursant.idCursant())) {
                randuri.add(s);
                model.addRow(new Object[]{s.dataOra(), s.durataMinute(), s.instructor(), s.vehicul(),
                        s.status(), s.calificativ() == null ? "" : s.calificativ()});
            }
            afiseazaObservatii();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor:\n" + e.getMessage(),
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
}
