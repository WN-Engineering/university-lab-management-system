
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.Laboratory;

import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

public class ReportService {

    private static final Set<String> ALLOWED_REPORTS = Set.of(
            "LaboratoryReport.jrxml",
            "ItemsReport.jrxml",
            "MaintenanceIssuesReport.jrxml"
    );

    private final AuthorizationService authorizationService;

    public ReportService() {
        this.authorizationService = new AuthorizationService();
    }

    public JasperPrint generateReport(
            String reportFileName,
            Map<String, Object> parameters
    ) throws JRException, SQLException, IOException {

        if (!ALLOWED_REPORTS.contains(reportFileName)) {
            throw new IllegalArgumentException("Invalid report file.");
        }

        authorizationService.requireAuthenticatedUser();

        List<Laboratory> accessibleLabs =
                authorizationService.getAccessibleLaboratories();

        if (accessibleLabs == null || accessibleLabs.isEmpty()) {
            throw new SecurityException(
                    "No accessible laboratories found."
            );
        }

        Collection<Integer> accessibleLabIds =
                accessibleLabs.stream()
                        .map(Laboratory::getLabId)
                        .collect(Collectors.toList());

        Map<String, Object> reportParameters =
                parameters == null
                        ? new HashMap<>()
                        : new HashMap<>(parameters);

        reportParameters.put("accessibleLabIds", accessibleLabIds);

        String resourcePath = "/reports/" + reportFileName;

        try (InputStream reportStream =
                     getClass().getResourceAsStream(resourcePath)) {

            if (reportStream == null) {
                throw new IllegalArgumentException(
                        "Report file not found: " + resourcePath
                );
            }

            JasperReport report =
                    JasperCompileManager.compileReport(reportStream);

            try (Connection connection =
                         DatabaseConnection.getConnection()) {

                return JasperFillManager.fillReport(
                        report,
                        reportParameters,
                        connection
                );
            }
        }
    }

    public void exportReportToPdf(
            String reportFileName,
            Map<String, Object> parameters,
            String outputPath
    ) throws JRException, SQLException, IOException {

        JasperPrint jasperPrint =
                generateReport(reportFileName, parameters);

        JasperExportManager.exportReportToPdfFile(
                jasperPrint,
                outputPath
        );
    }
}
