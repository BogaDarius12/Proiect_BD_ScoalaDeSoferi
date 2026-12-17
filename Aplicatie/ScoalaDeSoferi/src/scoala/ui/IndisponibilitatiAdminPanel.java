package scoala.ui;

import scoala.dao.CursantDao;
import scoala.dao.IndisponibilitateDao;
import scoala.dao.InstructorDao;
import scoala.model.CursantProfil;
import scoala.model.IndisponibilitateAdminRand;
import scoala.model.InstructorRand;
import scoala.model.PersoanaOptiune;
import scoala.service.IndisponibilitateService;
import scoala.service.ValidareException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tab-ul administratorului "Indisponibilitati": intervalele tuturor cursantilor si instructorilor. */
public class IndisponibilitatiAdminPanel extends JPanel implements Reincarcabil {

    private final IndisponibilitateDao dao = new IndisponibilitateDao();
    private final IndisponibilitateService service = new IndisponibilitateService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Persoană", "Tip", "Data", "De la", "Până la", "Motiv"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    /** Aceleasi randuri ca in tabel, pastrate intregi (cu id-urile) pentru stergere. */
    private final List<IndisponibilitateAdminRand> randuri = new ArrayList<>();

    public IndisponibilitatiAdminPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] latimi = {180, 80, 100, 70, 70, 260};
        for (int i = 0; i < latimi.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(latimi[i]);
        }

        JButton btnAdauga = new JButton("Adaugă indisponibilitate");
        btnAdauga.addActionListener(e -> adauga());
        JButton btnSterge = new JButton("Șterge");
        btnSterge.addActionListener(e -> sterge());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());

        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnAdauga);
        butoane.add(btnSterge);
        butoane.add(btnReincarca);

        add(butoane, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        incarca();
    }

    @Override
    public void incarca() {
        try {
            randuri.clear();
            model.setRowCount(0);
            for (IndisponibilitateAdminRand i : dao.listeazaToate()) {
                randuri.add(i);
                model.addRow(new Object[]{i.persoana(), i.instructor() ? "Instructor" : "Cursant",
                        i.data(), i.deLa(), i.panaLa(), i.motiv() == null ? "" : i.motiv()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea indisponibilităților:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Pregateste lista cu toti cursantii si instructorii si deschide formularul. */
    private void adauga() {
        List<PersoanaOptiune> persoane = new ArrayList<>();
        try {
            for (CursantProfil c : new CursantDao().listeaza()) {
                persoane.add(new PersoanaOptiune(false, c.idCursant(), c.nume() + " " + c.prenume()));
            }
            for (InstructorRand i : new InstructorDao().listeaza()) {
                persoane.add(new PersoanaOptiune(true, i.idInstructor(), i.nume() + " " + i.prenume()));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea persoanelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (persoane.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nu există niciun cursant sau instructor.",
                    "Listă goală", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new AdaugaIndisponibilitateDialog(SwingUtilities.getWindowAncestor(this), persoane, this::incarca)
                .setVisible(true);
    }

    private void sterge() {
        int rand = tabel.getSelectedRow();
        if (rand < 0) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi un interval din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        IndisponibilitateAdminRand i = randuri.get(rand);
        try {
            service.sterge(i.instructor(), i.idProprietar(), i.id());
            incarca();
        } catch (ValidareException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operație imposibilă", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la baza de date:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }
}
