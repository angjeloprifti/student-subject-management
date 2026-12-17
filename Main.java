import java.io.IOException;
import java.util.List;
import java.util.Scanner;

// Text menu: reads input and shows results. The logic is in UniversityService.
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final UniversityService service = new UniversityService();
    private static final FileStorage storage = new FileStorage("data");

    private static final String MENU = """

            === Student and Subject Management System ===
            Students
               1. Add student
               2. Edit student name
               3. Delete student
               4. Undo last student deletion
               5. Show student by ID
               6. Search students by name
               7. List students by name
               8. List students by average grade
            Subjects
               9. Add subject
              10. Edit subject
              11. Delete subject
              12. List subjects by code
              15. Search subjects by code or title
              16. List subjects by title
              17. List subjects by credits
            Enrollments
              13. Enroll student in subject
              14. Record grade

               0. Exit
            """;

    public static void main(String[] args) {
        try {
            storage.load(service);
        } catch (IOException | IllegalArgumentException e) {
            // Stop here, so the saved files are not overwritten
            System.out.println("Could not load the saved data: " + e.getMessage());
            return;
        }

        int choice;
        do {
            System.out.print(MENU);
            choice = readNumber("Choose an option: ");
            try {
                runOption(choice);
            } catch (IllegalArgumentException e) {
                // Invalid input: show the reason and return to the menu
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);
    }

    private static void runOption(int choice) {
        switch (choice) {
            case 1 -> {
                service.addStudent(readText("Student ID: "), readText("Full name: "));
                saveAndConfirm("Student added.");
            }
            case 2 -> {
                service.renameStudent(readText("Student ID: "), readText("New name: "));
                saveAndConfirm("Name updated.");
            }
            case 3 -> {
                service.deleteStudent(readText("Student ID: "));
                saveAndConfirm("Student deleted.");
            }
            case 4 -> saveAndConfirm("Restored: " + service.undoDelete());
            case 5 -> showStudent();
            case 6 -> printStudents(
                    service.searchStudentsByName(readText("Name or part of it: ")));
            case 7 -> printStudents(service.getStudentsSortedByName());
            case 8 -> printStudents(service.getStudentsSortedByAverage());
            case 9 -> {
                service.addSubject(readText("Subject code: "), readText("Title: "),
                        readNumber("Credits: "));
                saveAndConfirm("Subject added.");
            }
            case 10 -> {
                service.editSubject(readText("Subject code: "), readText("New title: "),
                        readNumber("New credits: "));
                saveAndConfirm("Subject updated.");
            }
            case 11 -> {
                service.deleteSubject(readText("Subject code: "));
                saveAndConfirm("Subject deleted.");
            }
            case 12 -> printSubjects();
            case 13 -> {
                service.enroll(readText("Student ID: "), readText("Subject code: "));
                saveAndConfirm("Student enrolled.");
            }
            case 14 -> {
                service.setGrade(readText("Student ID: "), readText("Subject code: "),
                        readNumber("Grade (4-10): "));
                saveAndConfirm("Grade saved.");
            }
            case 15 -> printSubjects(
                    service.searchSubjects(readText("Subject code or title: ")));
            case 16 -> printSubjects(service.getSubjectsSortedByTitle());
            case 17 -> printSubjects(service.getSubjectsSortedByCredits());
            case 0 -> System.out.println("Goodbye!");
            default -> System.out.println("Please choose a number from the menu.");
        }
    }

    // Saves after every change, so nothing is lost if the app is closed
    private static void saveAndConfirm(String message) {
        System.out.println(message);
        try {
            storage.save(service);
        } catch (IOException e) {
            System.out.println("Warning: the change was not saved: " + e.getMessage());
        }
    }

    private static void showStudent() {
        Student student = service.findStudentById(readText("Student ID: "));
        printStudents(List.of(student));
        for (Enrollment enrollment : service.getEnrollmentsOfStudent(student.getId())) {
            System.out.println("   " + enrollment);
        }
    }

    private static void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
        }
        for (Student student : students) {
            Double average = service.getAverageGrade(student.getId());
            String text = average == null ? "no grades" : String.format("%.2f", average);
            System.out.println(student + " | average: " + text);
        }
    }

    private static void printSubjects() {
        printSubjects(service.getSubjectsSortedByCode());
    }

    // Overload: prints whichever list of subjects it is given
    private static void printSubjects(List<Subject> subjects) {
        if (subjects.isEmpty()) {
            System.out.println("No subjects found.");
        }
        for (Subject subject : subjects) {
            System.out.println(subject);
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.exit(0); // input was closed
        }
        return scanner.nextLine().trim();
    }

    // Keeps asking until the user types a whole number
    private static int readNumber(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number.");
            }
        }
    }
}
