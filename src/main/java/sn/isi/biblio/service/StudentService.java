package sn.isi.biblio.service;

import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class StudentService {

    private static final int NUMBER_MAX_LENGTH = 20;
    private static final int NAME_MAX_LENGTH = 100;
    private static final int EMAIL_MAX_LENGTH = 150;
    private static final int PROGRAM_MAX_LENGTH = 100;
    private static final Set<String> LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");
    private static final String EMAIL_PATTERN = "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}";

    private final StudentDao studentDao;
    private final LoanDao loanDao;

    public StudentService() {
        this(new StudentDaoImpl(), new LoanDaoImpl());
    }

    public StudentService(StudentDao studentDao, LoanDao loanDao) {
        this.studentDao = studentDao;
        this.loanDao = loanDao;
    }

    // Creer modifer et supprimer

    public Student create(String studentNumber, String lastName, String firstName,
                          String email, String program, String level) {
        String cleanNumber = validateRequired(studentNumber, "Le matricule", NUMBER_MAX_LENGTH);
        String cleanLastName = validateRequired(lastName, "Le nom", NAME_MAX_LENGTH);
        String cleanFirstName = validateRequired(firstName, "Le prénom", NAME_MAX_LENGTH);
        String cleanEmail = validateEmail(email);
        String cleanProgram = validateOptional(program, "La filière", PROGRAM_MAX_LENGTH);
        String cleanLevel = validateLevel(level);
        checkNumberNotUsed(cleanNumber, 0);
        checkEmailNotUsed(cleanEmail, 0);

        return studentDao.save(new Student(cleanNumber, cleanLastName, cleanFirstName,
                cleanEmail, cleanProgram, cleanLevel));
    }

    public Student update(int studentId, String studentNumber, String lastName, String firstName,
                          String email, String program, String level) {
        findExisting(studentId);
        String cleanNumber = validateRequired(studentNumber, "Le matricule", NUMBER_MAX_LENGTH);
        String cleanLastName = validateRequired(lastName, "Le nom", NAME_MAX_LENGTH);
        String cleanFirstName = validateRequired(firstName, "Le prénom", NAME_MAX_LENGTH);
        String cleanEmail = validateEmail(email);
        String cleanProgram = validateOptional(program, "La filière", PROGRAM_MAX_LENGTH);
        String cleanLevel = validateLevel(level);
        checkNumberNotUsed(cleanNumber, studentId);
        checkEmailNotUsed(cleanEmail, studentId);

        Student student = new Student(studentId, cleanNumber, cleanLastName, cleanFirstName,
                cleanEmail, cleanProgram, cleanLevel);
        if (!studentDao.update(student)) {
            throw new BusinessRuleException("La modification de l'étudiant " + studentId + " a échoué");
        }
        return student;
    }

    public void delete(int studentId) {
        Student student = findExisting(studentId);
        List<Loan> loans = loanDao.findByStudent(studentId);

        long inProgress = loans.stream().filter(loan -> loan.getReturnDate() == null).count();
        if (inProgress > 0) {
            throw new BusinessRuleException("Impossible de supprimer " + fullName(student) + " : "
                    + inProgress + " emprunt(s) en cours");
        }
        // Un étudiant qui a déjà rendu tous ses livres reste dans l'historique des emprunts (clé étrangère)
        if (!loans.isEmpty()) {
            throw new BusinessRuleException("Impossible de supprimer " + fullName(student) + " : "
                    + "il a un historique de " + loans.size() + " emprunt(s) à conserver");
        }
        if (!studentDao.deleteById(studentId)) {
            throw new BusinessRuleException("La suppression de l'étudiant " + studentId + " a échoué");
        }
    }

    public Student findDetails(int studentId) {
        return findExisting(studentId);
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    public Optional<Student> searchByStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new BusinessRuleException("Le matricule de recherche est obligatoire");
        }
        return studentDao.findByStudentNumber(studentNumber.trim());
    }

    public List<Student> searchByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new BusinessRuleException("Le mot-clé de recherche est obligatoire");
        }
        return studentDao.findByName(keyword.trim());
    }

    public List<Loan> findLoanHistory(int studentId) {
        findExisting(studentId);
        return loanDao.findByStudent(studentId);
    }

    private Student findExisting(int studentId) {
        return studentDao.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (id " + studentId + ")"));
    }

    private String validateRequired(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(fieldName + " est obligatoire");
        }
        String clean = value.trim();
        if (clean.length() > maxLength) {
            throw new BusinessRuleException(fieldName + " ne doit pas dépasser " + maxLength + " caractères");
        }
        return clean;
    }

    private String validateOptional(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return validateRequired(value, fieldName, maxLength);
    }
    private String validateEmail(String email) {
        String clean = validateRequired(email, "L'email", EMAIL_MAX_LENGTH).toLowerCase();
        if (!clean.matches(EMAIL_PATTERN)) {
            throw new BusinessRuleException("L'email n'est pas valide (exemple : prenom.nom@etu.example.sn)");
        }
        return clean;
    }

    private String validateLevel(String level) {
        if (level == null || level.isBlank()) {
            throw new BusinessRuleException("Le niveau est obligatoire");
        }
        String clean = level.trim().toUpperCase();
        if (!LEVELS.contains(clean)) {
            throw new BusinessRuleException("Le niveau doit être L1, L2, L3, M1 ou M2");
        }
        return clean;
    }

    private void checkNumberNotUsed(String studentNumber, int ignoreId) {
        Optional<Student> owner = studentDao.findByStudentNumber(studentNumber);
        if (owner.isPresent() && owner.get().getId() != ignoreId) {
            throw new BusinessRuleException("Le matricule " + studentNumber + " est déjà utilisé par "
                    + fullName(owner.get()));
        }
    }

    private void checkEmailNotUsed(String email, int ignoreId) {
        Optional<Student> owner = studentDao.findByEmail(email);
        if (owner.isPresent() && owner.get().getId() != ignoreId) {
            throw new BusinessRuleException("L'email " + email + " est déjà utilisé par "
                    + fullName(owner.get()));
        }
    }

    private String fullName(Student student) {
        return student.getFirstName() + " " + student.getLastName();
    }
}