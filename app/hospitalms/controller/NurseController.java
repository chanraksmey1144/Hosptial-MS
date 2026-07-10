package hospitalms.controller;

import hospitalms.domain.Nurse;
import hospitalms.service.NurseService;

import java.util.List;

public class NurseController {
    private final NurseService service = new NurseService();

    public List<Nurse> getNurses() {
        return service.listNurses();
    }

    public boolean addNurse(Nurse nurse) {
        return service.addNurse(nurse);
    }

    public boolean updateNurse(Nurse nurse) {
        return service.updateNurse(nurse);
    }

    public boolean deleteNurse(int nurseId) {
        return service.deleteNurse(nurseId);
    }
}
