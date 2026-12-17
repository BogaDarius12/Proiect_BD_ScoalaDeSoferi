package scoala.ui;

import scoala.dao.ExamenDao;
import scoala.model.ExamenRand;
import scoala.service.ExamenService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExamenePanel extends JPanel implements Reincarcabil {

    private static final String[] COLOANE = {"ID", "ID dosar", "Cursant", "Categorie", "Serie",
            "Tip examen", "Data", "Rezultat"};

    private final ExamenDao examenDao = new ExamenDao();
    private final ExamenService service = new ExamenService();

    private final DefaultTableModel model = new DefaultTableModel(COLOANE, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final BaraCautarePanel baraCautare = new BaraCautarePanel(COLOANE, this::aplicaFiltru);
    private List<ExamenRand> toateRandurile = new ArrayList<>();
    private final List<ExamenRand> randuri = new ArrayList<>();

    public ExamenePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {40, 65, 160, 75, 95, 120, 95, 90};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnProgrameaza = new JButton("Programează examen");
        btnProgrameaza.addActionListener(e -> programeaza());

        JButton btnNoteaza = new JButton("Notează rezultat");
        btnNoteaza.addActionListener(e -> noteaza());

        JButton btnAnuleaza = new JButton("Anulează programarea");
        btnAnuleaza.addActionListener(e -> anuleaza());

        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnProgrameaza);
        butoane.add(btnNoteaza);
        butoane.add(btnAnuleaza);
        butoane.add(btnReincarca);

        add(BaraCautarePanel.combinaCuButoane(butoane, baraCautare), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            toateRandurile = examenDao.listeazaAdmin();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea examenelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicaFiltru();
    }

    private void aplicaFiltru() {
        ExamenRand anterior = selectat();
        Integer idSelectat = anterior == null ? null : anterior.idExamen();

        randuri.clear();
        model.setRowCount(0);
        int reselectat = -1;
        for (ExamenRand ex : toateRandurile) {
            String tip = ExamenService.etichetaTip(ex.tipExamen());
            String rezultat = ex.rezultat() == null ? "programat" : ex.rezultat();
            if (baraCautare.sePotriveste(ex.idExamen(), ex.idDosar(), ex.cursant(), ex.codCategorie(),
                    ex.codSerie(), tip, ex.dataExamen(), rezultat)) {
                randuri.add(ex);
                model.addRow(new Object[]{ex.idExamen(), ex.idDosar(), ex.cursant(), ex.codCategorie(),
                        ex.codSerie(), tip, ex.dataExamen(), rezultat});
                if (idSelectat != null && ex.idExamen() == idSelectat) {
                    reselectat = randuri.size() - 1;
                }
            }
        }
        if (reselectat >= 0) {
            tabel.setRowSelectionInterval(reselectat, reselectat);
        }
        baraCautare.actualizeazaNumarRezultate(randuri.size(), toateRandurile.size());
    }

    private ExamenRand selectat() {
        int rand = tabel.getSelectedRow();
        return (rand >= 0 && rand < randuri.size()) ? randuri.get(rand) : null;
    }

    private void programeaza() {
        new ProgrameazaExamenDialog(SwingUtilities.getWindowAncestor(this), this::incarca).setVisible(true);
    }

    private void noteaza() {
        ExamenRand ex = selectat();
        if (ex == null) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi un examen din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (ex.rezultat() != null) {
            JOptionPane.showMessageDialog(this, "Acest examen are deja un rezultat înregistrat (" + ex.rezultat() + ").",
                    "Rezultat existent", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new NoteazaRezultatExamenDialog(SwingUtilities.getWindowAncestor(this), ex, this::incarca).setVisible(true);
    }

    private void anuleaza() {
        ExamenRand ex = selectat();
        if (ex == null) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi un examen din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (ex.rezultat() != null) {
            JOptionPane.showMessageDialog(this, "Nu poți anula un examen care are deja rezultat înregistrat.",
                    "Acțiune nepermisă", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmare = JOptionPane.showConfirmDialog(this,
                "Anulezi programarea pentru " + ex.cursant() + " ("
                        + ExamenService.etichetaTip(ex.tipExamen()) + ", " + ex.dataExamen() + ")?",
                "Confirmare anulare", JOptionPane.YES_NO_OPTION);
        if (confirmare != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.anuleazaProgramare(ex.idExamen());
            incarca();
        } catch (ValidareException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Nu se poate anula", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
