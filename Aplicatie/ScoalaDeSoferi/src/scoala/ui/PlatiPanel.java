package scoala.ui;

import scoala.dao.PlataDao;
import scoala.model.DosarPlataRand;
import scoala.model.PlataRand;
import scoala.service.PlataService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Subtab-ul "Plăți": sus dosarele cu pretul, suma platita si restul; jos platile dosarului selectat.
 * Plata se inregistreaza pe dosarul selectat.
 */
public class PlatiPanel extends JPanel implements Reincarcabil {

    private final PlataDao plataDao = new PlataDao();

    private final DefaultTableModel modelDosare = new DefaultTableModel(
            new String[]{"ID dosar", "Cursant", "Categorie", "Status", "Preț", "Plătit", "Rest de plată"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelDosare = new JTable(modelDosare);

    private final DefaultTableModel modelPlati = new DefaultTableModel(
            new String[]{"Data", "Metodă", "Sumă"}, 0) {
        @Override
        public boolean isCellEditable(int rand, int coloana) {
            return false;
        }
    };
    private final JTable tabelPlati = new JTable(modelPlati);

    /** Dosarele afisate acum, in aceeasi ordine ca randurile tabelului. */
    private List<DosarPlataRand> dosare = new ArrayList<>();

    public PlatiPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabelDosare.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDosare.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                incarcaPlatile();
            }
        });

        JButton btnInregistreaza = new JButton("Înregistrează plată");
        btnInregistreaza.addActionListener(e -> inregistreaza());
        JButton btnReincarca = new JButton("Reîncarcă");
        btnReincarca.addActionListener(e -> incarca());
        JPanel butoane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butoane.add(btnInregistreaza);
        butoane.add(btnReincarca);

        JPanel jos = new JPanel(new BorderLayout(0, 4));
        jos.add(new JLabel("Plățile dosarului selectat:"), BorderLayout.NORTH);
        jos.add(new JScrollPane(tabelPlati), BorderLayout.CENTER);

        JSplitPane impartire = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelDosare), jos);
        impartire.setResizeWeight(0.6);

        add(butoane, BorderLayout.NORTH);
        add(impartire, BorderLayout.CENTER);

        incarca();
    }

    /** Reincarca dosarele (pastreaza selectia, daca dosarul exista in continuare). */
    @Override
    public void incarca() {
        DosarPlataRand selectat = dosarSelectat();
        Integer idSelectat = selectat == null ? null : selectat.idDosar();
        try {
            dosare = plataDao.listeazaDosareCuRest();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea dosarelor:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        modelDosare.setRowCount(0);
        int reselectat = -1;
        for (int i = 0; i < dosare.size(); i++) {
            DosarPlataRand d = dosare.get(i);
            modelDosare.addRow(new Object[]{d.idDosar(), d.cursant(), d.codCategorie(), d.status(),
                    PlataService.lei(d.pret()), PlataService.lei(d.platit()), PlataService.lei(d.rest())});
            if (idSelectat != null && d.idDosar() == idSelectat) {
                reselectat = i;
            }
        }
        if (reselectat >= 0) {
            tabelDosare.setRowSelectionInterval(reselectat, reselectat);
        }
        incarcaPlatile();
    }

    /** Umple tabelul de jos cu platile dosarului selectat (gol daca nu e selectat niciunul). */
    private void incarcaPlatile() {
        modelPlati.setRowCount(0);
        DosarPlataRand dosar = dosarSelectat();
        if (dosar == null) {
            return;
        }
        try {
            for (PlataRand p : plataDao.listeazaPentruDosar(dosar.idDosar())) {
                modelPlati.addRow(new Object[]{p.dataPlata(), p.metoda(), PlataService.lei(p.suma())});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea plăților:\n" + e.getMessage(),
                    "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Dosarul selectat in tabelul de sus (sau null daca nu e selectat niciunul). */
    private DosarPlataRand dosarSelectat() {
        int rand = tabelDosare.getSelectedRow();
        return (rand >= 0 && rand < dosare.size()) ? dosare.get(rand) : null;
    }

    private void inregistreaza() {
        DosarPlataRand dosar = dosarSelectat();
        if (dosar == null) {
            JOptionPane.showMessageDialog(this, "Selectează mai întâi un dosar din tabel.",
                    "Nicio selecție", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new InregistreazaPlataDialog(SwingUtilities.getWindowAncestor(this), dosar, this::incarca)
                .setVisible(true);
    }
}
