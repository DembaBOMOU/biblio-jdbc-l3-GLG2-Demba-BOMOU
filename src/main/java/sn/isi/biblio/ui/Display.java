package sn.isi.biblio.ui;

import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Affichage en colonnes des listes - utilisé par plusieurs menus
public final class Display {

    private Display() {
    }

    public static String authorName(Author author) {
        return (author.getFirstName() == null ? "" : author.getFirstName() + " ") + author.getLastName();
    }

    public static String studentName(Student student) {
        return student.getFirstName() + " " + student.getLastName();
    }

    public static void printAuthors(List<Author> authors) {
        if (authors.isEmpty()) {
            System.out.println("Aucun auteur.");
            return;
        }
        System.out.printf("%-4s %-32s %s%n", "ID", "AUTEUR", "NATIONALITÉ");
        for (Author author : authors) {
            System.out.printf("%-4d %-32.32s %s%n", author.getId(), authorName(author),
                    author.getNationality() == null ? "" : author.getNationality());
        }
    }

    public static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("Aucun livre.");
            return;
        }
        System.out.printf("%-4s %-36s %-24s %-22s %s%n", "ID", "TITRE", "AUTEUR", "CATÉGORIE", "DISPO");
        for (Book book : books) {
            System.out.printf("%-4d %-36.36s %-24.24s %-22.22s %d/%d%n",
                    book.getId(), book.getTitle(), authorName(book.getAuthor()), book.getCategory().getLabel(),
                    book.getAvailableCopies(), book.getTotalCopies());
        }
    }

    public static void printBookDetails(Book book) {
        System.out.println("Livre n° " + book.getId());
        System.out.println("  Titre       : " + book.getTitle());
        System.out.println("  ISBN        : " + book.getIsbn());
        System.out.println("  Auteur      : " + authorName(book.getAuthor()));
        System.out.println("  Catégorie   : " + book.getCategory().getLabel());
        System.out.println("  Éditeur     : " + (book.getPublisher() == null ? "-" : book.getPublisher()));
        System.out.println("  Année       : " + book.getPublicationYear());
        System.out.println("  Pages       : " + book.getPageCount());
        System.out.println("  Disponibles : " + book.getAvailableCopies() + " / " + book.getTotalCopies());
    }

    public static void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("Aucun étudiant.");
            return;
        }
        System.out.printf("%-4s %-12s %-26s %-32s %s%n", "ID", "MATRICULE", "NOM", "EMAIL", "NIVEAU");
        for (Student student : students) {
            System.out.printf("%-4d %-12s %-26.26s %-32.32s %s%n", student.getId(), student.getStudentNumber(),
                    studentName(student), student.getEmail(), student.getLevel());
        }
    }

    public static void printLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("Aucun emprunt.");
            return;
        }
        System.out.printf("%-4s %-22s %-30s %-10s %-10s %s%n",
                "ID", "ÉTUDIANT", "LIVRE", "EMPRUNT", "ÉCHÉANCE", "SITUATION");
        for (Loan loan : loans) {
            System.out.printf("%-4d %-22.22s %-30.30s %-10s %-10s %s%n",
                    loan.getId(), studentName(loan.getStudent()), loan.getBook().getTitle(),
                    loan.getLoanDate(), loan.getDueDate(), loanStatus(loan));
        }
    }

    private static String loanStatus(Loan loan) {
        if (loan.getReturnDate() != null) {
            String status = "rendu le " + loan.getReturnDate();
            if (loan.getPenalty() > 0) {
                status += " (pénalité " + loan.getPenalty() + " FCFA)";
            }
            return status;
        }
        long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
        return daysLate > 0 ? "EN RETARD de " + daysLate + " jour(s)" : "en cours";
    }
}