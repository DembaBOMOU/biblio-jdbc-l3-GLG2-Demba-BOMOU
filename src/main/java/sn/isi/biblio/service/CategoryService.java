package sn.isi.biblio.service;

import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.List;

public class CategoryService {

    private static final int LABEL_MAX_LENGTH = 100;   // même taille que VARCHAR(100) dans la table

    private final CategoryDao categoryDao;
    private final BookDao bookDao;

    public CategoryService() {
        this(new CategoryDaoImpl(), new BookDaoImpl());
    }

    public CategoryService(CategoryDao categoryDao, BookDao bookDao) {
        this.categoryDao = categoryDao;
        this.bookDao = bookDao;
    }

    public Category create(String label) {
        String cleanLabel = validateLabel(label);
        checkLabelNotUsed(cleanLabel, 0);
        return categoryDao.save(new Category(0, cleanLabel));
    }

    public Category rename(int categoryId, String newLabel) {
        String cleanLabel = validateLabel(newLabel);
        findExisting(categoryId);
        checkLabelNotUsed(cleanLabel, categoryId);
        Category category = new Category(categoryId, cleanLabel);
        if (!categoryDao.update(category)) {
            throw new BusinessRuleException("La modification de la catégorie " + categoryId + " a échoué");
        }
        return category;
    }

    public void delete(int categoryId) {
        Category category = findExisting(categoryId);
        int bookCount = bookDao.countByCategory(categoryId);
        if (bookCount > 0) {
            throw new BusinessRuleException("Impossible de supprimer « " + category.getLabel() + " » : "
                    + bookCount + " livre(s) y sont rattachés");
        }
        if (!categoryDao.deleteById(categoryId)) {
            throw new BusinessRuleException("La suppression de la catégorie " + categoryId + " a échoué");
        }
    }

    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    public int countBooks(int categoryId) {
        return bookDao.countByCategory(categoryId);
    }

    private Category findExisting(int categoryId) {
        return categoryDao.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (id " + categoryId + ")"));
    }

    private String validateLabel(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessRuleException("Le libellé de la catégorie est obligatoire");
        }
        String clean = label.trim();
        if (clean.length() > LABEL_MAX_LENGTH) {
            throw new BusinessRuleException("Le libellé ne doit pas dépasser " + LABEL_MAX_LENGTH + " caractères");
        }
        return clean;
    }

    private void checkLabelNotUsed(String label, int ignoreId) {
        boolean alreadyUsed = categoryDao.findAll().stream()
                .anyMatch(c -> c.getId() != ignoreId && c.getLabel().equalsIgnoreCase(label));
        if (alreadyUsed) {
            throw new BusinessRuleException("La catégorie « " + label + " » existe déjà");
        }
    }
}