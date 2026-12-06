package sn.isi.biblio;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.model.Category;

public class Main {
    public static void main(String[] args) {
        CategoryDao dao = new CategoryDaoImpl();
        System.out.println(dao.findById(6));
        System.out.println(dao.findById(999));
        System.out.println(dao.update(new Category(6, "Sciences")));
        System.out.println(dao.findById(6));
        System.out.println(dao.deleteById(6));
        System.out.println(dao.findAll().size());
    }
}