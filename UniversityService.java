import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Application logic: manages students, subjects and enrollments.
// In the Big-O notes: n = students, m = enrollments, s = subjects.
public class UniversityService {
    // HashMap: fast lookup by student ID or subject code
    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Subject> subjects = new HashMap<>();
    // ArrayList: a list of enrollments that grows as needed
    private final List<Enrollment> enrollments = new ArrayList<>();
    // Stack: the last student deleted is the first one restored
    private final Deque<DeletedStudent> undoStack = new ArrayDeque<>();

    // Everything needed to restore a deleted student
    private static class DeletedStudent {
        private final Student student;
        private final List<Enrollment> enrollments;

        DeletedStudent(Student student, List<Enrollment> enrollments) {
            this.student = student;
            this.enrollments = enrollments;
        }
    }

    // ---------- Students ----------

    public void addStudent(String id, String name) {
        String key = normalize(id);
        checkNoSemicolon(key);
        checkNoSemicolon(name);
        if (students.containsKey(key)) {
            throw new IllegalArgumentException("A student with ID " + key + " already exists");
        }
        students.put(key, new Student(key, name));
    }

    // HashMap lookup: O(1) on average
    public Student findStudentById(String id) {
        Student student = students.get(normalize(id));
        if (student == null) {
            throw new IllegalArgumentException("No student with ID " + normalize(id));
        }
        return student;
    }

    public void renameStudent(String id, String newName) {
        checkNoSemicolon(newName);
        findStudentById(id).setName(newName);
    }

    // O(m): goes through the enrollments
    public void deleteStudent(String id) {
        Student student = findStudentById(id);
        List<Enrollment> removed = getEnrollmentsOfStudent(id);
        enrollments.removeIf(e -> e.getStudent() == student);
        students.remove(student.getId());
        undoStack.push(new DeletedStudent(student, removed));
    }

    // O(k), where k = enrollments of the restored student
    public Student undoDelete() {
        DeletedStudent last = undoStack.peek();
        if (last == null) {
            throw new IllegalArgumentException("Nothing to undo");
        }
        String id = last.student.getId();
        if (students.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Cannot undo: ID " + id + " is now used by another student");
        }
        undoStack.pop();
        students.put(id, last.student);
        for (Enrollment e : last.enrollments) {
            // Skip subjects that were deleted in the meantime
            if (subjects.get(e.getSubject().getCode()) == e.getSubject()) {
                enrollments.add(e);
            }
        }
        return last.student;
    }

