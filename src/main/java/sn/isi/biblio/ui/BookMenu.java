package sn.isi.biblio.ui;

import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;

public class BookMenu {

    private final ConsoleUi ui;
    private final BookService bookService;
    private final CategoryService categoryService;
    private final AuthorService authorService;

    public BookMenu(ConsoleUi ui, BookService bookService,
                    CategoryService categoryService, AuthorService authorService) {
        this.ui = ui;
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.authorService = authorService;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== LIVRES ===");
            System.out.println("1. Lister les livres");
            System.out.println("2. Ajouter un livre");
            System.out.println("3. Modifier un livre");
            System.out.println("4. Supprimer un livre");
            System.out.println("5. Afficher le détail d'un livre");
            System.out.println("6. Rechercher par titre");
            System.out.println("7. Rechercher par ISBN");
            System.out.println("8. Rechercher par auteur");
            System.out.println("9. Rechercher par catégorie");
            System.out.println("0. Retour au menu principal");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> ui.runSafely(this::list);
                case 2 -> ui.runSafely(this::add);
                case 3 -> ui.runSafely(this::edit);
                case 4 -> ui.runSafely(this::remove);
                case 5 -> ui.runSafely(this::details);
                case 6 -> ui.runSafely(this::searchByTitle);
                case 7 -> ui.runSafely(this::searchByIsbn);
                case 8 -> ui.runSafely(this::searchByAuthor);
                case 9 -> ui.runSafely(this::searchByCategory);
                case 0 -> back = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void list() {
        Display.printBooks(bookService.findAll());
    }

    private void add() {
        String isbn = ui.readText("ISBN (ex. 978-2-1000-0001-0) : ");
        String title = ui.readText("Titre : ");
        String publisher = ui.readText("Éditeur (facultatif) : ");
        int year = ui.readInt("Année de publication : ");
        int pages = ui.readInt("Nombre de pages : ");
        int copies = ui.readInt("Nombre d'exemplaires : ");
        showCategories();
        int categoryId = ui.readInt("Id de la catégorie : ");
        showAuthors();
        int authorId = ui.readInt("Id de l'auteur : ");

        Book book = bookService.create(isbn, title, publisher, year, pages, copies, categoryId, authorId);
        System.out.println("Livre créé avec l'id " + book.getId() + ".");
    }

    private void edit() {
        int id = ui.readInt("Id du livre à modifier : ");
        Book current = bookService.findDetails(id);
        System.out.println("Entrée = garder la valeur actuelle, - = vider le champ.");
        String isbn = ui.readTextOrDefault("ISBN", current.getIsbn());
        String title = ui.readTextOrDefault("Titre", current.getTitle());
        String publisher = ui.readTextOrDefault("Éditeur", current.getPublisher());
        int year = ui.readIntOrDefault("Année de publication", current.getPublicationYear());
        int pages = ui.readIntOrDefault("Nombre de pages", current.getPageCount());
        int copies = ui.readIntOrDefault("Nombre d'exemplaires", current.getTotalCopies());
        showCategories();
        int categoryId = ui.readIntOrDefault("Id de la catégorie", current.getCategory().getId());
        showAuthors();
        int authorId = ui.readIntOrDefault("Id de l'auteur", current.getAuthor().getId());

        bookService.update(id, isbn, title, publisher, year, pages, copies, categoryId, authorId);
        System.out.println("Livre modifié.");
    }

    private void remove() {
        int id = ui.readInt("Id du livre à supprimer : ");
        if (ui.confirm("Supprimer le livre " + id + " ?")) {
            bookService.delete(id);
            System.out.println("Livre supprimé.");
        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private void details() {
        int id = ui.readInt("Id du livre : ");
        Display.printBookDetails(bookService.findDetails(id));
    }

    private void searchByTitle() {
        String keyword = ui.readText("Mot du titre à rechercher : ");
        Display.printBooks(bookService.searchByTitle(keyword));
    }

    private void searchByIsbn() {
        String isbn = ui.readText("ISBN : ");
        bookService.searchByIsbn(isbn).ifPresentOrElse(
                Display::printBookDetails,
                () -> System.out.println("Aucun livre avec cet ISBN."));
    }

    private void searchByAuthor() {
        showAuthors();
        int authorId = ui.readInt("Id de l'auteur : ");
        Display.printBooks(bookService.findByAuthor(authorId));
    }

    private void searchByCategory() {
        showCategories();
        int categoryId = ui.readInt("Id de la catégorie : ");
        Display.printBooks(bookService.findByCategory(categoryId));
    }

    // Petits rappels pour que l'utilisateur sache quels ids il peut saisir
    private void showCategories() {
        System.out.println("Catégories disponibles :");
        for (Category category : categoryService.findAll()) {
            System.out.println("  " + category.getId() + " - " + category.getLabel());
        }
    }

    private void showAuthors() {
        System.out.println("Auteurs disponibles :");
        for (Author author : authorService.findAll()) {
            System.out.println("  " + author.getId() + " - " + Display.authorName(author));
        }
    }
}