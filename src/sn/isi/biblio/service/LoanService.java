package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LoanService {

    private static final int MAX_LOANS_IN_PROGRESS = 3;
    private static final int LOAN_DURATION_DAYS = 14;
    private static final int PENALTY_PER_DAY = 100; // FCFA

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final StudentDao studentDao;

    public LoanService() {
        this(new LoanDaoImpl(), new BookDaoImpl(), new StudentDaoImpl());
    }

    // Ce second constructeur servira aux tests JUnit (on pourra lui donner de faux DAO)
    public LoanService(LoanDao loanDao, BookDao bookDao, StudentDao studentDao) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.studentDao = studentDao;
    }

    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);           // début de la transaction
            try {
                Student student = studentDao.findById(studentId)
                        .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (id " + studentId + ")"));
                Book book = bookDao.findById(bookId)
                        .orElseThrow(() -> new BusinessRuleException("Livre introuvable (id " + bookId + ")"));

                checkBorrowRules(cnx, student, book);

                LocalDate today = LocalDate.now();
                Loan loan = loanDao.save(cnx, new Loan(student, book, today, today.plusDays(LOAN_DURATION_DAYS), null, 0));
                if (!bookDao.decrementAvailableCopies(cnx, bookId)) {
                    throw new BusinessRuleException("Aucun exemplaire disponible pour « " + book.getTitle() + " »");
                }

                cnx.commit();                   // tout a réussi : on valide les deux opérations
                return loan;
            } catch (Exception ex) {
                cnx.rollback();                 // un problème : on annule les deux opérations
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        }
    }

    public Loan returnBook(int loanId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable (id " + loanId + ")"));
                if (loan.getReturnDate() != null) {
                    throw new BusinessRuleException("Cet emprunt a déjà été rendu");
                }

                LocalDate today = LocalDate.now();
                int penalty = computePenalty(loan.getDueDate(), today);

                if (!loanDao.markAsReturned(cnx, loanId, today, penalty)) {
                    throw new BusinessRuleException("Retour impossible pour l'emprunt " + loanId);
                }
                if (!bookDao.incrementAvailableCopies(cnx, loan.getBook().getId())) {
                    throw new BusinessRuleException("Le stock du livre est déjà complet : retour impossible");
                }

                cnx.commit();
                loan.setReturnDate(today);
                loan.setPenalty(penalty);
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        }
    }

    // Règles à vérifier AVANT l'emprunt
    private void checkBorrowRules(Connection cnx, Student student, Book book) {
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Aucun exemplaire disponible pour « " + book.getTitle() + " »");
        }
        if (loanDao.countInProgressByStudent(cnx, student.getId()) >= MAX_LOANS_IN_PROGRESS) {
            throw new BusinessRuleException("L'étudiant a déjà " + MAX_LOANS_IN_PROGRESS + " emprunts en cours");
        }
        if (loanDao.countOverdueByStudent(cnx, student.getId()) > 0) {
            throw new BusinessRuleException("L'étudiant a un emprunt en retard");
        }
    }

    // 100 FCFA par jour de retard, 0 si le livre est rendu à temps
    private int computePenalty(LocalDate dueDate, LocalDate returnDate) {
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        return daysLate > 0 ? (int) daysLate * PENALTY_PER_DAY : 0;
    }
}