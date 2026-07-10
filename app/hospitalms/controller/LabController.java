package hospitalms.controller;

import hospitalms.domain.LabResult;
import hospitalms.domain.LabTest;
import hospitalms.service.LabService;
import java.util.List;

public class LabController {
    private final LabService service = new LabService();

    public boolean createLabTest(LabTest labTest) {
        return service.addLabTest(labTest);
    }

    public List<LabTest> getLabTests() {
        return service.listLabTests();
    }

    public boolean updateLabTest(LabTest labTest) {
        return service.updateLabTest(labTest);
    }

    public boolean removeLabTest(int labTestId) {
        return service.removeLabTest(labTestId);
    }

    public boolean createLabResult(LabResult labResult) {
        return service.addLabResult(labResult);
    }

    public List<LabResult> getLabResults() {
        return service.listLabResults();
    }

    public boolean updateLabResult(LabResult labResult) {
        return service.updateLabResult(labResult);
    }

    public boolean removeLabResult(int labResultId) {
        return service.removeLabResult(labResultId);
    }
}
