
package edu.najah.labmanagement.instructor;

import edu.najah.labmanagement.dao.InstructorDAO;
import edu.najah.labmanagement.model.Instructor;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InstructorDAOTest {

    private InstructorDAO instructorDAO;
    private final List<Integer> createdInstructorIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        instructorDAO = new InstructorDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int instructorId : createdInstructorIds) {
            instructorDAO.deleteInstructor(instructorId);
        }
    }

    @Test
    void shouldAddInstructorAndReturnGeneratedId() throws SQLException {
        Instructor instructor = createInstructor();

        int instructorId = instructorDAO.addInstructor(instructor);
        createdInstructorIds.add(instructorId);

        assertTrue(instructorId > 0);

        Instructor result = instructorDAO.getInstructorById(instructorId);

        assertNotNull(result);
        assertEquals(instructor.getName(), result.getName());
    }

    @Test
    void shouldReturnInstructorById() throws SQLException {
        int instructorId = addTestInstructor();

        Instructor result = instructorDAO.getInstructorById(instructorId);

        assertNotNull(result);
        assertEquals(instructorId, result.getInstructorId());
    }

    @Test
    void shouldReturnAllInstructors() throws SQLException {
        int firstId = addTestInstructor();
        int secondId = addTestInstructor();

        List<Instructor> results = instructorDAO.getAllInstructors();

        assertTrue(results.stream().anyMatch(
                instructor -> instructor.getInstructorId() == firstId
        ));
        assertTrue(results.stream().anyMatch(
                instructor -> instructor.getInstructorId() == secondId
        ));
    }

    @Test
    void shouldUpdateInstructorName() throws SQLException {
        int instructorId = addTestInstructor();
        String updatedName = "Updated-" + UUID.randomUUID();

        Instructor updatedInstructor = new Instructor(
                instructorId,
                updatedName
        );

        boolean updated =
                instructorDAO.updateInstructor(updatedInstructor);

        assertTrue(updated);

        Instructor result =
                instructorDAO.getInstructorById(instructorId);

        assertNotNull(result);
        assertEquals(updatedName, result.getName());
    }

    @Test
    void shouldSearchInstructorsByName() throws SQLException {
        String uniqueName = "Search-" + UUID.randomUUID();

        int instructorId = instructorDAO.addInstructor(
                new Instructor(uniqueName)
        );
        createdInstructorIds.add(instructorId);

        List<Instructor> results =
                instructorDAO.searchInstructors(uniqueName);

        assertTrue(results.stream().anyMatch(
                instructor -> instructor.getInstructorId() == instructorId
        ));
    }

    @Test
    void shouldDeleteInstructor() throws SQLException {
        int instructorId = addTestInstructor();

        boolean deleted =
                instructorDAO.deleteInstructor(instructorId);

        assertTrue(deleted);
        assertNull(instructorDAO.getInstructorById(instructorId));

        createdInstructorIds.remove(Integer.valueOf(instructorId));
    }

    private int addTestInstructor() throws SQLException {
        int instructorId =
                instructorDAO.addInstructor(createInstructor());

        createdInstructorIds.add(instructorId);
        return instructorId;
    }

    private Instructor createInstructor() {
        return new Instructor("Instructor-" + UUID.randomUUID());
    }
}
