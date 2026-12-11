package scoala.ui;

import scoala.model.Cont;

import javax.swing.*;
import java.awt.BorderLayout;

/** Dashboard pentru administrator: un tab pentru fiecare zona de lucru. */
public class AdminDashboard extends DashboardFrame {

    public AdminDashboard(Cont cont) {
        super(cont, "Administrator");

        JTabbedPane taburi = new JTabbedPane();
        taburi.addTab("Cursanți", new CursantiPanel());

        zonaContinut.add(taburi, BorderLayout.CENTER);
    }
}
