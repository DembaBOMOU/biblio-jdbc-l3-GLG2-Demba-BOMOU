package sn.isi.biblio.ui;

import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

import java.util.List;

public class StudentMenu {

    private final ConsoleUi ui;
    private final StudentService service;

    public StudentMenu(ConsoleUi ui, StudentService service) {
        this.ui = ui;
        this.service = service;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== ÉTUDIANTS ===");
            System.out.println("1. Lister les étudiants");
            System.out.println("2. Ajouter un étudiant");
            System.out.println("3. Modifier un étudiant");
            System.out.println("4. Supprimer un étudiant");
            System.out.println("5. Rechercher par matricule");
            System.out.println("6. Rechercher par nom");
            System.out.println("7. Historique des emprunts d'un étudiant");
            System.out.println("0. Retour au menu principal");
            int choice = ui.readInt("Votre choix : ");
            switch (choice) {
                case 1 -> ui.runSafely(this::list);
                case 2 -> ui.runSafely(this::add);
                case 3 -> ui.runSafely(this::edit);
                case 4 -> ui.runSafely(this::remove);
                case 5 -> ui.runSafely(this::searchByNumber);
                case 6 -> ui.runSafely(this::searchByName);
                case 7 -> ui.runSafely(this::history);
                case 0 -> back = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void list() {
        Display.printStudents(service.findAll());
    }

    private void add() {
        String number = ui.readText("Matricule : ");
        String lastName = ui.readText("Nom : ");
        String firstName = ui.readText("Prénom : ");
        String email = ui.readText("Email : ");
        String program = ui.readText("Filière (facultatif) : ");
        String level = ui.readText("Niveau (L1, L2, L3, M1, M2) : ");
        Student student = service.create(number, lastName, firstName, email, program, level);
        System.out.println("Étudiant créé avec l'id " + student.getId() + ".");
    }

    private void edit() {
        int id = ui.readInt("Id de l'étudiant à modifier : ");
        Student current = service.findDetails(id);
        System.out.println("Entrée = garder la valeur actuelle, - = vider le champ.");
        String number = ui.readTextOrDefault("Matricule", current.getStudentNumber());
        String lastName = ui.readTextOrDefault("Nom", current.getLastName());
        String firstName = ui.readTextOrDefault("Prénom", current.getFirstName());
        String email = ui.readTextOrDefault("Email", current.getEmail());
        String program = ui.readTextOrDefault("Filière", current.getProgram());
        String level = ui.readTextOrDefault("Niveau", current.getLevel());
        service.update(id, number, lastName, firstName, email, program, level);
        System.out.println("Étudiant modifié.");
    }

    private void remove() {
        int id = ui.readInt("Id de l'étudiant à supprimer : ");
        if (ui.confirm("Supprimer l'étudiant " + id + " ?")) {
            service.delete(id);
            System.out.println("Étudiant supprimé.");
        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private void searchByNumber() {
        String number = ui.readText("Matricule : ");
        service.searchByStudentNumber(number).ifPresentOrElse(
                student -> Display.printStudents(List.of(student)),
                () -> System.out.println("Aucun étudiant avec ce matricule."));
    }

    private void searchByName() {
        String keyword = ui.readText("Nom (ou début de nom) à rechercher : ");
        Display.printStudents(service.searchByName(keyword));
    }

    private void history() {
        int id = ui.readInt("Id de l'étudiant : ");
        Student student = service.findDetails(id);
        System.out.println("Historique de " + Display.studentName(student)
                + " (" + student.getStudentNumber() + ") :");
        Display.printLoans(service.findLoanHistory(id));
    }
}