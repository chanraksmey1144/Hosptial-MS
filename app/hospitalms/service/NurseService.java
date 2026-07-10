package hospitalms.service;

import hospitalms.domain.Nurse;
import java.util.ArrayList;
import java.util.List;

public class NurseService {
    public List<Nurse> listNurses() {
        return new ArrayList<>();
    }
    public boolean addNurse(Nurse nurse) {
        TelegramService.sendMessageAsync(
            "🩹 Nurse added: " + nurse.getName()+
            "\n Department: " + nurse.getDepartment() +
            "\n Phone: " + nurse.getPhone()
        );
        return true;
    }
    public boolean updateNurse(Nurse nurse) {
        TelegramService.sendMessageAsync(
            "✏️ Nurse updated: " + nurse.getName()+
            "\n Department: " + nurse.getDepartment() +
            "\n Phone: " + nurse.getPhone()
        );
        return true;
    }
    public boolean deleteNurse(int nurseId) {
        TelegramService.sendMessageAsync(
            "🗑 Nurse deleted: ID=" + nurseId
            
        );
        return true;
    }
}
