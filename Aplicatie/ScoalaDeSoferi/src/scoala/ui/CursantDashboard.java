package scoala.ui;

import scoala.model.Cont;

/** Dashboard pentru rolul "Cursant". */
public class CursantDashboard extends DashboardFrame {

    public CursantDashboard(Cont cont) {
        super(cont, "Cursant");
        afiseazaPlaceholder("Dashboard cursant");
    }
}
