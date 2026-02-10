import edu.course.gradebook.Gradebook;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GradebookTest {

    @Test
    void testAddStudent() {
        var gb = new Gradebook();
        assertTrue(gb.addStudent("Alice"));
        assertFalse(gb.addStudent("Alice"));
    }

    @Test
    void testAddGrade() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        assertTrue(gb.addGrade("Alice", 90));
        assertFalse(gb.addGrade("Bob", 80));
    }

    @Test
    void testRemoveStudent() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        assertTrue(gb.removeStudent("Alice"));
        assertFalse(gb.removeStudent("Alice"));
    }

    @Test
    void testAverageFor() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        gb.addGrade("Alice", 80);
        gb.addGrade("Alice", 90);
        assertEquals(85.0, gb.averageFor("Alice").get());
        assertTrue(gb.averageFor("Bob").isEmpty());
    }

    @Test
    void testLetterGrade() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        gb.addGrade("Alice", 95);
        assertEquals("A", gb.letterGradeFor("Alice").get());
    }

    @Test
    void testClassAverage() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        gb.addStudent("Bob");
        gb.addGrade("Alice", 90);
        gb.addGrade("Bob", 80);
        assertEquals(85.0, gb.classAverage().get());
    }

    @Test
    void testUndo() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        gb.addGrade("Alice", 90);
        assertTrue(gb.undo());
        assertTrue(gb.findStudentGrades("Alice").get().isEmpty());
    }

    @Test
    void testRecentLog() {
        var gb = new Gradebook();
        gb.addStudent("Alice");
        gb.addStudent("Bob");
        var logs = gb.recentLog(5);
        assertEquals(2, logs.size());
    }
}