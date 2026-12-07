package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String SELECT_LOAN =
            "SELECT l.id, l.loan_date, l.due_date, l.return_date, l.penalty, "
            + "s.id AS student_id, s.student_number, s.last_name AS student_last_name, "
            + "s.first_name AS student_first_name, s.email, s.program, s.level, "
            + "b.id AS book_id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count, "
            + "b.total_copies, b.available_copies, "
            + "c.id AS category_id, c.label AS category_label, "
            + "a.id AS author_id, a.last_name AS author_last_name, a.first_name AS author_first_name, a.nationality "
            + "FROM loan l "
            + "JOIN student s ON l.student_id = s.id "
            + "JOIN book b ON l.book_id = b.id "
            + "JOIN category c ON b.category_id = c.id "
            + "JOIN author a ON b.author_id = a.id ";

    // méthode avec connexion extérieur

    @Override
    public Loan save(Connection cnx, Loan loan) {
        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            ps.setDate(3, toSqlDate(loan.getLoanDate()));
            ps.setDate(4, toSqlDate(loan.getDueDate()));
            ps.setDate(5, toSqlDate(loan.getReturnDate()));
            ps.setInt(6, loan.getPenalty());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    loan.setId(keys.getInt(1));
                }
            }
            return loan;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int loanId) {
        String sql = SELECT_LOAN + "WHERE l.id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'emprunt " + loanId, e);
        }
    }

    @Override
    public boolean markAsReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) {
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setDate(1, toSqlDate(returnDate));
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer le retour de l'emprunt " + loanId, e);
        }
    }

    @Override
    public int countInProgressByStudent(Connection cnx, int studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL";
        return count(cnx, sql, studentId);
    }

    @Override
    public int countOverdueByStudent(Connection cnx, int studentId) {
        String sql = "SELECT COUNT(*) FROM loan "
                + "WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE";
        return count(cnx, sql, studentId);
    }

    // méthode avec sa propre connexion

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'emprunt " + id, e);
        }
    }

    @Override
    public List<Loan> findAll() {
        return findList(SELECT_LOAN + "ORDER BY l.loan_date DESC, l.id DESC");
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        return findList(SELECT_LOAN + "WHERE l.student_id = ? ORDER BY l.loan_date DESC", studentId);
    }

    @Override
    public List<Loan> findInProgress() {
        return findList(SELECT_LOAN + "WHERE l.return_date IS NULL ORDER BY l.due_date");
    }

    @Override
    public List<Loan> findOverdue() {
        return findList(SELECT_LOAN
                + "WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date");
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET student_id = ?, book_id = ?, loan_date = ?, due_date = ?, "
                + "return_date = ?, penalty = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            ps.setDate(3, toSqlDate(loan.getLoanDate()));
            ps.setDate(4, toSqlDate(loan.getDueDate()));
            ps.setDate(5, toSqlDate(loan.getReturnDate()));
            ps.setInt(6, loan.getPenalty());
            ps.setInt(7, loan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'emprunt", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM loan WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'emprunt " + id, e);
        }
    }

    @Override
    public int countInProgressByBook(int bookId) {
        return countForBook("SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL", bookId);
    }

    @Override
    public int countByBook(int bookId) {
        return countForBook("SELECT COUNT(*) FROM loan WHERE book_id = ?", bookId);
    }

    private int countForBook(String sql, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les emprunts du livre " + bookId, e);
        }
    }
    private List<Loan> findList(String sql, int... params) {
        List<Loan> loans = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les emprunts", e);
        }
        return loans;
    }


    private int count(Connection cnx, String sql, int studentId) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les emprunts de l'étudiant " + studentId, e);
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Student student = new Student(
                rs.getInt("student_id"),
                rs.getString("student_number"),
                rs.getString("student_last_name"),
                rs.getString("student_first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level"));
        Category category = new Category(
                rs.getInt("category_id"),
                rs.getString("category_label"));
        Author author = new Author(
                rs.getInt("author_id"),
                rs.getString("author_last_name"),
                rs.getString("author_first_name"),
                rs.getString("nationality"));
        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("publisher"),
                rs.getInt("publication_year"),
                rs.getInt("page_count"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies"),
                category,
                author);
        return new Loan(
                rs.getInt("id"),
                student,
                book,
                toLocalDate(rs.getDate("loan_date")),
                toLocalDate(rs.getDate("due_date")),
                toLocalDate(rs.getDate("return_date")),
                rs.getInt("penalty"));
    }

    private static Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }
}