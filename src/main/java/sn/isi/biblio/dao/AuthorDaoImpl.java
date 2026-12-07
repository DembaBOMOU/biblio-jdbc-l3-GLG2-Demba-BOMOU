package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    author.setId(keys.getInt(1));
                }
            }
            return author;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'auteur", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = "SELECT id, last_name, first_name, nationality FROM author WHERE id = ?";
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
            throw new DaoException("Impossible de trouver l'auteur " + id, e);
        }
    }

    @Override
    public List<Author> findAll() {
        List<Author> authors = new ArrayList<>();
        String sql = "SELECT id, last_name, first_name, nationality FROM author ORDER BY last_name, first_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                authors.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les auteurs", e);
        }
        return authors;
    }

    @Override
    public List<Author> findByName(String keyword) {
        List<Author> authors = new ArrayList<>();
        String sql = "SELECT id, last_name, first_name, nationality FROM author WHERE LOWER(last_name) LIKE ? OR LOWER(first_name) LIKE ? ORDER BY last_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher les auteurs", e);
        }
        return authors;
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'auteur", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'auteur " + id, e);
        }
    }

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("nationality"));
    }
}