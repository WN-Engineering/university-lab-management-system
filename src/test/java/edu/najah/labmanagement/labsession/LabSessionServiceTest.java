
package edu.najah.labmanagement.labsession;

import edu.najah.labmanagement.dao.InstructorDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.LabSessionDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.Instructor;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.service.LabSessionService;
import edu.najah.labmanagement.util.SessionManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabSessionServiceTest {

    private final LabSessionService service = new LabSessionService();
    private final LabSessionDAO sessionDAO = new LabSessionDAO();
    private final LaboratoryDAO laboratoryDAO = new LaboratoryDAO();
    private final InstructorDAO instructorDAO = new InstructorDAO();

    private final List<Integer> createdSessionIds = new ArrayList<>();

    private int firstLabId;
    private int secondLabId;
    private int instructorId;

    private final LocalDate sessionDate = LocalDate.of(2030, 1, 15);

    @BeforeEach
    void setUp() throws SQLException {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        firstLabId = laboratoryDAO.addLaboratory(
                new Laboratory("Lab-A-" + unique, "Room-A-" + unique)
        );

        secondLabId = laboratoryDAO.addLaboratory(
                new Laboratory("Lab-B-" + unique, "Room-B-" + unique)
        );

        instructorId = instructorDAO.addInstructor(
                new Instructor("Instructor-" + unique)
        );

        SessionManager.setCurrentUser(
                new AppUser(0, "admin", null, "ADMIN", null)
        );
    }

    @AfterEach
    void tearDown() throws SQLException {
        SessionManager.clearSession();

        for (int sessionId : createdSessionIds) {
            sessionDAO.deleteLabSession(sessionId);
        }

        laboratoryDAO.deleteLaboratory(firstLabId);
        laboratoryDAO.deleteLaboratory(secondLabId);
        instructorDAO.deleteInstructor(instructorId);
    }

    @Test
    void shouldRejectOverlappingSessionsInSameLaboratory()
            throws SQLException {

        scheduleSession(
                firstLabId,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.scheduleLabSession(
                        firstLabId,
                        instructorId,
                        sessionDate,
                        LocalTime.of(10, 0),
                        LocalTime.of(12, 0)
                )
        );
    }

    @Test
    void shouldRejectOverlappingSessionsForSameInstructor()
            throws SQLException {

        scheduleSession(
                firstLabId,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.scheduleLabSession(
                        secondLabId,
                        instructorId,
                        sessionDate,
                        LocalTime.of(10, 0),
                        LocalTime.of(12, 0)
                )
        );
    }

    @Test
    void shouldAllowAdjacentSessions()
            throws SQLException {

        scheduleSession(
                firstLabId,
                LocalTime.of(9, 0),
                LocalTime.of(10, 0)
        );

        int secondSessionId = service.scheduleLabSession(
                firstLabId,
                instructorId,
                sessionDate,
                LocalTime.of(10, 0),
                LocalTime.of(11, 0)
        );

        createdSessionIds.add(secondSessionId);

        assertTrue(secondSessionId > 0);
    }

    private void scheduleSession(
            int labId,
            LocalTime startTime,
            LocalTime endTime
    ) throws SQLException {

        int sessionId = service.scheduleLabSession(
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime
        );

        createdSessionIds.add(sessionId);
    }
}
