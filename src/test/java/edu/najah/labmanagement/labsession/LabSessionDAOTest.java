
package edu.najah.labmanagement.labsession;

import edu.najah.labmanagement.dao.InstructorDAO;
import edu.najah.labmanagement.dao.LabSessionDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.Instructor;
import edu.najah.labmanagement.model.LabSession;
import edu.najah.labmanagement.model.Laboratory;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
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

class LabSessionDAOTest {

    private LabSessionDAO sessionDAO;
    private LaboratoryDAO laboratoryDAO;
    private InstructorDAO instructorDAO;

    private final List<Integer> createdSessionIds = new ArrayList<>();
    private final List<Integer> createdLabIds = new ArrayList<>();
    private final List<Integer> createdInstructorIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        sessionDAO = new LabSessionDAO();
        laboratoryDAO = new LaboratoryDAO();
        instructorDAO = new InstructorDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int sessionId : createdSessionIds) {
            sessionDAO.deleteLabSession(sessionId);
        }

        for (int labId : createdLabIds) {
            laboratoryDAO.deleteLaboratory(labId);
        }

        for (int instructorId : createdInstructorIds) {
            instructorDAO.deleteInstructor(instructorId);
        }
    }

    @Test
    void shouldAddSessionAndReturnGeneratedId() throws SQLException {
        LabSession session = createTestSession();

        int sessionId = sessionDAO.addLabSession(session);
        createdSessionIds.add(sessionId);

        LabSession result = sessionDAO.getLabSessionById(sessionId);

        assertTrue(sessionId > 0);
        assertNotNull(result);
        assertEquals(session.getLabId(), result.getLabId());
        assertEquals(session.getInstructorId(), result.getInstructorId());
        assertEquals(session.getSessionDate(), result.getSessionDate());
        assertEquals(session.getStartTime(), result.getStartTime());
        assertEquals(session.getEndTime(), result.getEndTime());
    }

    @Test
    void shouldReturnSessionsByDate() throws SQLException {
        LabSession session = createTestSession();
        int sessionId = addTestSession(session);

        List<LabSession> results =
                sessionDAO.getLabSessionsByDate(session.getSessionDate());

        assertTrue(results.stream().anyMatch(
                result -> result.getSessionId() == sessionId
        ));
    }

    @Test
    void shouldReturnSessionsByLabId() throws SQLException {
        LabSession session = createTestSession();
        int sessionId = addTestSession(session);

        List<LabSession> results =
                sessionDAO.getLabSessionsByLabId(session.getLabId());

        assertTrue(results.stream().anyMatch(
                result -> result.getSessionId() == sessionId
        ));
    }

    @Test
    void shouldReturnSessionsByInstructorId() throws SQLException {
        LabSession session = createTestSession();
        int sessionId = addTestSession(session);

        List<LabSession> results =
                sessionDAO.getLabSessionsByInstructorId(
                        session.getInstructorId()
                );

        assertTrue(results.stream().anyMatch(
                result -> result.getSessionId() == sessionId
        ));
    }

    @Test
    void shouldUpdateSession() throws SQLException {
        LabSession session = createTestSession();
        int sessionId = addTestSession(session);

        LocalDate updatedDate = session.getSessionDate().plusDays(1);
        LocalTime updatedStart = LocalTime.of(11, 0);
        LocalTime updatedEnd = LocalTime.of(12, 30);

        LabSession updatedSession = new LabSession(
                sessionId,
                session.getLabId(),
                session.getInstructorId(),
                updatedDate,
                updatedStart,
                updatedEnd
        );

        boolean updated = sessionDAO.updateLabSession(updatedSession);

        assertTrue(updated);

        LabSession result = sessionDAO.getLabSessionById(sessionId);

        assertEquals(updatedDate, result.getSessionDate());
        assertEquals(updatedStart, result.getStartTime());
        assertEquals(updatedEnd, result.getEndTime());
    }

    @Test
    void shouldDeleteSession() throws SQLException {
        int sessionId = addTestSession(createTestSession());

        boolean deleted = sessionDAO.deleteLabSession(sessionId);

        assertTrue(deleted);
        assertNull(sessionDAO.getLabSessionById(sessionId));

        createdSessionIds.remove(Integer.valueOf(sessionId));
    }

    private LabSession createTestSession() throws SQLException {
        int labId = laboratoryDAO.addLaboratory(
                new Laboratory(
                        "Session Test " + UUID.randomUUID(),
                        "S" + UUID.randomUUID().toString().substring(0, 8)
                )
        );
        createdLabIds.add(labId);

        int instructorId = instructorDAO.addInstructor(
                new Instructor("Session Instructor " + UUID.randomUUID())
        );
        createdInstructorIds.add(instructorId);

        LocalDate date = LocalDate.now().plusDays(30);

        return new LabSession(
                labId,
                instructorId,
                date,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0)
        );
    }

    private int addTestSession(LabSession session) throws SQLException {
        int sessionId = sessionDAO.addLabSession(session);
        createdSessionIds.add(sessionId);
        return sessionId;
    }
}
