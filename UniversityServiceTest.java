import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tests for the application logic: normal cases and invalid input
class UniversityServiceTest {
    private UniversityService service;

    // Runs before every test, so each test starts with the same data
    @BeforeEach
    void setUp() {
        service = new UniversityService();
        service.addStudent("S1", "Ana Hoxha");
        service.addStudent("S2", "Ben Krasniqi");
        service.addSubject("OOP", "Object-Oriented Programming", 6);
        service.addSubject("MATH", "Mathematics", 5);
    }

    // ---------- Students ----------

    @Test
    void findsStudentByIdIgnoringCase() {
        assertEquals("Ana Hoxha", service.findStudentById("s1").getName());
    }

    @Test
    void rejectsUnknownStudentId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findStudentById("S99"));
    }

    @Test
    void rejectsDuplicateStudentId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addStudent("s1", "Another Person"));
    }

    @Test
    void rejectsEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addStudent("S3", " "));
    }

    @Test
    void rejectsSemicolonInName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addStudent("S3", "Bad;Name"));
    }

    @Test
    void undoRestoresDeletedStudentAndGrades() {
        service.enroll("S1", "OOP");
        service.setGrade("S1", "OOP", 9);

        service.deleteStudent("S1");
        assertThrows(IllegalArgumentException.class,
                () -> service.findStudentById("S1"));

        service.undoDelete();
        assertEquals(9.0, service.getAverageGrade("S1"));
    }

    @Test
    void undoWithNothingDeletedFails() {
        assertThrows(IllegalArgumentException.class, () -> service.undoDelete());
    }

    // ---------- Search and sorting ----------

    @Test
    void searchesNamesByPartIgnoringCase() {
        List<Student> result = service.searchStudentsByName("HOX");
        assertEquals(1, result.size());
        assertEquals("S1", result.get(0).getId());
    }

    @Test
    void sortsStudentsByName() {
        service.addStudent("S3", "Alba Gashi");

        List<Student> result = service.getStudentsSortedByName();

        assertEquals("S3", result.get(0).getId());
        assertEquals("S1", result.get(1).getId());
        assertEquals("S2", result.get(2).getId());
    }

    @Test
    void sortsByAverageWithUngradedStudentsLast() {
        service.addStudent("S3", "Cela Dema");
        service.enroll("S1", "OOP");
        service.setGrade("S1", "OOP", 7);
        service.enroll("S2", "OOP");
        service.setGrade("S2", "OOP", 10);

        List<Student> result = service.getStudentsSortedByAverage();

        assertEquals("S2", result.get(0).getId());
        assertEquals("S1", result.get(1).getId());
        assertEquals("S3", result.get(2).getId());
    }

    // ---------- Enrollments and grades ----------

    @Test
    void calculatesAverageGrade() {
        service.enroll("S1", "OOP");
        service.enroll("S1", "MATH");
        service.setGrade("S1", "OOP", 9);
        service.setGrade("S1", "MATH", 6);
        assertEquals(7.5, service.getAverageGrade("S1"));
    }

    @Test
    void averageIsNullWithoutGrades() {
        assertNull(service.getAverageGrade("S1"));
    }

    @Test
    void acceptsOnlyGradesFrom4To10() {
        service.enroll("S1", "OOP");
        service.setGrade("S1", "OOP", 4);
        service.setGrade("S1", "OOP", 10);
        assertThrows(IllegalArgumentException.class,
                () -> service.setGrade("S1", "OOP", 3));
        assertThrows(IllegalArgumentException.class,
                () -> service.setGrade("S1", "OOP", 11));
    }

    @Test
    void rejectsEnrollingTwice() {
        service.enroll("S1", "OOP");
        assertThrows(IllegalArgumentException.class,
                () -> service.enroll("S1", "OOP"));
    }

    // ---------- Subjects ----------

    @Test
    void invalidEditKeepsOldSubject() {
        assertThrows(IllegalArgumentException.class,
                () -> service.editSubject("OOP", "New title", -1));
        assertEquals("Object-Oriented Programming",
                service.findSubjectByCode("OOP").getTitle());
    }

    @Test
    void deletingSubjectRemovesItsEnrollments() {
        service.enroll("S1", "OOP");
        service.deleteSubject("OOP");
        assertTrue(service.getEnrollmentsOfStudent("S1").isEmpty());
    }

    @Test
    void searchesSubjectsByTitle() {
        List<Subject> result = service.searchSubjects("mathem");
        assertEquals(1, result.size());
        assertEquals("MATH", result.get(0).getCode());
    }

    @Test
    void sortsSubjectsByTitleAndByCredits() {
        service.addSubject("ALG", "Algorithms", 8);

        assertEquals("ALG", service.getSubjectsSortedByTitle().get(0).getCode());
        assertEquals("MATH", service.getSubjectsSortedByCredits().get(0).getCode());
        assertEquals("ALG", service.getSubjectsSortedByCredits().get(2).getCode());
    }
}
