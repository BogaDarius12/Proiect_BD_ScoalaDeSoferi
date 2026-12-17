package scoala.ui;

import scoala.model.Cont;

import javax.swing.*;
import java.awt.BorderLayout;

public class AdminDashboard extends DashboardFrame {

    public AdminDashboard(Cont cont) {
        super(cont, "Administrator");

        JTabbedPane taburi = new JTabbedPane();
        taburi.addTab("Cursanți", new CursantiPanel());
        taburi.addTab("Instructori", new InstructoriPanel());
        taburi.addTab("Ședințe practice", new SedintePracticePanel());
        taburi.addTab("Ședințe teoretice", new SedinteTeoreticePanel());
        taburi.addTab("Indisponibilități", new IndisponibilitatiAdminPanel());
        taburi.addTab("Plăți și examene", new PlatiExamenePanel());
        taburi.addTab("Rapoarte", new RapoartePanel());

        taburi.addChangeListener(e -> {
            if (taburi.getSelectedComponent() instanceof Reincarcabil panou) {
                panou.incarca();
            }
        });

        zonaContinut.add(taburi, BorderLayout.CENTER);
    }
}
