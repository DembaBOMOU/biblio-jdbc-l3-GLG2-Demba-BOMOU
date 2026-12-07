package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String SELECT_STUDENT =
            "SELECT id, student_number, last_name, first_name, email, program, level FROM student ";

    @Override
    public Student save(Student student) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getStudentNumber());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getFirstName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getProgram());
            ps.setString(6, student.getLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'étudiant", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        String sql = SELECT_STUDENT + "WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'étudiant " + id, e);
        }
    }
    @Override
    public Optional<Student> findByEmail(String email) {
        String sql = SELECT_STUDENT + "WHERE email = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'étudiant d'email " + email, e);
        }
    }
    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        String sql = SELECT_STUDENT + "WHERE student_number = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'étudiant " + studentNumber, e);
        }
    }

    @Override
    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();
        String sql = SELECT_STUDENT + "ORDER BY last_name, first_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les étudiants", e);
        }
        return students;
    }

    @Override
    public List<Student> findByName(String keyword) {
        List<Student> students = new ArrayList<>();
        String sql = SELECT_STUDENT
                + "WHERE LOWER(last_name) LIKE ? OR LOWER(first_name) LIKE ? ORDER BY last_name, first_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher les étudiants", e);
        }
        return students;
    }

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, email = ?, "
                + "program = ?, level = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, student.getStudentNumber());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getFirstName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getProgram());
            ps.setString(6, student.getLevel());
            ps.setInt(7, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'étudiant", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'étudiant " + id, e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level"));
    }
}