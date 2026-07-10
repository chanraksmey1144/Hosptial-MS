package hospitalms.controller;

import hospitalms.domain.Report;
import hospitalms.service.ReportService;

import java.util.List;

public class ReportController {
    private final ReportService service = new ReportService();

    public boolean createReport(Report report) {
        return service.createReport(report);
    }

    public List<Report> getReports() {
        return service.listReports();
    }

    public boolean updateReport(Report report) {
        return service.updateReport(report);
    }

    public boolean deleteReport(int reportId) {
        return service.removeReport(reportId);
    }
}
