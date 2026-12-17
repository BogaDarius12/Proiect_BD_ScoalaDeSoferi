package scoala.ui;

import scoala.dao.SedintaPracticaDao;
import scoala.model.SedintaPracticaRand;
import scoala.service.SedintaPracticaService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SedintePracticePanel extends JPanel {

    private static final String[] COLOANE = {"ID", "Data și ora", "Durată (min)", "Cursant", "Categorie",
            "Instructor", "Vehicul", "Status", "Calificativ"};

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
    private List<SedintaPracticaRand> toateRandurile = new ArrayList<>();

    public SedintePracticePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {40, 130, 100, 140, 80, 140, 230, 90, 100};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnProgrameaza = new JButton("Programează ședință");
        btnProgrameaza.addActionListener(e ->
                new ProgrameazaSedintaDialog(SwingUtilities.getWindowAncestor(this), this::incarca)
                        .setVisible(true));
        JButton btnAnuleaza = new JButton("Anulează ședința");
        btnAnuleaza.addActionListener(e -> anuleaza());
        JButton btnEfectuata = new JButton("Marchează efectuată");
        btnEfectuata.addActionListener(e -> marcheazaEfectuata());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnProgrameaza);
        butoane.add(btnAnuleaza);
        butoane.add(btnEfectuata);
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    private void incarca() {
        try {
            toateRandurile = sedintaDao.listeaza();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor:\n" + e.getMessage(),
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
        for (SedintaPracticaRand s : toateRandurile) {
            String calificativ = s.calificativ() == null ? "" : s.calificativ();
            if (baraCautare.sePotriveste(s.idSedinta(), s.dataOra(), s.durataMinute(), s.cursant(),
                    s.codCategorie(), s.instructor(), s.vehicul(), s.status(), calificativ)) {
                model.addRow(new Object[]{s.idSedinta(), s.dataOra(), s.durataMinute(), s.cursant(),
                        s.codCategorie(), s.instructor(), s.vehicul(), s.status(), calificativ});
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

    private void marcheazaEfectuata() {
        Integer id = idSelectat();
        if (id == null) {
            return;
        }
        try {
            service.marcheazaEfectuata(id);
            incarca();
        } catch (ValidareException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operație imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
