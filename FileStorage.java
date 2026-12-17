import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Saves the data in CSV files and loads it when the app starts.
// Each line is one record, and ';' separates the columns.
// In the Big-O notes: n = students, m = enrollments, s = subjects.
public class FileStorage {
    private final Path folder;
    private final Path studentsFile;
    private final Path subjectsFile;
    private final Path enrollmentsFile;

    public FileStorage(String folderName) {
        folder = Path.of(folderName);
        studentsFile = folder.resolve("students.csv");
        subjectsFile = folder.resolve("subjects.csv");
        enrollmentsFile = folder.resolve("enrollments.csv");
    }

    // O(n log n + s log s + m)
    public void save(UniversityService service) throws IOException {
        List<String> students = new ArrayList<>();
        for (Student student : service.getStudentsSortedByName()) {
            students.add(student.getId() + ";" + student.getName());
        }

        List<String> subjects = new ArrayList<>();
        for (Subject subject : service.getSubjectsSortedByCode()) {
            subjects.add(subject.getCode() + ";" + subject.getTitle()
                    + ";" + subject.getCredits());
        }

        List<String> enrollments = new ArrayList<>();
        for (Enrollment enrollment : service.getAllEnrollments()) {
            // An empty last column means "not graded yet"
            String grade = enrollment.getGrade() == null
                    ? "" : enrollment.getGrade().toString();
            enrollments.add(enrollment.getStudent().getId() + ";"
                    + enrollment.getSubject().getCode() + ";" + grade);
        }

        Files.createDirectories(folder);
        Files.write(studentsFile, students);
        Files.write(subjectsFile, subjects);
        Files.write(enrollmentsFile, enrollments);
    }

    // O(n + s + m^2), because enroll() checks for duplicates
    public void load(UniversityService service) throws IOException {
        for (String[] row : readRows(studentsFile, 2)) {
            service.addStudent(row[0], row[1]);
        }
        for (String[] row : readRows(subjectsFile, 3)) {
            service.addSubject(row[0], row[1], Integer.parseInt(row[2]));
        }
        // Enrollments come last: they need the students and subjects
        for (String[] row : readRows(enrollmentsFile, 3)) {
            service.enroll(row[0], row[1]);
            if (!row[2].isEmpty()) {
                service.setGrade(row[0], row[1], Integer.parseInt(row[2]));
            }
        }
    }

    // Reads a file and splits every line into columns
    private List<String[]> readRows(Path file, int columns) throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) {
            return rows; // first run: nothing has been saved yet
        }
        for (String line : Files.readAllLines(file)) {
            if (line.isBlank()) {
                continue;
            }
            // -1 keeps an empty last column
            String[] row = line.split(";", -1);
            if (row.length != columns) {
                throw new IllegalArgumentException("Wrong line in " + file + ": " + line);
            }
            rows.add(row);
        }
        return rows;
    }
}
