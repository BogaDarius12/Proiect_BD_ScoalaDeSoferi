package scoala.ui;

import scoala.dao.SedintaPracticaDao;
import scoala.model.InstructorRand;
import scoala.model.SedintaInstructorRand;
import scoala.service.SedintaPracticaService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorProgramPanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"ID", "Data și ora", "Durată (min)", "Cursant", "Categorie", "Vehicul"};

    private final InstructorRand instructor;
    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();
    private final SedintaPracticaService service = new SedintaPracticaService();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<SedintaInstructorRand> toateRandurile = new ArrayList<>();

    public InstructorProgramPanel(InstructorRand instructor) {
        super(new BorderLayout(8, 8));
        this.instructor = instructor;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {40, 130, 100, 160, 80, 240};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnProgrameaza = new JButton("Programează ședință");
        btnProgrameaza.addActionListener(e ->
                new ProgrameazaSedintaDialog(SwingUtilities.getWindowAncestor(this), instructor, this::incarca)
                        .setVisible(true));
        JButton btnFinalizeaza = new JButton("Finalizează lecția");
        btnFinalizeaza.addActionListener(e -> finalizeaza());
        JButton btnAnuleaza = new JButton("Anulează ședința");
        btnAnuleaza.addActionListener(e -> anuleaza());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnProgrameaza);
        butoane.add(btnFinalizeaza);
        butoane.add(btnAnuleaza);
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = sedintaDao.listeazaPentruInstructor(instructor.idInstructor(), "programata", true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea programului:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        int randSelectat = tabel.getSelectedRow();
        Integer idSelectat = (randSelectat >= 0 && randSelectat < model.getRowCount())
                ? (Integer) model.getValueAt(randSelectat, 0) : null;

        model.setRowCount(0);
        int reselectat = -1;
        for (SedintaInstructorRand s : toateRandurile) {
            if (baraCautare.sePotriveste(s.idSedinta(), s.dataOra(), s.durataMinute(),
                    s.cursant(), s.codCategorie(), s.vehicul())) {
                model.addRow(new Object[]{s.idSedinta(), s.dataOra(), s.durataMinute(),
                        s.cursant(), s.codCategorie(), s.vehicul()});
                if (idSelectat != null && s.idSedinta() == idSelectat) {
                    reselectat = model.getRowCount() - 1;
                }
            }
        }
        if (reselectat >= 0) {
            tabel.setRowSelectionInterval(reselectat, reselectat);
        }
        baraCautare.actualizeazaNumarRezultate(model.getRowCount(), toateRandurile.size());
    }

    private Integer idSelectat() {
        int rand = tabel.getSelectedRow();
        if (rand < 0) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi o ședință din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(rand, 0);
    }

    private void finalizeaza() {
        Integer id = idSelectat();
        if (id == null) {
            return;
        }
        new FinalizeazaLectieDialog(SwingUtilities.getWindowAncestor(this), id,
                instructor.idInstructor(), null, null, this::incarca).setVisible(true);
    }

    private void anuleaza() {
        Integer id = idSelectat();
        if (id == null) {
            return;
        }
        int raspuns = JOptionPane.showConfirmDialog(this, "Sigur vrei să anulezi ședința selectată?",
                "Confirmare", JOptionPane.YES_NO_OPTION);
        if (raspuns != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.anuleaza(id);
            incarca();
        } catch (ValidareException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operație imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
