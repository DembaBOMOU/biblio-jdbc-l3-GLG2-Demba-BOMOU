package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public class AuthorService {

    private static final int LAST_NAME_MAX_LENGTH = 100;
    private static final int FIRST_NAME_MAX_LENGTH = 100;
    private static final int NATIONALITY_MAX_LENGTH = 60;

    private final AuthorDao authorDao;
    private final BookDao bookDao;

    public AuthorService() {
        this(new AuthorDaoImpl(), new BookDaoImpl());
    }

    public AuthorService(AuthorDao authorDao, BookDao bookDao) {
        this.authorDao = authorDao;
        this.bookDao = bookDao;
    }

    public Author create(String lastName, String firstName, String nationality) {
        Author author = new Author(
                validateRequired(lastName, "Le nom de l'auteur", LAST_NAME_MAX_LENGTH),
                validateOptional(firstName, "Le prénom", FIRST_NAME_MAX_LENGTH),
                validateOptional(nationality, "La nationalité", NATIONALITY_MAX_LENGTH));
        return authorDao.save(author);
    }

    public Author update(int authorId, String lastName, String firstName, String nationality) {
        findExisting(authorId);
        Author author = new Author(
                authorId,
                validateRequired(lastName, "Le nom de l'auteur", LAST_NAME_MAX_LENGTH),
                validateOptional(firstName, "Le prénom", FIRST_NAME_MAX_LENGTH),
                validateOptional(nationality, "La nationalité", NATIONALITY_MAX_LENGTH));
        if (!authorDao.update(author)) {
            throw new BusinessRuleException("La modification de l'auteur " + authorId + " a échoué");
        }
        return author;
    }

    public void delete(int authorId) {
        Author author = findExisting(authorId);
        int bookCount = bookDao.findByAuthor(authorId).size();
        if (bookCount > 0) {
            throw new BusinessRuleException("Impossible de supprimer l'auteur « " + fullName(author) + " » : "
                    + bookCount + " livre(s) lui sont rattachés");
        }
        if (!authorDao.deleteById(authorId)) {
            throw new BusinessRuleException("La suppression de l'auteur " + authorId + " a échoué");
        }
    }

    public Author findDetails(int authorId) {
        return findExisting(authorId);
    }

    public List<Author> findAll() {
        return authorDao.findAll();
    }

    public List<Author> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new BusinessRuleException("Le mot-clé de recherche est obligatoire");
        }
        return authorDao.findByName(keyword.trim());
    }

    public List<Book> findBooks(int authorId) {
        findExisting(authorId);
        return bookDao.findByAuthor(authorId);
    }


    private Author findExisting(int authorId) {
        return authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (id " + authorId + ")"));
    }

    private String validateRequired(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(fieldName + " est obligatoire");
        }
        String clean = value.trim();
        if (clean.length() > maxLength) {
            throw new BusinessRuleException(fieldName + " ne doit pas dépasser " + maxLength + " caractères");
        }
        return clean;
    }

    private String validateOptional(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return validateRequired(value, fieldName, maxLength);
    }

    private String fullName(Author author) {
        return (author.getFirstName() == null ? "" : author.getFirstName() + " ") + author.getLastName();
    }
}