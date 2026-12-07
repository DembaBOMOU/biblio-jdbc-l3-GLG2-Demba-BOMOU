package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class BookService {

    private static final int ISBN_MAX_LENGTH = 17;
    private static final int TITLE_MAX_LENGTH = 255;
    private static final int PUBLISHER_MAX_LENGTH = 150;
    private static final int OLDEST_YEAR = 1450;

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuthorDao authorDao;
    private final LoanDao loanDao;

    public BookService() {
        this(new BookDaoImpl(), new CategoryDaoImpl(), new AuthorDaoImpl(), new LoanDaoImpl());
    }

    public BookService(BookDao bookDao, CategoryDao categoryDao, AuthorDao authorDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.authorDao = authorDao;
        this.loanDao = loanDao;
    }

    public Book create(String isbn, String title, String publisher, int publicationYear,
                       int pageCount, int totalCopies, int categoryId, int authorId) {
        String cleanIsbn = validateIsbn(isbn);
        String cleanTitle = validateTitle(title);
        String cleanPublisher = validatePublisher(publisher);
        validateNumbers(publicationYear, pageCount, totalCopies);
        Category category = findCategory(categoryId);
        Author author = findAuthor(authorId);
        checkIsbnNotUsed(cleanIsbn, 0);

        // Un livre neuf : tous les exemplaires sont disponibles
        Book book = new Book(cleanIsbn, cleanTitle, cleanPublisher, publicationYear,
                pageCount, totalCopies, totalCopies, category, author);
        return bookDao.save(book);
    }

    public Book update(int bookId, String isbn, String title, String publisher, int publicationYear,
                       int pageCount, int totalCopies, int categoryId, int authorId) {
        Book existing = findExisting(bookId);
        String cleanIsbn = validateIsbn(isbn);
        String cleanTitle = validateTitle(title);
        String cleanPublisher = validatePublisher(publisher);
        validateNumbers(publicationYear, pageCount, totalCopies);
        Category category = findCategory(categoryId);
        Author author = findAuthor(authorId);
        checkIsbnNotUsed(cleanIsbn, bookId);

        // On ne peut pas avoir moins d'exemplaires au total que ceux qui sont déjà sortis
        int borrowed = existing.getTotalCopies() - existing.getAvailableCopies();
        if (totalCopies < borrowed) {
            throw new BusinessRuleException("Impossible de passer à " + totalCopies
                    + " exemplaire(s) : " + borrowed + " sont actuellement empruntés");
        }
        int availableCopies = totalCopies - borrowed;

        Book book = new Book(bookId, cleanIsbn, cleanTitle, cleanPublisher, publicationYear,
                pageCount, totalCopies, availableCopies, category, author);
        if (!bookDao.update(book)) {
            throw new BusinessRuleException("La modification du livre " + bookId + " a échoué");
        }
        return book;
    }

    public void delete(int bookId) {
        Book book = findExisting(bookId);

        int inProgress = loanDao.countInProgressByBook(bookId);
        if (inProgress > 0) {
            throw new BusinessRuleException("Impossible de supprimer « " + book.getTitle() + " » : "
                    + inProgress + " emprunt(s) en cours");
        }
        // Un livre déjà rendu mais présent dans l'historique ne peut pas non plus disparaître (clé étrangère)
        int history = loanDao.countByBook(bookId);
        if (history > 0) {
            throw new BusinessRuleException("Impossible de supprimer « " + book.getTitle() + " » : "
                    + "le livre a un historique de " + history + " emprunt(s) à conserver");
        }
        if (!bookDao.deleteById(bookId)) {
            throw new BusinessRuleException("La suppression du livre " + bookId + " a échoué");
        }
    }


    public Book findDetails(int bookId) {
        return findExisting(bookId);
    }

    public List<Book> findAll() {
        return bookDao.findAll();
    }

    public List<Book> searchByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new BusinessRuleException("Le mot-clé de recherche est obligatoire");
        }
        return bookDao.findByTitle(keyword.trim());
    }

    public Optional<Book> searchByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new BusinessRuleException("L'ISBN de recherche est obligatoire");
        }
        return bookDao.findByIsbn(isbn.trim());
    }

    public List<Book> findByAuthor(int authorId) {
        findAuthor(authorId);
        return bookDao.findByAuthor(authorId);
    }

    public List<Book> findByCategory(int categoryId) {
        findCategory(categoryId);
        return bookDao.findByCategory(categoryId);
    }

    private Book findExisting(int bookId) {
        return bookDao.findById(bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable (id " + bookId + ")"));
    }

    private Category findCategory(int categoryId) {
        return categoryDao.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (id " + categoryId + ")"));
    }

    private Author findAuthor(int authorId) {
        return authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (id " + authorId + ")"));
    }

    private String validateIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new BusinessRuleException("L'ISBN est obligatoire");
        }
        String clean = isbn.trim();
        // 10 à 17 caractères : chiffres, tirets, et X possible à la fin (ancien format ISBN-10)
        if (clean.length() > ISBN_MAX_LENGTH || !clean.matches("[0-9-]{9,16}[0-9Xx]")) {
            throw new BusinessRuleException("L'ISBN n'est pas valide (10 à 17 caractères : chiffres et tirets)");
        }
        return clean;
    }

    private String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("Le titre est obligatoire");
        }
        String clean = title.trim();
        if (clean.length() > TITLE_MAX_LENGTH) {
            throw new BusinessRuleException("Le titre ne doit pas dépasser " + TITLE_MAX_LENGTH + " caractères");
        }
        return clean;
    }

    private String validatePublisher(String publisher) {
        if (publisher == null || publisher.isBlank()) {
            return null;
        }
        String clean = publisher.trim();
        if (clean.length() > PUBLISHER_MAX_LENGTH) {
            throw new BusinessRuleException("L'éditeur ne doit pas dépasser " + PUBLISHER_MAX_LENGTH + " caractères");
        }
        return clean;
    }

    private void validateNumbers(int publicationYear, int pageCount, int totalCopies) {
        int currentYear = LocalDate.now().getYear();
        if (publicationYear < OLDEST_YEAR || publicationYear > currentYear) {
            throw new BusinessRuleException("L'année de publication doit être comprise entre "
                    + OLDEST_YEAR + " et " + currentYear);
        }
        if (pageCount <= 0) {
            throw new BusinessRuleException("Le nombre de pages doit être supérieur à 0");
        }
        if (totalCopies < 1) {
            throw new BusinessRuleException("Le nombre d'exemplaires doit être au moins 1");
        }
    }

    private void checkIsbnNotUsed(String isbn, int ignoreId) {
        Optional<Book> owner = bookDao.findByIsbn(isbn);
        if (owner.isPresent() && owner.get().getId() != ignoreId) {
            throw new BusinessRuleException("L'ISBN " + isbn + " est déjà utilisé par « "
                    + owner.get().getTitle() + " »");
        }
    }
}