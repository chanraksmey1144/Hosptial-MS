package hospitalms.service;

import hospitalms.domain.LabResult;
import hospitalms.domain.LabTest;
import hospitalms.repository.LabResultRepository;
import hospitalms.repository.LabTestRepository;
import hospitalms.repository.PatientRepository;
import java.util.List;

public class LabService {
    private final LabTestRepository testRepository = new LabTestRepository();
    private final LabResultRepository resultRepository = new LabResultRepository();
    private final PatientRepository patientRepository = new PatientRepository();

    public boolean addLabTest(LabTest labTest) {
        validateLabTest(labTest);
        boolean created = testRepository.save(labTest);
        if (created) {
            TelegramService.sendMessageAsync(
                "🧪 New lab test added: " + labTest.getTestName() +
                "\n Cost: $" + String.format("%.2f", labTest.getCost())
            );
        }
        return created;
    }
    public List<LabTest> listLabTests() {
        return testRepository.findAll();
    }
    public boolean updateLabTest(LabTest labTest) {
        validateLabTest(labTest);
        boolean updated = testRepository.update(labTest);
        if (updated) {
            TelegramService.sendMessageAsync(
                "🧪 Lab test updated: " + labTest.getTestName() +
                "\n Cost: $" + String.format("%.2f", labTest.getCost())
            );
        }
        return updated;
    }
    public boolean removeLabTest(int labTestId) {
        if (labTestId <= 0) {
            throw new IllegalArgumentException("Lab test ID is required.");
        }
        boolean removed = testRepository.delete(labTestId);
        if (removed) {
            TelegramService.sendMessageAsync("🗑 Lab test removed: ID=" + labTestId);
        }
        return removed;
    }
    public boolean addLabResult(LabResult labResult) {
        validateLabResult(labResult);
        boolean created = resultRepository.save(labResult);
        if (created) {
            TelegramService.sendMessageAsync(
                "🔬 Lab result recorded for patient ID " + labResult.getPatientId() +
                "\n Test: " + labResult.getTestName() +
                "\n Result: " + labResult.getResult() +
                "\n Remarks: " + (labResult.getRemarks() == null ? "N/A" : labResult.getRemarks())
            );
        }
        return created;
    }
    public List<LabResult> listLabResults() {
        return resultRepository.findAll();
    }
    public boolean updateLabResult(LabResult labResult) {
        validateLabResult(labResult);
        boolean updated = resultRepository.update(labResult);
        if (updated) {
            TelegramService.sendMessageAsync(
                "🔬 Lab result updated for patient ID " + labResult.getPatientId() +
                "\n Result: " + labResult.getResult() +
                "\n Remarks: " + (labResult.getRemarks() == null ? "N/A" : labResult.getRemarks())
            );
        }
        return updated;
    }
    public boolean removeLabResult(int labResultId) {
        if (labResultId <= 0) {
            throw new IllegalArgumentException("Lab result ID is required.");
        }
        boolean removed = resultRepository.delete(labResultId);
        if (removed) {
            TelegramService.sendMessageAsync("🗑 Lab result removed: ID=" + labResultId);
        }
        return removed;
    }
    private void validateLabTest(LabTest labTest) {
        if (labTest == null) {
            throw new IllegalArgumentException("Lab test information is required.");
        }
        if (labTest.getTestName() == null || labTest.getTestName().isBlank()) {
            throw new IllegalArgumentException("Lab test name is required.");
        }
        if (labTest.getCost() <= 0) {
            throw new IllegalArgumentException("Lab test cost must be positive.");
        }
        if (labTest.getCost() > 10000) {
            throw new IllegalArgumentException("Lab test cost exceeds maximum limit.");
        }
        labTest.setTestName(labTest.getTestName().trim());
    }
    private void validateLabResult(LabResult labResult) {
        if (labResult == null) {
            throw new IllegalArgumentException("Lab result information is required.");
        }
        if (labResult.getTestId() <= 0) {
            throw new IllegalArgumentException("Lab test selection is required.");
        }
        boolean testExists = testRepository.findAll().stream()
                .anyMatch(t -> t.getId() == labResult.getTestId());
        if (!testExists) {
            throw new IllegalArgumentException("Selected lab test not found.");
        }
        if (labResult.getPatientId() <= 0) {
            throw new IllegalArgumentException("Patient selection is required.");
        }
        boolean patientExists = patientRepository.findAll().stream()
                .anyMatch(p -> p.getId() == labResult.getPatientId());
        if (!patientExists) {
            throw new IllegalArgumentException("Selected patient not found.");
        }
        if (labResult.getResult() == null || labResult.getResult().isBlank()) {
            throw new IllegalArgumentException("Test result cannot be empty.");
        }
    
        labResult.setResult(labResult.getResult().trim());
        if (labResult.getRemarks() != null && !labResult.getRemarks().isBlank()) {
            labResult.setRemarks(labResult.getRemarks().trim());
        }
    }
}
