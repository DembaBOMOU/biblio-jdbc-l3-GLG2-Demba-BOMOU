package sn.isi.biblio.ui;

import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;

import java.util.List;

public class CategoryMenu {

    private final ConsoleUi ui;
    private final CategoryService service;

    public CategoryMenu(ConsoleUi ui, CategoryService service) {
        this.ui = ui;
        this.service = service;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== CATÉGORIES ===");
            System.out.println("1. Lister les catégories");
            System.out.println("2. Ajouter une catégorie");
            System.out.println("3. Modifier une catégorie");
            System.out.println("4. Supprimer une catégorie");
            System.out.println("0. Retour au menu principal");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> ui.runSafely(this::list);
                case 2 -> ui.runSafely(this::add);
                case 3 -> ui.runSafely(this::edit);
                case 4 -> ui.runSafely(this::remove);
                case 0 -> back = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void list() {
        List<Category> categories = service.findAll();
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie.");
            return;
        }
        System.out.printf("%-4s %-28s %s%n", "ID", "LIBELLÉ", "LIVRES");
        for (Category category : categories) {
            System.out.printf("%-4d %-28s %d%n",
                    category.getId(), category.getLabel(), service.countBooks(category.getId()));
        }
    }

    private void add() {
        String label = ui.readText("Libellé de la nouvelle catégorie : ");
        Category category = service.create(label);
        System.out.println("Catégorie créée avec l'id " + category.getId() + ".");
    }

    private void edit() {
        int id = ui.readInt("Id de la catégorie à modifier : ");
        String label = ui.readText("Nouveau libellé : ");
        service.rename(id, label);
        System.out.println("Catégorie modifiée.");
    }

    private void remove() {
        int id = ui.readInt("Id de la catégorie à supprimer : ");
        if (ui.confirm("Supprimer la catégorie " + id + " ?")) {
            service.delete(id);
            System.out.println("Catégorie supprimée.");
        } else {
            System.out.println("Suppression annulée.");
        }
    }
}