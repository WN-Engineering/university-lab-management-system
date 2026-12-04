
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LabSessionDAO;
import edu.najah.labmanagement.model.LabSession;
import edu.najah.labmanagement.model.Laboratory;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LabSessionService {

    private final LabSessionDAO labSessionDAO;
    private final AuthorizationService authorizationService;

    public LabSessionService() {
        this.labSessionDAO = new LabSessionDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int scheduleLabSession(
            int labId,
            int instructorId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime
    ) throws SQLException {

        authorizationService.requireLabAccess(labId);
        validateSessionData(
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime
        );

        validateNoConflict(
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime,
                0
        );

        LabSession labSession = new LabSession(
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime
        );

        return labSessionDAO.addLabSession(labSession);
    }

    public LabSession getLabSessionById(int sessionId)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(sessionId);

        LabSession labSession =
                labSessionDAO.getLabSessionById(sessionId);

        if (labSession == null) {
            throw new IllegalArgumentException("Lab session not found.");
        }

        authorizationService.requireLabAccess(labSession.getLabId());

        return labSession;
    }

    public List<LabSession> getAllLabSessions() throws SQLException {

        authorizationService.requireAuthenticatedUser();

        List<LabSession> sessions = labSessionDAO.getAllLabSessions();

        Set<Integer> accessibleLabIds =
                authorizationService.getAccessibleLaboratories()
                        .stream()
                        .map(Laboratory::getLabId)
                        .collect(Collectors.toSet());

        return sessions.stream()
                .filter(session ->
                        accessibleLabIds.contains(session.getLabId())
                )
                .toList();
    }

    public List<LabSession> getLabSessionsByDate(LocalDate date)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();

        if (date == null) {
            throw new IllegalArgumentException(
                    "Session date is required."
            );
        }

        return getAllLabSessions().stream()
                .filter(session -> session.getSessionDate().equals(date))
                .toList();
    }

    public List<LabSession> getLabSessionsByLabId(int labId)
            throws SQLException {

        authorizationService.requireLabAccess(labId);

        return labSessionDAO.getLabSessionsByLabId(labId);
    }

    public List<LabSession> getLabSessionsByInstructorId(int instructorId)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(instructorId);

        return getAllLabSessions().stream()
                .filter(session ->
                        session.getInstructorId() == instructorId
                )
                .toList();
    }

    public boolean updateLabSession(
            int sessionId,
            int labId,
            int instructorId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime
    ) throws SQLException {

        validateId(sessionId);

        LabSession existingSession =
                labSessionDAO.getLabSessionById(sessionId);

        if (existingSession == null) {
            throw new IllegalArgumentException("Lab session not found.");
        }

        authorizationService.requireLabAccess(existingSession.getLabId());
        authorizationService.requireLabAccess(labId);

        validateSessionData(
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime
        );

        validateNoConflict(
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime,
                sessionId
        );

        LabSession updatedSession = new LabSession(
                sessionId,
                labId,
                instructorId,
                sessionDate,
                startTime,
                endTime
        );

        if (!labSessionDAO.updateLabSession(updatedSession)) {
            throw new IllegalArgumentException("Lab session not found.");
        }

        return true;
    }

    public boolean deleteLabSession(int sessionId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(sessionId);

        if (!labSessionDAO.deleteLabSession(sessionId)) {
            throw new IllegalArgumentException("Lab session not found.");
        }

        return true;
    }

    private void validateSessionData(
            int labId,
            int instructorId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime
    ) {

        validateId(labId);
        validateId(instructorId);

        if (sessionDate == null) {
            throw new IllegalArgumentException(
                    "Session date is required."
            );
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Session start time and end time are required."
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Session end time must be after start time."
            );
        }
    }

    private void validateNoConflict(
            int labId,
            int instructorId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            int excludedSessionId
    ) throws SQLException {

        List<LabSession> sessions = labSessionDAO.getAllLabSessions();

        for (LabSession existing : sessions) {

            if (existing.getSessionId() == excludedSessionId) {
                continue;
            }

            if (!existing.getSessionDate().equals(sessionDate)) {
                continue;
            }

            boolean timeOverlap =
                    startTime.isBefore(existing.getEndTime())
                    && endTime.isAfter(existing.getStartTime());

            if (!timeOverlap) {
                continue;
            }

            if (existing.getLabId() == labId) {
                throw new IllegalArgumentException(
                        "The laboratory already has a session "
                        + "during this time."
                );
            }

            if (existing.getInstructorId() == instructorId) {
                throw new IllegalArgumentException(
                        "The instructor already has a session "
                        + "during this time."
                );
            }
        }
    }

    private void validateId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be greater than zero."
            );
        }
    }
}
