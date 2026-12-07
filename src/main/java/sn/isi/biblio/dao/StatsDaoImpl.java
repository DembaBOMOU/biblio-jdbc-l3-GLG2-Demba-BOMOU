package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.StatEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    @Override
    public List<StatEntry> topBorrowedBooks(int limit) {
        String sql = "SELECT b.title AS label, COUNT(l.id) AS loan_count "
                + "FROM book b JOIN loan l ON l.book_id = b.id "
                + "GROUP BY b.id, b.title "
                + "ORDER BY loan_count DESC, b.title "
                + "LIMIT ?";
        return queryStats(sql, limit);
    }

    @Override
    public List<StatEntry> loansPerCategory() {
        String sql = "SELECT c.label AS label, COUNT(l.id) AS loan_count "
                + "FROM category c "
                + "LEFT JOIN book b ON b.category_id = c.id "
                + "LEFT JOIN loan l ON l.book_id = b.id "
                + "GROUP BY c.id, c.label "
                + "ORDER BY loan_count DESC, c.label";
        return queryStats(sql);
    }

    @Override
    public List<StatEntry> mostActiveStudents(int limit) {
        String sql = "SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS loan_count "
                + "FROM student s JOIN loan l ON l.student_id = s.id "
                + "GROUP BY s.id, s.first_name, s.last_name "
                + "ORDER BY loan_count DESC, s.last_name, s.first_name "
                + "LIMIT ?";
        return queryStats(sql, limit);
    }

    @Override
    public double occupancyRate() {
        String sql = "SELECT ROUND(100.0 * SUM(total_copies - available_copies) / SUM(total_copies), 2) FROM book";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer le taux d'occupation", e);
        }
    }

    private List<StatEntry> queryStats(String sql, int... params) {
        List<StatEntry> stats = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.add(new StatEntry(rs.getString("label"), rs.getLong("loan_count")));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer les statistiques", e);
        }
        return stats;
    }
}