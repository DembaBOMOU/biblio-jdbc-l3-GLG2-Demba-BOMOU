package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {
    List<Book> findByTitle(String keyword);
    List<Book> findByAuthor(int authorId);
    boolean decrementAvailableCopies(Connection cnx, int bookId);
    boolean incrementAvailableCopies(Connection cnx, int bookId);
    int countByCategory(int categoryId);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByCategory(int categoryId);
}
