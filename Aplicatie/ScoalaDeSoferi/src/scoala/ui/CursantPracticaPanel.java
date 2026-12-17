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

public class CursantPracticaPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"Data și ora", "Durată (min)", "Instructor", "Vehicul",
            "Status", "Calificativ"};
    private static final String[] COLOANE_CAUTARE = {"Data și ora", "Durată (min)", "Instructor",
            "Vehicul", "Status", "Calificativ", "Observații"};

    private final CursantProfil cursant;
    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea campObservatii = new JTextArea(6, 40);
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE_CAUTARE, this::aplicaFiltru);
    private List<SedintaCursantRand> toateRandurile = new ArrayList<>();
    private final List<SedintaCursantRand> randuri = new ArrayList<>();
    private boolean actualizezTabel;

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
            if (!e.getValueIsAdjusting() && !actualizezTabel) {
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

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(zonaObservatii, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = sedintaDao.listeazaPentruCursant(cursant.idCursant());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        int randSelectat = tabel.getSelectedRow();
        SedintaCursantRand anterioara = (randSelectat >= 0 && randSelectat < randuri.size())
                ? randuri.get(randSelectat) : null;

        actualizezTabel = true;
        try {
            randuri.clear();
            model.setRowCount(0);
            int reselectat = -1;
            for (SedintaCursantRand s : toateRandurile) {
                String calificativ = s.calificativ() == null ? "" : s.calificativ();
                String observatii = s.observatii() == null ? "" : s.observatii();
                if (baraCautare.sePotriveste(s.dataOra(), s.durataMinute(), s.instructor(),
                        s.vehicul(), s.status(), calificativ, observatii)) {
                    randuri.add(s);
                    model.addRow(new Object[]{s.dataOra(), s.durataMinute(), s.instructor(),
                            s.vehicul(), s.status(), calificativ});
                    if (s.equals(anterioara)) {
                        reselectat = randuri.size() - 1;
                    }
                }
            }
            if (reselectat >= 0) {
                tabel.setRowSelectionInterval(reselectat, reselectat);
            }
        } finally {
            actualizezTabel = false;
        }
        baraCautare.actualizeazaNumarRezultate(randuri.size(), toateRandurile.size());
        afiseazaObservatii();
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
