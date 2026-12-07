package sn.isi.biblio.ui;

import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

public class LoanMenu {

    private final ConsoleUi ui;
    private final LoanService service;

    public LoanMenu(ConsoleUi ui, LoanService service) {
        this.ui = ui;
        this.service = service;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== EMPRUNTS ===");
            System.out.println("1. Enregistrer un emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Lister les emprunts en cours");
            System.out.println("4. Lister les emprunts en retard");
            System.out.println("0. Retour au menu principal");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> ui.runSafely(this::borrow);
                case 2 -> ui.runSafely(this::giveBack);
                case 3 -> ui.runSafely(() -> Display.printLoans(service.findInProgress()));
                case 4 -> ui.runSafely(() -> Display.printLoans(service.findOverdue()));
                case 0 -> back = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void borrow() {
        int studentId = ui.readInt("Id de l'étudiant : ");
        int bookId = ui.readInt("Id du livre : ");
        Loan loan = service.borrowBook(studentId, bookId);
        System.out.println("Emprunt n° " + loan.getId() + " enregistré. À rendre avant le " + loan.getDueDate() + ".");
    }

    private void giveBack() {
        int loanId = ui.readInt("Id de l'emprunt à rendre : ");
        Loan loan = service.returnBook(loanId);
        System.out.println("Retour enregistré le " + loan.getReturnDate() + ".");
        if (loan.getPenalty() > 0) {
            System.out.println("Pénalité à payer : " + loan.getPenalty() + " FCFA.");
        } else {
            System.out.println("Aucune pénalité.");
        }
    }
}