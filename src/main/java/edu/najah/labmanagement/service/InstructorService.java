
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.InstructorDAO;
import edu.najah.labmanagement.model.Instructor;
import java.sql.SQLException;
import java.util.List;

public class InstructorService {

    private final InstructorDAO instructorDAO;
    private final AuthorizationService authorizationService;

    public InstructorService() {
        this.instructorDAO = new InstructorDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int addInstructor(String name) throws SQLException {

        authorizationService.requireAdmin();
        validateName(name);

        Instructor instructor = new Instructor(name.trim());

        return instructorDAO.addInstructor(instructor);
    }

    public Instructor getInstructorById(int instructorId)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(instructorId);

        Instructor instructor =
                instructorDAO.getInstructorById(instructorId);

        if (instructor == null) {
            throw new IllegalArgumentException("Instructor not found.");
        }

        return instructor;
    }

    public List<Instructor> getAllInstructors() throws SQLException {

        authorizationService.requireAuthenticatedUser();

        return instructorDAO.getAllInstructors();
    }

    public List<Instructor> searchInstructors(String keyword)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty."
            );
        }

        return instructorDAO.searchInstructors(keyword.trim());
    }

    public boolean updateInstructor(int instructorId, String name)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(instructorId);
        validateName(name);

        Instructor existingInstructor =
                instructorDAO.getInstructorById(instructorId);

        if (existingInstructor == null) {
            throw new IllegalArgumentException("Instructor not found.");
        }

        Instructor updatedInstructor = new Instructor(
                instructorId,
                name.trim()
        );

        if (!instructorDAO.updateInstructor(updatedInstructor)) {
            throw new IllegalArgumentException("Instructor not found.");
        }

        return true;
    }

    public boolean deleteInstructor(int instructorId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(instructorId);

        if (!instructorDAO.deleteInstructor(instructorId)) {
            throw new IllegalArgumentException("Instructor not found.");
        }

        return true;
    }

    private void validateName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Instructor name is required."
            );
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
