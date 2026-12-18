
package edu.najah.labmanagement.report;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.service.ReportService;
import edu.najah.labmanagement.util.SessionManager;

import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportServiceTest {

    private ReportService reportService;

    private final AppUserDAO userDAO = new AppUserDAO();
    private final LaboratoryDAO laboratoryDAO = new LaboratoryDAO();

    private int createdUserId = -1;
    private int createdLabId = -1;

    @BeforeEach
    void setUp() {
        reportService = new ReportService();
        SessionManager.clearSession();
    }

    @AfterEach
    void tearDown() throws SQLException {
        SessionManager.clearSession();

        if (createdUserId > 0) {
            userDAO.deleteUser(createdUserId);
        }

        if (createdLabId > 0) {
            laboratoryDAO.deleteLaboratory(createdLabId);
        }
    }

    @Test
    void shouldRejectReportGenerationWhenNoUserIsAuthenticated() {

        assertThrows(
                SecurityException.class,
                () -> reportService.exportReportToPdf(
                        "LaboratoryReport.jrxml",
                        Map.of(),
                        "test-report.pdf"
                )
        );
    }

    @Test
    void shouldRejectUnknownReportFileName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.exportReportToPdf(
                        "UnknownReport.jrxml",
                        Map.of(),
                        "test-report.pdf"
                )
        );
    }

    @Test
    void shouldRejectStaffWithoutAssignedLaboratories()
            throws SQLException {

        String username = "report_staff_" + UUID.randomUUID();

        createdUserId = userDAO.addUser(
                new AppUser(username, "test-hash", "STAFF")
        );

        SessionManager.setCurrentUser(
                new AppUser(
                        createdUserId,
                        username,
                        null,
                        "STAFF",
                        null
                )
        );

        assertThrows(
                SecurityException.class,
                () -> reportService.exportReportToPdf(
                        "LaboratoryReport.jrxml",
                        Map.of(),
                        "test-report.pdf"
                )
        );
    }

    @Test
    void adminShouldGenerateAllThreeReports() throws Exception {

        createdLabId = laboratoryDAO.addLaboratory(
                new Laboratory(
                        "Report Test Lab",
                        "11B1101"
                )
        );

        SessionManager.setCurrentUser(
                new AppUser(0, "test_admin", null, "ADMIN", null)
        );

        String[] reports = {
            "LaboratoryReport.jrxml",
            "ItemsReport.jrxml",
            "MaintenanceIssuesReport.jrxml"
        };

        for (String report : reports) {

            java.nio.file.Path output =
                    java.nio.file.Files.createTempFile(
                            "report-test-",
                            ".pdf"
                    );

            try {
                reportService.exportReportToPdf(
                        report,
                        Map.of(),
                        output.toString()
                );

                assertTrue(
                        java.nio.file.Files.size(output) > 0,
                        report + " should generate a non-empty PDF."
                );

            } finally {
                java.nio.file.Files.deleteIfExists(output);
            }
        }
    }
}
