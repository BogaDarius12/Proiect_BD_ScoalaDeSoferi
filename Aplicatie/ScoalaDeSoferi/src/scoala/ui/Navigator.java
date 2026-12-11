package scoala.ui;

import scoala.model.Cont;

import javax.swing.*;

/**
 * Gestioneaza ce fereastra este afisata: login sau dashboard-ul potrivit rolului.
 * Astfel ferestrele nu se cunosc intre ele (login nu stie de dashboard-uri).
 */
public final class Navigator {

    private static JFrame fereastraCurenta;

    private Navigator() {
    }

    public static void afiseazaLogin() {
        inlocuieste(new LoginFrame());
    }

    /** Alege dashboard-ul in functie de rolul din Cont.rol. */
    public static void afiseazaDashboard(Cont cont) {
        DashboardFrame dashboard = switch (cont.rol()) {
            case ADMINISTRATOR -> new AdminDashboard(cont);
            case INSTRUCTOR -> new InstructorDashboard(cont);
            case CURSANT -> new CursantDashboard(cont);
        };
        inlocuieste(dashboard);
    }

    private static void inlocuieste(JFrame noua) {
        JFrame veche = fereastraCurenta;
        fereastraCurenta = noua;
        noua.setLocationRelativeTo(null);
        noua.setVisible(true);
        if (veche != null) {
            veche.dispose(); // inchidem vechea fereastra DUPA ce s-a deschis cea noua
        }
    }
}
