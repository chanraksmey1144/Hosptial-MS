package hospitalms.service;

import hospitalms.domain.Report;
import hospitalms.repository.ReportRepository;
import java.util.List;

public class ReportService {
    private final ReportRepository repository = new ReportRepository();

    public boolean createReport(Report report) {
        if (report.getTitle() == null || report.getTitle().isBlank()) {
            throw new IllegalArgumentException("Report title is required.");
        }
        boolean created = repository.save(report);
        if (created) {
            TelegramService.sendMessageAsync(
                "📝 New report generated: " + report.getTitle()+
                "\n ID: " + report.getId() +
                "\n Generated for patient: " + report.getGeneratedAt() 
            );
        }
        return created;
    }

    public boolean updateReport(Report report) {
        if (report.getTitle() == null || report.getTitle().isBlank()) {
            throw new IllegalArgumentException("Report title is required.");
        }
        boolean updated = repository.update(report);
        if (updated) {
            TelegramService.sendMessageAsync(
                "📝 Report updated: " + report.getTitle()+
                "\n ID: " + report.getId() +
                "\n Generated for patient: " + report.getGeneratedAt()
            );
        }
        return updated;
    }

    public boolean removeReport(int reportId) {
        boolean removed = repository.delete(reportId);
        if (removed) {
            TelegramService.sendMessageAsync("🗑 Report removed: ID=" + reportId);
        }
        return removed;
    }

    public List<Report> listReports() {
        return repository.findAll();
    }
}
