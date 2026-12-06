package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {

    // Méthodes utilisées DANS une transaction : la Connection vient de l'extérieur
    Loan save(Connection cnx, Loan loan);
    Optional<Loan> findById(Connection cnx, int loanId);
    boolean markAsReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty);
    int countInProgressByStudent(Connection cnx, int studentId);
    int countOverdueByStudent(Connection cnx, int studentId);

    // Méthodes de lecture : elles ouvrent leur propre connexion
    List<Loan> findByStudent(int studentId);
    List<Loan> findInProgress();
    List<Loan> findOverdue();
}