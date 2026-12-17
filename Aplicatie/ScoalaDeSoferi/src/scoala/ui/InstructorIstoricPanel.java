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

public class InstructorIstoricPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"ID", "Data și ora", "Cursant", "Categorie", "Vehicul", "Calificativ"};
    private static final String[] COLOANE_CAUTARE = {"ID", "Data și ora", "Cursant", "Categorie",
            "Vehicul", "Calificativ", "Observații"};

    private final InstructorRand instructor;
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
    private List<SedintaInstructorRand> toateRandurile = new ArrayList<>();
    private final List<SedintaInstructorRand> randuri = new ArrayList<>();
    private boolean actualizezTabel;

    public InstructorIstoricPanel(InstructorRand instructor) {
        super(new BorderLayout(8, 8));
        this.instructor = instructor;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {40, 130, 160, 80, 240, 110};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !actualizezTabel) {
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

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(zonaObservatii, BorderLayout.SOUTH);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = sedintaDao.listeazaPentruInstructor(instructor.idInstructor(), "efectuata", false);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea istoricului:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        int randSelectat = tabel.getSelectedRow();
        Integer idSelectat = (randSelectat >= 0 && randSelectat < randuri.size())
                ? randuri.get(randSelectat).idSedinta() : null;

        actualizezTabel = true;
        try {
            randuri.clear();
            model.setRowCount(0);
            int reselectat = -1;
            for (SedintaInstructorRand s : toateRandurile) {
                String calificativ = s.calificativ() == null ? "" : s.calificativ();
                String observatii = s.observatii() == null ? "" : s.observatii();
                if (baraCautare.sePotriveste(s.idSedinta(), s.dataOra(), s.cursant(),
                        s.codCategorie(), s.vehicul(), calificativ, observatii)) {
                    randuri.add(s);
                    model.addRow(new Object[]{s.idSedinta(), s.dataOra(), s.cursant(),
                            s.codCategorie(), s.vehicul(), calificativ});
                    if (idSelectat != null && s.idSedinta() == idSelectat) {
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

    private void editeaza() {
        int rand = tabel.getSelectedRow();
        if (rand < 0 || rand >= randuri.size()) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi o lecție din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        SedintaInstructorRand s = randuri.get(rand);
        new FinalizeazaLectieDialog(SwingUtilities.getWindowAncestor(this), s.idSedinta(),
                instructor.idInstructor(), s.calificativ(), s.observatii(), this::incarca).setVisible(true);
    }
}
