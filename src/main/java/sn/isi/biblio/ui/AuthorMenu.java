package sn.isi.biblio.ui;

import sn.isi.biblio.model.Author;
import sn.isi.biblio.service.AuthorService;

public class AuthorMenu {

    private final ConsoleUi ui;
    private final AuthorService service;

    public AuthorMenu(ConsoleUi ui, AuthorService service) {
        this.ui = ui;
        this.service = service;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== AUTEURS ===");
            System.out.println("1. Lister les auteurs");
            System.out.println("2. Ajouter un auteur");
            System.out.println("3. Modifier un auteur");
            System.out.println("4. Supprimer un auteur");
            System.out.println("5. Rechercher un auteur par nom");
            System.out.println("6. Afficher les livres d'un auteur");
            System.out.println("0. Retour au menu principal");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> ui.runSafely(this::list);
                case 2 -> ui.runSafely(this::add);
                case 3 -> ui.runSafely(this::edit);
                case 4 -> ui.runSafely(this::remove);
                case 5 -> ui.runSafely(this::search);
                case 6 -> ui.runSafely(this::showBooks);
                case 0 -> back = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void list() {
        Display.printAuthors(service.findAll());
    }

    private void add() {
        String lastName = ui.readText("Nom : ");
        String firstName = ui.readText("Prénom (facultatif) : ");
        String nationality = ui.readText("Nationalité (facultatif) : ");
        Author author = service.create(lastName, firstName, nationality);
        System.out.println("Auteur créé avec l'id " + author.getId() + ".");
    }

    private void edit() {
        int id = ui.readInt("Id de l'auteur à modifier : ");
        Author current = service.findDetails(id);
        System.out.println("Entrée = garder la valeur actuelle, - = vider le champ.");
        String lastName = ui.readTextOrDefault("Nom", current.getLastName());
        String firstName = ui.readTextOrDefault("Prénom", current.getFirstName());
        String nationality = ui.readTextOrDefault("Nationalité", current.getNationality());
        service.update(id, lastName, firstName, nationality);
        System.out.println("Auteur modifié.");
    }

    private void remove() {
        int id = ui.readInt("Id de l'auteur à supprimer : ");
        if (ui.confirm("Supprimer l'auteur " + id + " ?")) {
            service.delete(id);
            System.out.println("Auteur supprimé.");
        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private void search() {
        String keyword = ui.readText("Nom (ou début de nom) à rechercher : ");
        Display.printAuthors(service.search(keyword));
    }

    private void showBooks() {
        int id = ui.readInt("Id de l'auteur : ");
        Author author = service.findDetails(id);
        System.out.println("Livres de " + Display.authorName(author) + " :");
        Display.printBooks(service.findBooks(id));
    }
}