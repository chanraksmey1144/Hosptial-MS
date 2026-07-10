package hospitalms.ui.components;

import hospitalms.ui.theme.ThemeManager;
import javax.swing.*;
import java.awt.*;

public class Sidebar extends JPanel {
    public Sidebar() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        ThemeManager.setRole(this, ThemeManager.ROLE_NAV);
        ThemeManager.applyToComponent(this);
    }
}
