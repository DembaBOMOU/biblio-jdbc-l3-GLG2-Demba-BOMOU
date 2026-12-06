package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.*;
import sn.isi.biblio.service.LoanService;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) /*throws SQLException*/ {
        /*
        BookDao dao = new BookDaoImpl();
        System.out.println(dao.findAll().size());
        System.out.println(dao.findById(1));
        System.out.println(dao.findByAuthor(7).size());
        System.out.println(dao.findByTitle("clean").size());
        Book b = dao.save(new Book("978-2-1000-0099-0", "Livre test", "Editeur", 2026, 100, 2, 2,
                new Category(1, "Roman"), new Author(1, "Kane", "Cheikh Hamidou", "Sénégalaise")));
        System.out.println(b.getId());
        System.out.println(dao.deleteById(b.getId()));
         */



//        StudentDao dao = new StudentDaoImpl();
//        System.out.println(dao.findAll().size());
//        System.out.println(dao.findByStudentNumber("ISI2026001"));
//        System.out.println(dao.findByName("diop").size());
//        Student s = dao.save(new Student("ISI2026099", "Test", "Etudiant", "test@etu.example.sn", "Génie Logiciel", "L3"));
//        System.out.println(s.getId());
//        System.out.println(dao.deleteById(s.getId()));




//        BookDao dao = new BookDaoImpl();
//
//        // 1) Diminuer le stock puis ANNULER (rollback)
//        try (Connection cnx = DatabaseConnection.getConnection()) {
//            cnx.setAutoCommit(false);
//            dao.decrementAvailableCopies(cnx, 2);
//            cnx.rollback();
//        }
//        System.out.println("Après rollback : " + dao.findById(2).get().getAvailableCopies());
//
//        // 2) Diminuer le stock puis VALIDER (commit)
//        try (Connection cnx = DatabaseConnection.getConnection()) {
//            cnx.setAutoCommit(false);
//            dao.decrementAvailableCopies(cnx, 2);
//            cnx.commit();
//        }
//        System.out.println("Après commit : " + dao.findById(2).get().getAvailableCopies());
//
//        // 3) Remettre le stock comme avant
//        try (Connection cnx = DatabaseConnection.getConnection()) {
//            dao.incrementAvailableCopies(cnx, 2);
//        }
//        System.out.println("Après remise : " + dao.findById(2).get().getAvailableCopies());


//        LoanDao dao = new LoanDaoImpl();
//        System.out.println(dao.findAll().size());
//        System.out.println(dao.findInProgress().size());
//        System.out.println(dao.findOverdue().size());
//        System.out.println(dao.findByStudent(1).size());
//        try (Connection cnx = DatabaseConnection.getConnection()) {
//            System.out.println(dao.countInProgressByStudent(cnx, 1));
//            System.out.println(dao.countOverdueByStudent(cnx, 10));
//        }
//        dao.findOverdue().forEach(l -> System.out.println(
//                l.getStudent().getLastName() + " - " + l.getBook().getTitle() + " - échéance " + l.getDueDate()));


        LoanService service = new LoanService();
        BookDao bookDao = new BookDaoImpl();
        LoanDao loanDao = new LoanDaoImpl();

        // A) Un emprunt qui doit réussir : l'étudiant 6 emprunte le livre 2
        Loan loan = service.borrowBook(6, 2);
        System.out.println("Emprunt créé, id = " + loan.getId() + ", retour prévu le " + loan.getDueDate());
        System.out.println("Stock du livre 2 : " + bookDao.findById(2).get().getAvailableCopies());

        // B) Un emprunt refusé : l'étudiant 10 a un emprunt en retard
        try {
            service.borrowBook(10, 2);
        } catch (BusinessRuleException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        System.out.println("Stock du livre 2 : " + bookDao.findById(2).get().getAvailableCopies());

        // C) Le retour
        Loan returned = service.returnBook(loan.getId());
        System.out.println("Rendu le " + returned.getReturnDate() + ", pénalité = " + returned.getPenalty());
        System.out.println("Stock du livre 2 : " + bookDao.findById(2).get().getAvailableCopies());

        // D) Rendre deux fois : refusé
        try {
            service.returnBook(loan.getId());
        } catch (BusinessRuleException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // Nettoyage : on supprime l'emprunt de test
        loanDao.deleteById(loan.getId());

    }
}