package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;
import sn.isi.biblio.model.StatEntry;

import java.util.List;

public class StatsService {

    private static final int TOP_SIZE = 5;

    private final StatsDao statsDao;

    public StatsService() {
        this(new StatsDaoImpl());
    }

    public StatsService(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    public List<StatEntry> topBorrowedBooks() {
        return statsDao.topBorrowedBooks(TOP_SIZE);
    }

    public List<StatEntry> loansPerCategory() {
        return statsDao.loansPerCategory();
    }

    public List<StatEntry> mostActiveStudents() {
        return statsDao.mostActiveStudents(TOP_SIZE);
    }

    public double occupancyRate() {
        return statsDao.occupancyRate();
    }
}