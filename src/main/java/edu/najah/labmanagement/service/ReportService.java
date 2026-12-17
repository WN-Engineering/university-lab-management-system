
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.config.DatabaseConnection;

import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRException;

public class ReportService {

    public void exportReportToPdf(
            String reportFileName,
            Map<String, Object> parameters,
            String outputPath
    ) throws JRException, SQLException, IOException {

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

            try (Connection connection = DatabaseConnection.getConnection()) {

                JasperPrint jasperPrint =
                        JasperFillManager.fillReport(
                                report,
                                parameters,
                                connection
                        );

                JasperExportManager.exportReportToPdfFile(
                        jasperPrint,
                        outputPath
                );
            }
        }
    }
}
