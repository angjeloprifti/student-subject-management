import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Tests saving and loading in a temporary folder, so real data is not touched
class FileStorageTest {
    @TempDir
    Path folder;

    @Test
    void loadsWhatWasSaved() throws IOException {
        UniversityService first = new UniversityService();
        first.addStudent("S1", "Ana Hoxha");
        first.addSubject("OOP", "Object-Oriented Programming", 6);
        first.addSubject("MATH", "Mathematics", 5);
        first.enroll("S1", "OOP");
        first.enroll("S1", "MATH"); // left without a grade
        first.setGrade("S1", "OOP", 9);
        new FileStorage(folder.toString()).save(first);

        UniversityService second = new UniversityService();
        new FileStorage(folder.toString()).load(second);

        assertEquals("Ana Hoxha", second.findStudentById("S1").getName());
        assertEquals(2, second.getEnrollmentsOfStudent("S1").size());
        assertEquals(9.0, second.getAverageGrade("S1"));
    }

    @Test
    void startsEmptyWhenThereAreNoFiles() throws IOException {
        UniversityService service = new UniversityService();
        new FileStorage(folder.toString()).load(service);
        assertTrue(service.getStudentsSortedByName().isEmpty());
    }

    @Test
    void rejectsDamagedFile() throws IOException {
        Files.write(folder.resolve("students.csv"), List.of("broken line"));
        FileStorage storage = new FileStorage(folder.toString());
        assertThrows(IllegalArgumentException.class,
                () -> storage.load(new UniversityService()));
    }
}
