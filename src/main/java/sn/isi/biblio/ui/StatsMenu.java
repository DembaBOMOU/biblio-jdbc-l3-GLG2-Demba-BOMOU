package sn.isi.biblio.ui;

import sn.isi.biblio.model.StatEntry;
import sn.isi.biblio.service.StatsService;

import java.util.List;

public class StatsMenu {

    private final ConsoleUi ui;
    private final StatsService service;

    public StatsMenu(ConsoleUi ui, StatsService service) {
        this.ui = ui;
        this.service = service;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== STATISTIQUES ===");
            System.out.println("1. Les 5 livres les plus empruntés");
            System.out.println("2. Nombre d'emprunts par catégorie");
            System.out.println("3. Les 5 étudiants les plus actifs");
            System.out.println("4. Taux d'occupation du fonds");
            System.out.println("0. Retour au menu principal");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> ui.runSafely(() -> printRanking("Livres les plus empruntés", service.topBorrowedBooks()));
                case 2 -> ui.runSafely(() -> printRanking("Emprunts par catégorie", service.loansPerCategory()));
                case 3 -> ui.runSafely(() -> printRanking("Étudiants les plus actifs", service.mostActiveStudents()));
                case 4 -> ui.runSafely(() ->
                        System.out.println("Taux d'occupation du fonds : " + service.occupancyRate() + " %"));
                case 0 -> back = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void printRanking(String title, List<StatEntry> entries) {
        System.out.println("--- " + title + " ---");
        if (entries.isEmpty()) {
            System.out.println("Aucune donnée.");
            return;
        }
        int rank = 1;
        for (StatEntry entry : entries) {
            System.out.println(rank + ". " + entry.label() + " : " + entry.count() + " emprunt(s)");
            rank++;
        }
    }
}