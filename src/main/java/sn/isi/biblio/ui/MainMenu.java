package sn.isi.biblio.ui;

import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatsService;
import sn.isi.biblio.service.StudentService;

public class MainMenu {

    private final ConsoleUi ui = new ConsoleUi();
    private final CategoryService categoryService = new CategoryService();
    private final AuthorService authorService = new AuthorService();

    private final CategoryMenu categoryMenu = new CategoryMenu(ui, categoryService);
    private final AuthorMenu authorMenu = new AuthorMenu(ui, authorService);
    private final BookMenu bookMenu = new BookMenu(ui, new BookService(), categoryService, authorService);
    private final StudentMenu studentMenu = new StudentMenu(ui, new StudentService());
    private final LoanMenu loanMenu = new LoanMenu(ui, new LoanService());
    private final StatsMenu statsMenu = new StatsMenu(ui, new StatsService());

    public void run() {
        System.out.println("Bienvenue dans BiblioJDBCL3 !");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== MENU PRINCIPAL ===");
            System.out.println("1. Catégories");
            System.out.println("2. Auteurs");
            System.out.println("3. Livres");
            System.out.println("4. Étudiants");
            System.out.println("5. Emprunts");
            System.out.println("6. Statistiques");
            System.out.println("0. Quitter");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> categoryMenu.run();
                case 2 -> authorMenu.run();
                case 3 -> bookMenu.run();
                case 4 -> studentMenu.run();
                case 5 -> loanMenu.run();
                case 6 -> statsMenu.run();
                case 0 -> running = false;
                default -> System.out.println("Choix invalide.");
            }
        }
        System.out.println("Au revoir !");
    }
}