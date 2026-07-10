package hospitalms.domain;

public class WardOccupancy {
    private int wardId;
    private String wardName;
    private String wardType;
    private int capacity;
    private int occupiedBeds;

    public WardOccupancy() {
    }

    public WardOccupancy(int wardId, String wardName, String wardType, int capacity, int occupiedBeds) {
        this.wardId = wardId;
        this.wardName = wardName;
        this.wardType = wardType;
        this.capacity = capacity;
        this.occupiedBeds = occupiedBeds;
    }

    public int getWardId() {
        return wardId;
    }

    public void setWardId(int wardId) {
        this.wardId = wardId;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getWardType() {
        return wardType;
    }

    public void setWardType(String wardType) {
        this.wardType = wardType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(int occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }

    public int getAvailableBeds() {
        return Math.max(0, capacity - occupiedBeds);
    }
}