    // Linear search: O(n)
    public List<Student> searchStudentsByName(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Type a name or part of a name");
        }
        String wanted = text.trim().toLowerCase();
        List<Student> result = new ArrayList<>();
        for (Student student : students.values()) {
            if (student.getName().toLowerCase().contains(wanted)) {
                result.add(student);
            }
        }
        return result;
    }

    // Sorting: O(n log n)
    public List<Student> getStudentsSortedByName() {
        List<Student> result = new ArrayList<>(students.values());
        result.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    // Highest average first, students without grades last.
    // O(n * m) to calculate the averages, then O(n log n) to sort.
    public List<Student> getStudentsSortedByAverage() {
        Map<String, Double> averages = new HashMap<>();
        for (Student student : students.values()) {
            Double average = getAverageGrade(student.getId());
            averages.put(student.getId(), average == null ? 0.0 : average);
        }
        List<Student> result = new ArrayList<>(students.values());
        result.sort((a, b) -> Double.compare(averages.get(b.getId()), averages.get(a.getId())));
        return result;
    }

    // ---------- Subjects ----------

    public void addSubject(String code, String title, int credits) {
        String key = normalize(code);
        checkNoSemicolon(key);
        checkNoSemicolon(title);
        if (subjects.containsKey(key)) {
            throw new IllegalArgumentException("A subject with code " + key + " already exists");
        }
        subjects.put(key, new Subject(key, title, credits));
    }

    public Subject findSubjectByCode(String code) {
        Subject subject = subjects.get(normalize(code));
        if (subject == null) {
            throw new IllegalArgumentException("No subject with code " + normalize(code));
        }
        return subject;
    }

    public void editSubject(String code, String newTitle, int newCredits) {
        checkNoSemicolon(newTitle);
        findSubjectByCode(code).update(newTitle, newCredits);
    }

    public void deleteSubject(String code) {
        Subject subject = findSubjectByCode(code);
        enrollments.removeIf(e -> e.getSubject() == subject);
        subjects.remove(subject.getCode());
    }

    public List<Subject> getSubjectsSortedByCode() {
        List<Subject> result = new ArrayList<>(subjects.values());
        result.sort(Comparator.comparing(Subject::getCode));
        return result;
    }

    // Linear search O(s), then sorts the matches: O(s log s) in the worst case
    public List<Subject> searchSubjects(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Type a subject code or title");
        }

        String wanted = text.trim().toLowerCase(Locale.ROOT);
        List<Subject> result = new ArrayList<>();
        for (Subject subject : subjects.values()) {
            if (subject.getCode().toLowerCase(Locale.ROOT).contains(wanted)
                    || subject.getTitle().toLowerCase(Locale.ROOT).contains(wanted)) {
                result.add(subject);
            }
        }
        result.sort(Comparator.comparing(Subject::getCode));
        return result;
    }

    // Sorting: O(s log s). Equal titles are ordered by code.
    public List<Subject> getSubjectsSortedByTitle() {
        List<Subject> result = new ArrayList<>(subjects.values());
        result.sort(Comparator.comparing(
                Subject::getTitle, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Subject::getCode));
        return result;
    }

    // Sorting: O(s log s). Fewest credits first, then by code.
    public List<Subject> getSubjectsSortedByCredits() {
        List<Subject> result = new ArrayList<>(subjects.values());
        result.sort(Comparator.comparingInt(Subject::getCredits)
                .thenComparing(Subject::getCode));
        return result;
    }

    // ---------- Enrollments and grades ----------

    // O(m): first checks that the enrollment does not already exist
    public void enroll(String studentId, String subjectCode) {
        Student student = findStudentById(studentId);
        Subject subject = findSubjectByCode(subjectCode);
        if (findEnrollment(student, subject) != null) {
            throw new IllegalArgumentException("The student is already enrolled in this subject");
        }
        enrollments.add(new Enrollment(student, subject));
    }

    public void setGrade(String studentId, String subjectCode, int grade) {
        Enrollment enrollment = findEnrollment(
                findStudentById(studentId), findSubjectByCode(subjectCode));
        if (enrollment == null) {
            throw new IllegalArgumentException("The student is not enrolled in this subject");
        }
        enrollment.setGrade(grade);
    }

    // Returns a copy, so other classes cannot change the real list
    public List<Enrollment> getAllEnrollments() {
        return new ArrayList<>(enrollments);
    }

    public List<Enrollment> getEnrollmentsOfStudent(String studentId) {
        Student student = findStudentById(studentId);
        List<Enrollment> result = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getStudent() == student) {
                result.add(e);
            }
        }
        return result;
    }

    // Returns null if the student has no grades yet
    public Double getAverageGrade(String studentId) {
        int sum = 0;
        int count = 0;
        for (Enrollment e : getEnrollmentsOfStudent(studentId)) {
            if (e.getGrade() != null) {
                sum += e.getGrade();
                count++;
            }
        }
        if (count == 0) {
            return null;
        }
        return (double) sum / count;
    }

    private Enrollment findEnrollment(Student student, Subject subject) {
        for (Enrollment e : enrollments) {
            if (e.getStudent() == student && e.getSubject() == subject) {
                return e;
            }
        }
        return null;
    }

    // ';' separates the columns in the saved files, so text cannot contain it
    private void checkNoSemicolon(String text) {
        if (text != null && text.contains(";")) {
            throw new IllegalArgumentException("The character ; is not allowed");
        }
    }

    // So that "s1" and "S1" count as the same ID
    private String normalize(String key) {
        return key == null ? "" : key.trim().toUpperCase();
    }
}
