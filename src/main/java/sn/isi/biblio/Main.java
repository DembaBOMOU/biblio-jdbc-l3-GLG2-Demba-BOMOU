package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.*;
import sn.isi.biblio.service.*;
import sn.isi.biblio.ui.MainMenu;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        new MainMenu().run();
    }
}