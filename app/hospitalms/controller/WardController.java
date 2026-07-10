package hospitalms.controller;

import hospitalms.domain.Ward;
import hospitalms.service.WardService;
import java.util.List;

public class WardController {
    private final WardService service = new WardService();

    public boolean createWard(Ward ward) {
        return service.addWard(ward);
    }

    public List<Ward> getWards() {
        return service.listWards();
    }

    public boolean updateWard(Ward ward) {
        return service.updateWard(ward);
    }

    public boolean deleteWard(int wardId) {
        return service.removeWard(wardId);
    }
}
