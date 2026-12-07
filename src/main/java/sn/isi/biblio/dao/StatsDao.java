package sn.isi.biblio.dao;

import sn.isi.biblio.model.StatEntry;

import java.util.List;

public interface StatsDao {
    List<StatEntry> topBorrowedBooks(int limit);
    List<StatEntry> loansPerCategory();
    List<StatEntry> mostActiveStudents(int limit);
    double occupancyRate();   // en pourcentage
}