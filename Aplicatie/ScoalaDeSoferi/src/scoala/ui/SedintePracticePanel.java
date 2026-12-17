package scoala.ui;

import scoala.dao.SedintaPracticaDao;
import scoala.model.SedintaPracticaRand;
import scoala.service.SedintaPracticaService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Tab-ul "Ședințe practice": lista sedintelor + programare, anulare, marcare ca efectuata. */
public class SedintePracticePanel extends JPanel {

    private final SedintaPracticaDao sedintaDao = new SedintaPracticaDao();
    private final SedintaPracticaService service = new SedintaPracticaService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Data și ora", "Durată (min)", "Cursant", "Categorie",
                    "Instructor", "Vehicul", "Status", "Calificativ"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public SedintePracticePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // latimi preferate pentru coloane (ID, Data si ora, Durata, Cursant, Categorie,
        // Instructor, Vehicul, Status, Calificativ), ca textele sa nu fie taiate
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

        add(butoane, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    /** Reincarca tabelul din baza de date. */
    private void incarca() {
        try {
            model.setRowCount(0);
            for (SedintaPracticaRand s : sedintaDao.listeaza()) {
                model.addRow(new Object[]{s.idSedinta(), s.dataOra(), s.durataMinute(), s.cursant(),
                        s.codCategorie(), s.instructor(), s.vehicul(), s.status(),
                        s.calificativ() == null ? "" : s.calificativ()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea ședințelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Id-ul sedintei selectate in tabel (sau null, cu un mesaj, daca nu e selectata niciuna). */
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
