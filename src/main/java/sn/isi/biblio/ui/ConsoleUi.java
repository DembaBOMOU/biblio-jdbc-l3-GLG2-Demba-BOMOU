package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;

import java.util.Scanner;


public class ConsoleUi {

    private final Scanner scanner = new Scanner(System.in);

    public String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readText(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier.");
            }
        }
    }

    // Pour les modifications : Entrée = garder la valeur actuelle, "-" = vider le champ
    public String readTextOrDefault(String label, String current) {
        String shown = current == null ? "" : current;
        String line = readText(label + " [" + shown + "] : ");
        if (line.isEmpty()) {
            return shown;
        }
        return line.equals("-") ? "" : line;
    }

    // Pareil pour un nombre : Entrée = garder la valeur actuelle
    public int readIntOrDefault(String label, int current) {
        while (true) {
            String line = readText(label + " [" + current + "] : ");
            if (line.isEmpty()) {
                return current;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier.");
            }
        }
    }

    public boolean confirm(String question) {
        String answer = readText(question + " (o/n) : ");
        return answer.equalsIgnoreCase("o") || answer.equalsIgnoreCase("oui");
    }

    // Exécute l'action et transforme les erreurs en messages lisibles
    public void runSafely(Runnable action) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            System.out.println("Refusé : " + e.getMessage());
        } catch (DaoException e) {
            System.out.println("Erreur technique : " + e.getMessage());
        } catch (RuntimeException e) {
            // Tout le reste (ex. base de données éteinte) : message court, pas de pile d'appels
            System.out.println("Erreur inattendue : " + e.getMessage());
        }
    }
}