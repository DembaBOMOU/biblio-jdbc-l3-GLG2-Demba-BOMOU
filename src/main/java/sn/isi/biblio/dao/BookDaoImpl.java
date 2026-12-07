package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    // Partie commune à toutes les lectures : un livre avec sa catégorie et son auteur, en UNE requête (JOIN)
    private static final String SELECT_BOOK =
            "SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count, "
                    + "b.total_copies, b.available_copies, "
                    + "c.id AS category_id, c.label AS category_label, "
                    + "a.id AS author_id, a.last_name, a.first_name, a.nationality "
                    + "FROM book b "
                    + "JOIN category c ON b.category_id = c.id "
                    + "JOIN author a ON b.author_id = a.id ";

    @Override
    public Book save(Book book) {
        String sql = "INSERT INTO book (isbn, title, publication_year, publisher, page_count, "
                + "total_copies, available_copies, category_id, author_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setInt(3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            ps.setInt(5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                }
            }
            return book;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter le livre", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        String sql = SELECT_BOOK + "WHERE b.id = ?";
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
            throw new DaoException("Impossible de trouver le livre " + id, e);
        }
    }

    @Override
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        String sql = SELECT_BOOK + "ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les livres", e);
        }
        return books;
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = SELECT_BOOK + "WHERE LOWER(b.title) LIKE ? ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher les livres", e);
        }
        return books;
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        List<Book> books = new ArrayList<>();
        String sql = SELECT_BOOK + "WHERE b.author_id = ? ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les livres de l'auteur " + authorId, e);
        }
        return books;
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?, page_count = ?, "
                + "total_copies = ?, available_copies = ?, category_id = ?, author_id = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setInt(3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            ps.setInt(5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier le livre", e);
        }
    }
    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sql = SELECT_BOOK + "WHERE b.isbn = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher le livre d'ISBN " + isbn, e);
        }
    }

    @Override
    public List<Book> findByCategory(int categoryId) {
        List<Book> books = new ArrayList<>();
        String sql = SELECT_BOOK + "WHERE b.category_id = ? ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les livres de la catégorie " + categoryId, e);
        }
        return books;
    }
    @Override
    public int countByCategory(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les livres de la catégorie " + categoryId, e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer le livre " + id, e);
        }
    }

    @Override
    public boolean decrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de diminuer le stock du livre " + bookId, e);
        }
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies + 1 WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de remettre le livre " + bookId + " en stock", e);
        }
    }


    // Transforme une ligne du JOIN en Book, avec son Category et son Author
    private Book mapRow(ResultSet rs) throws SQLException {
        Category category = new Category(
                rs.getInt("category_id"),
                rs.getString("category_label"));
        Author author = new Author(
                rs.getInt("author_id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("nationality"));
        return new Book(
                rs.getInt("id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("publisher"),
                rs.getInt("publication_year"),
                rs.getInt("page_count"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies"),
                category,
                author);
    }
}