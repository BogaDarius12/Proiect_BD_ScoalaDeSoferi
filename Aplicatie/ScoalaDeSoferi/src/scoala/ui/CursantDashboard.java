package scoala.ui;

import scoala.dao.CursantDao;
import scoala.model.Cont;
import scoala.model.CursantProfil;

import javax.swing.*;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.Optional;

/** Dashboard pentru cursant: ședințele lui (practice si teoretice) si indisponibilitatile. */
public class CursantDashboard extends DashboardFrame {

    public CursantDashboard(Cont cont) {
        super(cont, "Cursant");
        try {
            // contul se leaga de profilul de cursant (tabelul Cursant)
            Optional<CursantProfil> cursant = new CursantDao().gasesteDupaCont(cont.id());
            if (cursant.isEmpty()) {
                afiseazaPlaceholder("Acest cont nu are un profil de cursant asociat.");
                return;
            }
            construiesteTaburi(cursant.get());
        } catch (SQLException e) {
            afiseazaPlaceholder("Eroare la încărcarea datelor: " + e.getMessage());
        }
    }

    private void construiesteTaburi(CursantProfil cursant) {
        JTabbedPane taburi = new JTabbedPane();
        taburi.addTab("Ședințe practice", new CursantPracticaPanel(cursant));
        taburi.addTab("Ședințe teoretice", new CursantTeoreticaPanel(cursant));
        taburi.addTab("Indisponibilități", new IndisponibilitatiPanel(false, cursant.idCursant()));
        taburi.addTab("Plăți", new CursantPlatiPanel(cursant));
        taburi.addTab("Examene", new CursantExamenePanel(cursant));

        // cand utilizatorul schimba tab-ul, datele acelui tab se reincarca
        taburi.addChangeListener(e -> {
            if (taburi.getSelectedComponent() instanceof Reincarcabil panou) {
                panou.incarca();
            }
        });

        zonaContinut.add(taburi, BorderLayout.CENTER);
    }
}
