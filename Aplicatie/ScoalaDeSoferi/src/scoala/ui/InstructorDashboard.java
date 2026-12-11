package scoala.ui;

import scoala.model.Cont;

/** Dashboard pentru rolul "Instructor". */
public class InstructorDashboard extends DashboardFrame {

    public InstructorDashboard(Cont cont) {
        super(cont, "Instructor");
        afiseazaPlaceholder("Dashboard instructor");
    }
}
