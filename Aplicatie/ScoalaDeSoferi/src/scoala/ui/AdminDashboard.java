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
        taburi.addTab("Instructori", new InstructoriPanel());
        taburi.addTab("Ședințe practice", new SedintePracticePanel());
        taburi.addTab("Ședințe teoretice", new SedinteTeoreticePanel());
        taburi.addTab("Indisponibilități", new IndisponibilitatiAdminPanel());
        taburi.addTab("Plăți și examene", new PlatiExamenePanel());
        taburi.addTab("Rapoarte", placeholder("Aici se generează rapoartele: ITP și asigurări care expiră, restanțe la plată, rezultate la examene."));

        // cand se schimba tab-ul, panourile care stiu sa se reincarce isi actualizeaza datele
        taburi.addChangeListener(e -> {
            if (taburi.getSelectedComponent() instanceof Reincarcabil panou) {
                panou.incarca();
            }
        });

        zonaContinut.add(taburi, BorderLayout.CENTER);
    }

    private static JComponent placeholder(String text) {
        return new JLabel(text, SwingConstants.CENTER);
    }
}
