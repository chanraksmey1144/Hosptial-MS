package hospitalms.ui.components;

public class LookupItem {
    private final int id;
    private final String label;

    public LookupItem(int id, String label) {
        this.id = id;
        this.label = label == null || label.isBlank() ? "#" + id : label;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return label + " #" + id;
    }
}
