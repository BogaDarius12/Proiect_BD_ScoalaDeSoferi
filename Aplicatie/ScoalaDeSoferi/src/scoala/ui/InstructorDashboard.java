package scoala.ui;

import scoala.dao.InstructorDao;
import scoala.model.Cont;
import scoala.model.InstructorRand;

import javax.swing.*;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.Optional;

/** Dashboard pentru instructor: program, istoric al lectiilor si indisponibilitati. */
public class InstructorDashboard extends DashboardFrame {

    public InstructorDashboard(Cont cont) {
        super(cont, "Instructor");
        try {
            // contul se leaga de profilul de instructor (tabelul Instructor)
            Optional<InstructorRand> instructor = new InstructorDao().gasesteDupaCont(cont.id());
            if (instructor.isEmpty()) {
                afiseazaPlaceholder("Acest cont nu are un profil de instructor asociat.");
                return;
            }
            construiesteTaburi(instructor.get());
        } catch (SQLException e) {
            afiseazaPlaceholder("Eroare la încărcarea datelor: " + e.getMessage());
        }
    }

    private void construiesteTaburi(InstructorRand instructor) {
        JTabbedPane taburi = new JTabbedPane();
        taburi.addTab("Program", new InstructorProgramPanel(instructor));
        taburi.addTab("Istoric lecții", new InstructorIstoricPanel(instructor));
        taburi.addTab("Indisponibilități", new IndisponibilitatiPanel(true, instructor.idInstructor()));

        // cand utilizatorul schimba tab-ul, datele acelui tab se reincarca (ex: o lectie tocmai finalizata)
        taburi.addChangeListener(e -> {
            if (taburi.getSelectedComponent() instanceof Reincarcabil panou) {
                panou.incarca();
            }
        });

        zonaContinut.add(taburi, BorderLayout.CENTER);
    }
}
